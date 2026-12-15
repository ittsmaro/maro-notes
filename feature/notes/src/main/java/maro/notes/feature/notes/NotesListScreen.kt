package maro.notes.feature.notes

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import maro.notes.data.Note
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.MaroText
import maro.notes.ui.components.EmptyState
import maro.notes.ui.components.CircledEllipsis
import maro.notes.ui.components.Icons
import maro.notes.ui.components.LargeTitle
import maro.notes.ui.components.RoundButton
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.SearchPill
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.squircle
import maro.notes.util.formatListDate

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
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 24 }
    }
    val smallAlpha by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "smallTitle",
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (collapsed) 0.94f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bar",
    )
    var menuOpen by remember { mutableStateOf(false) }
    val pinned = notes.filter { it.pinned }
    val others = notes.filterNot { it.pinned }
    val topInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

    Box(Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = topInset + 44.dp, bottom = 140.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { LargeTitle(title) }
            item {
                SearchPill(text = strings.search, onClick = onSearch)
                Spacer(Modifier.height(10.dp))
            }
            if (pinned.isNotEmpty()) {
                item { PinnedHeader(strings.pinned) }
                items(pinned, key = { it.id }) { note ->
                    NoteRowItem(note, onOpenNote, onDeleteNote, onTogglePin, onToggleLock)
                }
            }
            items(others, key = { it.id }) { note ->
                NoteRowItem(note, onOpenNote, onDeleteNote, onTogglePin, onToggleLock)
            }
            if (notes.isEmpty()) {
                item { EmptyState(strings.emptyNotes, strings.emptyNotesHint) }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.barBackground.copy(alpha = barAlpha))
                .statusBarsPadding(),
        ) {
            TopBar(
                smallTitle = if (smallAlpha > 0.5f) title else null,
                onBack = onBack,
                backLabel = strings.folders,
                actions = {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(squircle(12.dp))
                                .pressable(onClick = { menuOpen = true }),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircledEllipsis()
                        }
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
                    Spacer(Modifier.width(4.dp))
                },
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(colors.separator.copy(alpha = barAlpha)),
            )
        }

        RoundButton(
            icon = Icons.Compose,
            onClick = onNewNote,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = Dimens.screenPadding, bottom = 28.dp),
        )
    }
}

@Composable
private fun PinnedHeader(text: String) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = Dimens.screenPadding + 2.dp, top = 12.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Pin, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(5.dp))
        Text(text.uppercase(), style = MaroText.sectionHeader, color = colors.secondaryLabel)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun NoteRowItem(
    note: Note,
    onOpenNote: (String) -> Unit,
    onDeleteNote: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    onToggleLock: (Note) -> Unit = {},
) {
    val colors = LocalMaroColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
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
                    .background(colors.destructive)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(Icons.Trash, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        },
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .combinedClickable(
                        onClick = { onOpenNote(note.id) },
                        onLongClick = { menuOpen = true },
                    ),
            ) {
                Column(
                    Modifier
                        .heightIn(min = 72.dp)
                        .padding(start = Dimens.screenPadding, end = Dimens.screenPadding, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (note.pinned) {
                            Icon(Icons.Pin, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = note.title.ifBlank { "New Note" },
                            style = MaroText.rowTitle.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content),
                            color = colors.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (note.locked) {
                            Icon(Icons.Lock, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = LocalStrings.current.lockedNote,
                                style = MaroText.rowSubtitle,
                                color = colors.secondaryLabel,
                                maxLines = 1,
                            )
                        } else {
                        Text(
                            text = formatListDate(note.updatedAt, LocalStrings.current.isArabic),
                            style = MaroText.rowSubtitle,
                            color = colors.secondaryLabel,
                            maxLines = 1,
                        )
                        if (note.preview.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = note.preview,
                                style = MaroText.rowSubtitle.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Content),
                                color = colors.secondaryLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        }
                    }
                    if (note.tags.isNotEmpty() && !note.locked) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = note.tags.joinToString("  ") { "#$it" },
                            style = MaroText.footnote,
                            color = colors.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                RowDivider(startIndent = 24)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(if (note.pinned) "Unpin" else "Pin", style = MaroText.button) },
                    onClick = { menuOpen = false; onTogglePin(note) },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (note.locked) LocalStrings.current.removeLock else LocalStrings.current.lockNote,
                            style = MaroText.button,
                        )
                    },
                    onClick = { menuOpen = false; onToggleLock(note) },
                )
                DropdownMenuItem(
                    text = { Text("Delete", style = MaroText.button, color = colors.destructive) },
                    onClick = { menuOpen = false; onDeleteNote(note) },
                )
            }
        }
    }
}
