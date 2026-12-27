package de.wanderlogplus.shared.model

import kotlinx.serialization.Serializable

/**
 * Something to do on the trip ("Melonpan probieren"), shared by everyone. [body] is Markdown; [links] are the places,
 * days, stays and rides it belongs to, where it is shown too. Its pictures are photos ([Attachment]) of this entity.
 */
@Serializable
data class Todo(
    val id: String,
    val title: String = "",
    val body: String = "",
    /** Epoch millis when it was ticked off; null: still open. */
    val doneAt: Long? = null,
    val sortKey: String = "",
    val links: List<GuideTarget> = emptyList(),
) {
    val done: Boolean get() = doneAt != null
}

object Todos {
    /** The open ones in the travellers' order. */
    fun open(all: List<Todo>): List<Todo> = all.filter { !it.done }.sortedWith(compareBy({ it.sortKey }, { it.id }))

    /** The finished ones, last ticked first. */
    fun done(all: List<Todo>): List<Todo> = all.filter { it.done }.sortedWith(compareByDescending<Todo> { it.doneAt }.thenBy { it.id })

    /** Everything linked to [target], open ones first. */
    fun linkedTo(target: GuideTarget, all: List<Todo>): List<Todo> = all.filter { target in it.links }.let { open(it) + done(it) }
}
