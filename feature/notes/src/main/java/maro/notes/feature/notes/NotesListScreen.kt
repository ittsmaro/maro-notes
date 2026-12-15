package maro.notes.feature.notes

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import maro.notes.data.Note
import maro.notes.ui.LocalStrings
import maro.notes.ui.components.CapsuleRow
import maro.notes.ui.components.EmptyState
import maro.notes.ui.components.FloatingSearchBar
import maro.notes.ui.components.GlassCircle
import maro.notes.ui.components.GlassGroup
import maro.notes.ui.components.GroupButton
import maro.notes.ui.components.Icons
import maro.notes.ui.components.IosPopover
import maro.notes.ui.components.PopoverItem
import maro.notes.ui.components.SectionTitle
import maro.notes.ui.components.mirrorForRtl
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText
import maro.notes.util.formatRowDate
import java.util.Calendar

/** One section of the list: Apple groups notes by when they were last changed. */
private data class NoteGroup(val title: String, val notes: List<Note>)

private fun groupNotes(notes: List<Note>, strings: maro.notes.ui.Strings): List<NoteGroup> {
    val pinned = notes.filter { it.pinned }
    val rest = notes.filterNot { it.pinned }
    val groups = mutableListOf<NoteGroup>()
    if (pinned.isNotEmpty()) groups += NoteGroup(strings.pinned, pinned)
    val now = Calendar.getInstance()
    val buckets = LinkedHashMap<String, MutableList<Note>>()
    rest.forEach { note ->
        val then = Calendar.getInstance().apply { timeInMillis = note.updatedAt }
        val days = daysBetween(then, now)
        val label = when {
            days <= 0L -> strings.today
            days == 1L -> strings.yesterday
            days <= 7L -> if (strings.isArabic) "آخر ٧ أيام" else "Previous 7 Days"
            days <= 30L -> if (strings.isArabic) "آخر ٣٠ يوم" else "Previous 30 Days"
            then.get(Calendar.YEAR) == now.get(Calendar.YEAR) ->
                java.text.SimpleDateFormat(
                    "MMMM",
                    if (strings.isArabic) java.util.Locale("ar") else java.util.Locale.getDefault(),
                ).format(java.util.Date(note.updatedAt))
            else -> java.text.SimpleDateFormat("yyyy", java.util.Locale.US).format(java.util.Date(note.updatedAt))
        }
        buckets.getOrPut(label) { mutableListOf() }.add(note)
    }
    buckets.forEach { (label, list) -> groups += NoteGroup(label, list) }
    return groups
}

private fun daysBetween(from: Calendar, to: Calendar): Long {
    val a = from.clone() as Calendar
    val b = to.clone() as Calendar
    a.set(Calendar.HOUR_OF_DAY, 0); a.set(Calendar.MINUTE, 0); a.set(Calendar.SECOND, 0); a.set(Calendar.MILLISECOND, 0)
    b.set(Calendar.HOUR_OF_DAY, 0); b.set(Calendar.MINUTE, 0); b.set(Calendar.SECOND, 0); b.set(Calendar.MILLISECOND, 0)
    return (b.timeInMillis - a.timeInMillis) / (24 * 60 * 60 * 1000)
}

/**
 * The notes of one folder: back in a glass circle, share and more grouped at the
 * top right, the folder name as the single strong title, and notes grouped by
 * when they changed, the way Apple Notes lists them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    title: String,
    notes: List<Note>,
    onOpenNote: (String) -> Unit,
    onNewNote: () -> Unit,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onRename: () -> Unit,
    onDeleteFolder: () -> Unit,
    onDeleteNote: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    onToggleLock: (Note) -> Unit = {},
    onShareFolder: () -> Unit = {},
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val topInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
    val groups = remember(notes, strings) { groupNotes(notes, strings) }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            contentPadding = PaddingValues(top = topInset + 56.dp, bottom = 150.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Column(Modifier.padding(horizontal = Dimens.screenPadding)) {
                    Text(
                        text = title,
                        style = MaroText.largeTitle,
                        color = colors.label,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                    Text(
                        text = strings.noteCount(notes.size),
                        style = MaroText.countLabel,
                        color = colors.secondaryLabel,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
            groups.forEach { group ->
                item(key = "h-${group.title}") { SectionTitle(group.title) }
                items(group.notes, key = { it.id }) { note ->
                    NoteRowItem(note, onOpenNote, onDeleteNote, onTogglePin, onToggleLock)
                }
            }
            if (notes.isEmpty()) {
                item { EmptyState(strings.emptyNotes, strings.emptyNotesHint) }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = Dimens.screenPadding, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassCircle(
                icon = Icons.ChevronLeft,
                onClick = onBack,
                contentDescription = strings.folders,
                iconSize = 22.dp,
                modifier = Modifier.mirrorForRtl(),
            )
            Spacer(Modifier.weight(1f))
            GlassGroup {
                GroupButton(Icons.Share, onClick = onShareFolder, contentDescription = "Share")
                Box {
                    GroupButton(Icons.More, onClick = { menuOpen = true }, contentDescription = strings.more)
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.rename, style = MaroText.button) },
                            onClick = { menuOpen = false; onRename() },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.deleteFolder, style = MaroText.button, color = colors.destructive) },
                            onClick = { menuOpen = false; onDeleteFolder() },
                        )
                    }
                }
            }
        }

        FloatingSearchBar(
            searchLabel = strings.search,
            onSearch = onSearch,
            onCompose = onNewNote,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun NoteRowItem(
    note: Note,
    onOpenNote: (String) -> Unit,
    onDeleteNote: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    onToggleLock: (Note) -> Unit,
) {
    val colors = LocalMaroColors.current
    val strings = LocalStrings.current
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    var menuOpen by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                onDeleteNote(note)
                true
            } else false
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens.screenPadding)
                    .clip(RoundedCornerShape(26.dp))
                    .background(colors.destructive)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(Icons.Trash, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        },
    ) {
        Box {
            CapsuleRow(
                onClick = { onOpenNote(note.id) },
                modifier = Modifier
                    .padding(horizontal = Dimens.screenPadding)
                    .combinedClickable(
                        onClick = { onOpenNote(note.id) },
                        onLongClick = { menuOpen = true },
                    ),
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (note.pinned) {
                            Icon(Icons.Pin, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = note.title.ifBlank { strings.newNote },
                            style = MaroText.rowTitle.copy(fontFamily = MaroText.forText(note.title), textDirection = TextDirection.Content),
                            color = colors.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    if (note.locked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Lock, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(strings.lockedNote, style = MaroText.rowSubtitle, color = colors.secondaryLabel, maxLines = 1)
                        }
                    } else {
                        Row {
                            Text(
                                text = formatRowDate(note.updatedAt, strings.isArabic),
                                style = MaroText.rowSubtitle,
                                color = colors.secondaryLabel,
                                maxLines = 1,
                            )
                            if (note.preview.isNotBlank()) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = note.preview,
                                    style = MaroText.rowSubtitle.copy(fontFamily = MaroText.forText(note.preview), textDirection = TextDirection.Content),
                                    color = colors.secondaryLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (note.tags.isNotEmpty() && !note.locked) {
                        Text(
                            text = note.tags.joinToString("  ") { "#$it" },
                            style = MaroText.footnote,
                            color = colors.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            IosPopover(
                expanded = menuOpen,
                onDismiss = { menuOpen = false },
                anchor = {},
            ) {
                PopoverItem(
                    text = if (note.pinned) strings.unpin else strings.pin,
                    onClick = { menuOpen = false; onTogglePin(note) },
                    icon = Icons.Pin,
                )
                PopoverItem(
                    text = if (note.locked) strings.removeLock else strings.lockNote,
                    onClick = { menuOpen = false; onToggleLock(note) },
                    icon = Icons.Lock,
                )
                PopoverItem(
                    text = strings.delete,
                    onClick = { menuOpen = false; onDeleteNote(note) },
                    destructive = true,
                    icon = Icons.Trash,
                )
            }
        }
    }
}
