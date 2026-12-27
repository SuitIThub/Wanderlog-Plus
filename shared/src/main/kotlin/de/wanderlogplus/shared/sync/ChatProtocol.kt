package de.wanderlogplus.shared.sync

import kotlinx.serialization.Serializable

/**
 * Where the chat was opened from: [screen] is one of [ChatScreens]; [date] (yyyy-MM-dd) for a day, [regionId] for a
 * region, [savedPlaceId] for a place. [label] is the app's short German description ("Tag 12.11. · Kyoto").
 */
@Serializable
data class ChatContext(
    val screen: String = ChatScreens.OTHER,
    val date: String? = null,
    val regionId: String? = null,
    val savedPlaceId: String? = null,
    val label: String? = null,
)

object ChatScreens {
    const val TODAY = "today"
    const val TRIP = "trip"
    const val DAY = "day"
    const val PLACES = "places"
    const val REGION = "region"
    const val PLACE = "place"
    const val LOGISTICS = "logistics"
    const val MORE = "more"
    const val OTHER = "other"
}

/** A card below an assistant answer: a saved place ([KIND_PLACE], opens its detail) or a web page ([KIND_WEB]). */
@Serializable
data class ChatCard(
    val kind: String,
    val title: String,
    val savedPlaceId: String? = null,
    val subtitle: String? = null,
    val url: String? = null,
    /** Where a web find is (looked up by the server); without it the find cannot be added to the trip. */
    val lat: Double? = null,
    val lng: Double? = null,
    val address: String? = null,
    /** A [de.wanderlogplus.shared.model.PlaceCategory] name for adding a web find. */
    val category: String? = null,
    /** The region a web find would be added to (the nearest stay's or the suggested day's). */
    val regionId: String? = null,
    /** The chat's planning suggestion: the day (yyyy-MM-dd) and the place (saved place or place id) to put it after. */
    val planDate: String? = null,
    val planAfter: String? = null,
    /** A whole day plan ([KIND_PLAN]). */
    val plan: ChatPlan? = null,
    /** Google's id of a located web find; the added place then gets photos and details. */
    val googlePlaceId: String? = null,
    /** A guide job ([KIND_GUIDE]): the guide being rewritten (null for a new one) and the job to follow. */
    val guideId: String? = null,
    val jobId: String? = null,
    /** A to-do to add, change or tick off ([KIND_TODO]). */
    val todo: ChatTodo? = null,
) {
    val canAdd: Boolean get() = kind == KIND_WEB && lat != null && lng != null

    companion object {
        const val KIND_PLACE = "place"
        const val KIND_WEB = "web"
        const val KIND_PLAN = "plan"
        const val KIND_GUIDE = "guide"
        const val KIND_TODO = "todo"
    }
}

/**
 * A proposed to-do: [ADD] a new one, [UPDATE] the one with [todoId] (null fields stay as they are), or tick it off
 * ([DONE]) or open it again ([REOPEN]). Written only when the user taps the card.
 */
@Serializable
data class ChatTodo(
    val action: String,
    val todoId: String? = null,
    val title: String? = null,
    val body: String? = null,
    val links: List<de.wanderlogplus.shared.model.GuideTarget>? = null,
) {
    companion object {
        const val ADD = "add"
        const val UPDATE = "update"
        const val DONE = "done"
        const val REOPEN = "reopen"
        val ACTIONS = listOf(ADD, UPDATE, DONE, REOPEN)
    }
}

/**
 * A proposed program for [date], in order. Every existing item of the day appears as [ChatPlanStep.KEEP] or
 * [ChatPlanStep.REMOVE]; [check] is the server's plan check of the result (German, short).
 */
@Serializable
data class ChatPlan(val date: String, val steps: List<ChatPlanStep>, val check: String? = null)

/**
 * One row of a [ChatPlan]: keep an existing program item ([itemId], maybe at a new [time]), add a place (a saved one,
 * or a web find with a location), or remove an item. [reason] is the chat's short note on the row.
 */
@Serializable
data class ChatPlanStep(
    val action: String,
    val title: String,
    val itemId: String? = null,
    val savedPlaceId: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val address: String? = null,
    val category: String? = null,
    /** A fixed time "HH:mm" to set (only real appointments); null keeps the item's fixed time (or none for a new one). */
    val time: String? = null,
    /** The item's fixed time before the plan (for KEEP), to show what changes. */
    val oldTime: String? = null,
    val reason: String? = null,
) {
    companion object {
        const val KEEP = "keep"
        const val ADD = "add"
        const val REMOVE = "remove"
    }
}

/** One message; [role] is [ROLE_USER], [ROLE_ASSISTANT] or [ROLE_ERROR] (a failed answer, [text] is German). */
@Serializable
data class ChatMessage(
    val id: String,
    val role: String,
    val text: String,
    val at: Long,
    val context: ChatContext? = null,
    val cards: List<ChatCard> = emptyList(),
    /** Who wrote a user message (token name). */
    val author: String? = null,
    /** What the user's "@Name" mentions in [text] point to. */
    val refs: List<ChatRef> = emptyList(),
) {
    companion object {
        const val ROLE_USER = "user"
        const val ROLE_ASSISTANT = "assistant"
        const val ROLE_ERROR = "error"
    }
}

/** A chat with all its messages; [pending] while an answer is being worked on, [status] says what it does right now. */
@Serializable
data class ChatInfo(
    val id: String,
    val title: String = "",
    val createdAt: Long,
    val updatedAt: Long,
    val author: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val pending: Boolean = false,
    val status: String? = null,
)

/** A chat in the list (`GET /api/chats`), newest activity first. */
@Serializable
data class ChatSummary(val id: String, val title: String, val updatedAt: Long, val author: String? = null, val preview: String = "", val pending: Boolean = false)

/** Body of `POST /api/chats/{id}/messages`. */
@Serializable
data class ChatSendRequest(
    val text: String,
    val context: ChatContext = ChatContext(),
    /** Where the user is, if they share it; used for this answer only, never stored in the chat. */
    val location: ChatLocation? = null,
    /** The objects picked with "@" while typing; stored with the message. */
    val refs: List<ChatRef> = emptyList(),
    /** A quick ask from the home screen widget: answer short, ranked places; used for this answer only, never stored. */
    val quick: QuickAsk? = null,
)

/**
 * A "Was jetzt?" ask from the widget: [kind] sight or food, local time [now] ("HH:mm"), and when the next planned
 * program point starts ([freeUntil], "HH:mm") with its name and position – a guide for how much time there is.
 */
@Serializable
data class QuickAsk(
    val kind: String,
    val now: String,
    val freeUntil: String? = null,
    val nextLabel: String? = null,
    val nextLat: Double? = null,
    val nextLng: Double? = null,
) {
    companion object {
        const val KIND_SIGHT = "sight"
        const val KIND_FOOD = "food"
    }
}

/**
 * An object the user picked with "@" in a chat message: [type] (one of the constants), its [id] (saved place, stay,
 * train, flight, guide or region id; yyyy-MM-dd for a day) and the [label] that stands after the "@" in the text.
 */
@Serializable
data class ChatRef(val type: String, val id: String, val label: String) {
    companion object {
        const val PLACE = "place"
        const val DAY = "day"
        const val STAY = "stay"
        const val TRAIN = "train"
        const val FLIGHT = "flight"
        const val GUIDE = "guide"
        const val REGION = "region"
        val TYPES = listOf(PLACE, DAY, STAY, TRAIN, FLIGHT, GUIDE, REGION)
    }
}

/** A device position: degrees and the accuracy radius in metres. */
@Serializable
data class ChatLocation(val lat: Double, val lng: Double, val accuracyMeters: Int? = null)
