package de.wanderlogplus.app.ui.todos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import de.wanderlogplus.app.ui.HeroTitle
import de.wanderlogplus.app.ui.MarkdownText
import de.wanderlogplus.app.ui.attachments.GalleryStrip
import de.wanderlogplus.app.ui.attachments.galleryOf
import de.wanderlogplus.app.ui.chat.Mentions
import de.wanderlogplus.app.ui.chat.refSymbol
import de.wanderlogplus.app.ui.design.EditSheet
import de.wanderlogplus.app.ui.design.EmptyHint
import de.wanderlogplus.app.ui.design.LocalOpenChat
import de.wanderlogplus.app.ui.design.SectionLabel
import de.wanderlogplus.app.ui.design.SurfaceCard
import de.wanderlogplus.client.TripSnapshot
import de.wanderlogplus.shared.model.GuideTarget
import de.wanderlogplus.shared.model.GuideTargetType
import de.wanderlogplus.shared.model.Todo
import de.wanderlogplus.shared.model.Todos
import de.wanderlogplus.shared.sync.EntityType

fun todoTitle(t: Todo) = t.title.ifBlank { "Ohne Titel" }

/** Mehr → To-dos: the open ones, the finished ones folded away, and "+". */
@Composable
fun TodosScreen(snapshot: TripSnapshot, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val ui = LocalTodoUi.current
    val open = remember(snapshot) { Todos.open(snapshot.todos) }
    val done = remember(snapshot) { Todos.done(snapshot.todos) }
    val labels = rememberLinkLabels(snapshot)
    var adding by rememberSaveable { mutableStateOf(false) }
    var showDone by rememberSaveable { mutableStateOf(false) }
    Box(modifier.fillMaxSize().testTag("todos")) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück") }
                Box(Modifier.weight(1f))
                LocalOpenChat.current?.let { chat ->
                    IconButton(onClick = chat) { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Reise-Chat", tint = MaterialTheme.colorScheme.primary) }
                }
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "head") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("To-dos", style = HeroTitle, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        if (snapshot.todos.isNotEmpty()) {
                            Text("${open.size} offen", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("todos-count"))
                        }
                    }
                }
                if (snapshot.todos.isEmpty()) {
                    item(key = "empty") { EmptyHint("Noch nichts vorgemerkt. Leg mit „+“ an, was ihr auf der Reise machen wollt, oder frag den Chat.", Modifier.testTag("todos-empty")) }
                }
                items(open, key = { it.id }) { t -> SurfaceCard { TodoItem(t, snapshot, ui, labels, movable = true) } }
                if (done.isNotEmpty()) {
                    item(key = "done") {
                        Row(Modifier.fillMaxWidth().clickable { showDone = !showDone }.padding(vertical = 8.dp).testTag("todos-done"), verticalAlignment = Alignment.CenterVertically) {
                            Text("Erledigt (${done.size})", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Icon(if (showDone) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = if (showDone) "Einklappen" else "Ausklappen")
                        }
                    }
                    if (showDone) items(done, key = { it.id }) { t -> SurfaceCard { TodoItem(t, snapshot, ui, labels) } }
                }
            }
        }
        if (ui != null) {
            FloatingActionButton(onClick = { adding = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).testTag("todo-add")) {
                Icon(Icons.Filled.Add, contentDescription = "To-do anlegen")
            }
        }
    }
    if (adding && ui != null) {
        TodoSheet(snapshot, Todo(""), onSave = { ui.actions.add(it); adding = false }, onDismiss = { adding = false })
    }
}

/**
 * The to-dos linked to a place, day, stay or ride, in its notes; "To-do hinzufügen" links the new one to [target].
 * Nothing without [LocalTodoUi].
 */
@Composable
fun TodosSection(snapshot: TripSnapshot, target: GuideTarget, accent: Color, modifier: Modifier = Modifier) {
    val ui = LocalTodoUi.current ?: return
    val list = remember(snapshot, target) { Todos.linkedTo(target, snapshot.todos) }
    val labels = rememberLinkLabels(snapshot)
    var adding by rememberSaveable(target.id) { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().testTag("todos-section")) {
        SectionLabel("To-dos", color = accent)
        SurfaceCard(Modifier.padding(top = 6.dp)) {
            Column {
                list.forEach { t ->
                    androidx.compose.runtime.key(t.id) { TodoItem(t, snapshot, ui, labels, here = target) }
                    HorizontalDivider()
                }
                TextButton(onClick = { adding = true }, modifier = Modifier.padding(horizontal = 4.dp).testTag("todo-add-here")) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("To-do hinzufügen", Modifier.padding(start = 4.dp))
                }
            }
        }
    }
    if (adding) {
        TodoSheet(snapshot, Todo("", links = listOf(target)), onSave = { ui.actions.add(it); adding = false }, onDismiss = { adding = false })
    }
}

/** Name with symbol of everything a to-do can be linked to; a deleted target is missing here and its link not shown. */
@Composable
internal fun rememberLinkLabels(snapshot: TripSnapshot): Map<GuideTarget, String> =
    remember(snapshot) { linkOptions(snapshot).associate { (t, o) -> t to refSymbol(o.ref.type) + " " + o.ref.label } }

/**
 * One to-do: checkbox and title; tapped open it shows the text, pictures, links and what can be done with it.
 * [here] is the page it is shown on (its own link is left out).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TodoItem(
    t: Todo,
    snapshot: TripSnapshot,
    ui: TodoUi?,
    labels: Map<GuideTarget, String>,
    here: GuideTarget? = null,
    movable: Boolean = false,
) {
    var expanded by rememberSaveable(t.id) { mutableStateOf(false) }
    var editing by rememberSaveable(t.id) { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().testTag("todo-${t.id}")) {
        Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }.testTag("todo-head-${t.id}"), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = t.done,
                onCheckedChange = ui?.let { u -> { on: Boolean -> u.actions.setDone(t.id, on) } },
                modifier = Modifier.testTag("todo-check-${t.id}").semantics { contentDescription = todoTitle(t) + " erledigt" },
            )
            Text(
                todoTitle(t),
                style = MaterialTheme.typography.bodyLarge,
                color = if (t.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (t.done) TextDecoration.LineThrough else null,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            )
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "Einklappen" else "Ausklappen",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
        if (expanded) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (t.body.isNotBlank()) MarkdownText(t.body, Modifier.padding(end = 8.dp).testTag("todo-body-${t.id}"))
                val gallery = remember(snapshot, t.id) { galleryOf(snapshot, EntityType.TODO, t.id, null) }
                GalleryStrip(gallery, ui?.files, onOpen = { i -> ui?.onOpenPhoto?.invoke(t.id, i) }, onAll = null, tag = "todo-photos-${t.id}")
                val links = t.links.filter { it != here }.mapNotNull { l -> labels[l]?.let { l to it } }
                if (links.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        links.forEach { (l, label) ->
                            AssistChip(
                                onClick = { ui?.onOpen?.invoke(l) },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("todo-link-${l.type}-${l.id}"),
                            )
                        }
                    }
                }
                if (ui != null) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { editing = true }, modifier = Modifier.testTag("todo-edit-${t.id}")) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Text("Bearbeiten", Modifier.padding(start = 4.dp))
                        }
                        ui.onAddPhotos?.let { add ->
                            TextButton(onClick = { add(t.id) }, modifier = Modifier.testTag("todo-photo-${t.id}")) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null)
                                Text("Bild", Modifier.padding(start = 4.dp))
                            }
                        }
                        Box(Modifier.weight(1f))
                        Box {
                            IconButton(onClick = { menu = true }, modifier = Modifier.testTag("todo-menu-${t.id}")) { Icon(Icons.Filled.MoreVert, contentDescription = "Mehr") }
                            DropdownMenu(menu, onDismissRequest = { menu = false }) {
                                if (movable) {
                                    DropdownMenuItem(text = { Text("Nach oben") }, onClick = { menu = false; ui.actions.move(t.id, true) }, modifier = Modifier.testTag("todo-up"))
                                    DropdownMenuItem(text = { Text("Nach unten") }, onClick = { menu = false; ui.actions.move(t.id, false) }, modifier = Modifier.testTag("todo-down"))
                                }
                                DropdownMenuItem(text = { Text("Löschen") }, onClick = { menu = false; deleting = true }, modifier = Modifier.testTag("todo-delete"))
                            }
                        }
                    }
                }
            }
        }
    }
    if (editing && ui != null) {
        // The state the edit started from: only what the user changed is written.
        val before = remember { t }
        TodoSheet(snapshot, before, onSave = { ui.actions.save(before, it); editing = false }, onDismiss = { editing = false })
    }
    if (deleting && ui != null) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text("To-do löschen?") },
            text = { Text("„${todoTitle(t)}“ wird mit Beschreibung und Bildern für alle gelöscht.") },
            confirmButton = {
                TextButton(onClick = { deleting = false; ui.actions.delete(t.id) }, modifier = Modifier.testTag("todo-delete-confirm")) {
                    Text("Löschen", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text("Abbrechen") } },
        )
    }
}

private val LINKS_SAVER = listSaver<List<GuideTarget>, String>(
    save = { l -> l.map { it.type.name + "|" + it.id } },
    restore = { l -> l.map { GuideTarget(GuideTargetType.valueOf(it.substringBefore('|')), it.substringAfter('|')) } },
)

/** Adds or edits a to-do: title (required), text, links. Pictures are added on the saved one. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TodoSheet(snapshot: TripSnapshot, initial: Todo, onSave: (Todo) -> Unit, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf(initial.title) }
    var body by rememberSaveable { mutableStateOf(initial.body) }
    var links by rememberSaveable(stateSaver = LINKS_SAVER) { mutableStateOf(initial.links) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val labels = rememberLinkLabels(snapshot)
    EditSheet(if (initial.id.isEmpty()) "Neues To-do" else "To-do bearbeiten", onDismiss = onDismiss) {
        OutlinedTextField(title, { title = it }, label = { Text("Titel") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("todo-title"))
        OutlinedTextField(body, { body = it }, label = { Text("Beschreibung") }, minLines = 3, modifier = Modifier.fillMaxWidth().testTag("todo-body"))
        Text("Verknüpft mit", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            links.forEach { l ->
                val label = labels[l] ?: return@forEach
                InputChip(
                    selected = true, onClick = { links = links - l },
                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    trailingIcon = { Text("✕") },
                    modifier = Modifier.testTag("todo-unlink-${l.type}-${l.id}").semantics { contentDescription = "Verknüpfung $label entfernen" },
                )
            }
            AssistChip(onClick = { picking = true }, label = { Text("＋ Verknüpfen") }, modifier = Modifier.testTag("todo-link-add"))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(
                onClick = { onSave(initial.copy(title = title.trim(), body = body.trim(), links = links)) },
                enabled = title.isNotBlank(), modifier = Modifier.testTag("todo-save"),
            ) { Text("Speichern") }
        }
    }
    if (picking) LinkPicker(snapshot, links, onChange = { links = it }, onDismiss = { picking = false })
}

private fun kindLabel(k: GuideTargetType) = when (k) {
    GuideTargetType.PLACE -> "Orte"
    GuideTargetType.DAY -> "Tage"
    GuideTargetType.STAY -> "Unterkünfte"
    GuideTargetType.TRAIN -> "Züge"
    GuideTargetType.FLIGHT -> "Flüge"
}

/** Ticks what a to-do belongs to: search, one kind at a time or all. */
@Composable
private fun LinkPicker(snapshot: TripSnapshot, links: List<GuideTarget>, onChange: (List<GuideTarget>) -> Unit, onDismiss: () -> Unit) {
    val all = remember(snapshot) { linkOptions(snapshot) }
    var query by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf<GuideTargetType?>(null) }
    val shown = remember(all, query, kind) {
        val pool = all.filter { (t, _) -> kind == null || t.type == kind }
        if (query.isBlank()) {
            // Days, stays and rides stay in trip order, places by name.
            pool.sortedWith(compareBy({ it.first.type }, { (t, o) -> if (t.type == GuideTargetType.PLACE) o.ref.label.lowercase() else "" }))
        } else {
            val byRef = pool.associateBy { it.second.ref }
            Mentions.search(pool.map { it.second }, query, limit = MAX_HITS).mapNotNull { byRef[it.ref] }
        }
    }
    EditSheet("Verknüpfen mit", onDismiss = onDismiss) {
        OutlinedTextField(query, { query = it }, label = { Text("Suchen") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("todo-link-search"))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GuideTargetType.entries.filter { k -> all.any { it.first.type == k } }.forEach { k ->
                FilterChip(selected = kind == k, onClick = { kind = if (kind == k) null else k }, label = { Text(kindLabel(k)) }, modifier = Modifier.testTag("todo-link-kind-$k"))
            }
        }
        LazyColumn(Modifier.fillMaxWidth().height(320.dp)) {
            items(shown, key = { (t, _) -> "${t.type}-${t.id}" }) { (t, o) ->
                val on = t in links
                Row(
                    Modifier.fillMaxWidth().clickable { onChange(if (on) links - t else links + t) }.testTag("todo-pick-${t.type}-${t.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = on, onCheckedChange = null, modifier = Modifier.padding(end = 12.dp, top = 10.dp, bottom = 10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(refSymbol(o.ref.type) + " " + o.ref.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(o.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(onClick = onDismiss, modifier = Modifier.testTag("todo-link-done")) { Text("Fertig") }
        }
    }
}

private const val MAX_HITS = 50
