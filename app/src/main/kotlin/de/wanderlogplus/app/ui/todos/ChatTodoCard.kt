package de.wanderlogplus.app.ui.todos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import de.wanderlogplus.app.ui.MarkdownText
import de.wanderlogplus.app.ui.design.SurfaceCard
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.Todo
import de.wanderlogplus.shared.sync.ChatCard
import de.wanderlogplus.shared.sync.ChatTodo
import java.util.UUID

/** The id a chat card's new to-do gets: the same on every phone, so tapping the card twice adds it once. */
internal fun chatTodoId(cardKey: String): String = UUID.nameUUIDFromBytes("chat-todo:$cardKey".toByteArray(Charsets.UTF_8)).toString()

/** [t] with the proposed changes of [p]. */
internal fun changed(t: Todo, p: ChatTodo): Todo = t.copy(title = p.title ?: t.title, body = p.body ?: t.body, links = p.links ?: t.links)

/**
 * A to-do the chat proposes to add, change, tick off or open again. Nothing is written before the button is tapped;
 * whether it was is read from the list itself ([key] is message and card number).
 */
@Composable
internal fun ChatTodoCard(c: ChatCard, key: String, snapshot: TripSnapshot?) {
    val p = c.todo ?: return
    val actions = LocalTodoUi.current?.actions
    val adding = p.action == ChatTodo.ADD
    val newId = chatTodoId(key)
    val current = snapshot?.todos?.firstOrNull { it.id == if (adding) newId else p.todoId }
    val applied = when (p.action) {
        ChatTodo.ADD -> current != null
        ChatTodo.UPDATE -> current != null && changed(current, p) == current
        ChatTodo.DONE -> current?.done == true
        else -> current != null && !current.done
    }
    val (kicker, button, result) = when (p.action) {
        ChatTodo.ADD -> Triple("Neues To-do", "Anlegen", "Angelegt")
        ChatTodo.UPDATE -> Triple("To-do ändern", "Ändern", "Geändert")
        ChatTodo.DONE -> Triple("To-do abhaken", "Abhaken", "Abgehakt")
        else -> Triple("To-do wieder öffnen", "Wieder öffnen", "Offen")
    }
    SurfaceCard(Modifier.fillMaxWidth().testTag("chat-todo-$key")) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(kicker, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(p.title ?: current?.title?.ifBlank { null } ?: c.title, style = MaterialTheme.typography.titleSmall)
            p.body?.let { b ->
                if (b.isNotBlank()) MarkdownText(b)
                else if (!adding) Text("Beschreibung wird entfernt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (snapshot != null) p.links?.let { links ->
                val labels = rememberLinkLabels(snapshot)
                val names = links.mapNotNull { labels[it] }
                val text = if (names.isNotEmpty()) names.joinToString("  ·  ") else if (!adding) "Verknüpfungen werden entfernt" else null
                text?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            when {
                applied -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("chat-todo-applied-$key")) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(result, Modifier.padding(start = 6.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                }
                !adding && current == null -> Text("Dieses To-do gibt es nicht mehr.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                actions != null && snapshot != null -> FilledTonalButton(
                    onClick = {
                        when (p.action) {
                            ChatTodo.ADD -> actions.add(changed(Todo(""), p), newId)
                            ChatTodo.UPDATE -> current?.let { actions.save(it, changed(it, p)) }
                            ChatTodo.DONE -> current?.let { actions.setDone(it.id, true) }
                            ChatTodo.REOPEN -> current?.let { actions.setDone(it.id, false) }
                        }
                    },
                    modifier = Modifier.testTag("chat-todo-apply-$key"),
                ) { Text(button) }
            }
        }
    }
}
