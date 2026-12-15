package maro.notes.feature.search

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import maro.notes.data.Note
import maro.notes.ui.LocalStrings
import maro.notes.ui.components.EmptyState
import maro.notes.ui.components.Icons
import maro.notes.ui.components.InsetGroup
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.SectionHeader
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText

/**
 * Search across every note. Matches are highlighted in the title and in the
 * snippet around the first hit, which is what makes a result easy to scan.
 */
@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onOpenNote: (String) -> Unit,
    onTag: (String) -> Unit,
    onClose: () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val topInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

    LaunchedEffect(Unit) { focus.requestFocus() }

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topInset + 6.dp, start = 16.dp, end = 16.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.searchFill)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Search, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (state.query.isEmpty()) {
                        Text(strings.searchAll, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
                    }
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaroText.rowSubtitle.copy(color = colors.label),
                        cursorBrush = SolidColor(colors.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    )
                }
                if (state.query.isNotEmpty()) {
                    Text(
                        text = "✕",
                        style = MaroText.footnote,
                        color = colors.secondaryLabel,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .pressable(onClick = { onQueryChange("") })
                            .padding(4.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = strings.cancel,
                style = MaroText.button,
                color = colors.accent,
                modifier = Modifier.pressable(onClick = onClose).padding(vertical = 6.dp),
            )
        }

        if (!state.showingResults) {
            TagList(state.tags, onTag)
        } else if (state.results.isEmpty()) {
            EmptyState(strings.noResults, strings.searchAll)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 40.dp),
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            ) {
                items(state.results, key = { it.id }) { note ->
                    ResultRow(note = note, needle = state.query.trim(), onClick = { onOpenNote(note.id) })
                }
            }
        }
    }
}

@Composable
private fun TagList(tags: List<String>, onTag: (String) -> Unit) {
    val colors = LocalMaroColors.current
    val strings = LocalStrings.current
    if (tags.isEmpty()) {
        EmptyState(strings.tags, strings.smartFolderHint)
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(bottom = 40.dp),
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
    ) {
        item { SectionHeader(strings.tags) }
        item {
            InsetGroup {
                tags.forEachIndexed { index, tag ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.rowHeight + 4.dp)
                            .pressable(onClick = { onTag(tag) })
                            .padding(horizontal = Dimens.rowPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Tag, contentDescription = null, tint = colors.accent, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("#$tag", style = MaroText.rowTitle.copy(fontWeight = FontWeight.Normal), color = colors.label)
                    }
                    if (index != tags.lastIndex) RowDivider(startIndent = 41)
                }
            }
        }
    }
}

@Composable
private fun ResultRow(note: Note, needle: String, onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    val title = note.title.ifBlank { "New Note" }
    val body = note.plainText.removePrefix(note.title).trim()
    val snippet = snippetAround(body, needle)
    Column(
        Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .padding(horizontal = Dimens.screenPadding, vertical = 10.dp),
    ) {
        Text(
            text = highlight(title, needle, colors.accent.copy(alpha = 0.38f)),
            style = MaroText.rowTitle.copy(fontFamily = MaroText.forText(title)),
            color = colors.label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (snippet.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = highlight(snippet, needle, colors.accent.copy(alpha = 0.38f)),
                style = MaroText.rowSubtitle.copy(fontFamily = MaroText.forText(snippet)),
                color = colors.secondaryLabel,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (note.pinned) {
                Icon(Icons.Pin, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(10.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(note.tags.joinToString(" ") { "#$it" }, style = MaroText.footnote, color = colors.accent)
        }
    }
    RowDivider(startIndent = 20)
}

/** ~90 characters of body text around the first match. */
private fun snippetAround(text: String, needle: String): String {
    if (text.isBlank()) return ""
    val at = text.indexOf(needle, ignoreCase = true)
    if (at < 0) return text.take(90).replace('\n', ' ')
    val start = (at - 32).coerceAtLeast(0)
    val end = (at + needle.length + 58).coerceAtMost(text.length)
    val body = text.substring(start, end).replace('\n', ' ')
    return (if (start > 0) "…$body" else body) + if (end < text.length) "…" else ""
}

/** Paints every occurrence of [needle] with [mark]. */
private fun highlight(text: String, needle: String, mark: Color): AnnotatedString = buildAnnotatedString {
    append(text)
    if (needle.isEmpty()) return@buildAnnotatedString
    var index = text.indexOf(needle, ignoreCase = true)
    while (index >= 0) {
        addStyle(SpanStyle(background = mark), index, index + needle.length)
        index = text.indexOf(needle, startIndex = index + needle.length, ignoreCase = true)
    }
}
