package maro.notes.feature.trash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import maro.notes.data.Note
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.MaroText
import maro.notes.ui.components.EmptyState
import maro.notes.ui.components.Icons
import maro.notes.ui.components.LargeTitle
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors

@Composable
fun TrashScreen(
    notes: List<Note>,
    onRestore: (Note) -> Unit,
    onDeleteForever: (Note) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack, backLabel = strings.folders)
            LazyColumn(contentPadding = PaddingValues(bottom = 60.dp)) {
                item { LargeTitle(strings.recentlyDeleted) }
                if (notes.isEmpty()) {
                    item { EmptyState(strings.emptyTrash, "") }
                }
                items(notes, key = { it.id }) { note ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = Dimens.screenPadding, end = 8.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(note.title.ifBlank { "New Note" }, style = MaroText.rowTitle.copy(fontFamily = MaroText.forText(note.title)), color = colors.label, maxLines = 1)
                                Spacer(Modifier.height(2.dp))
                                Text(note.preview.ifBlank { " " }, style = MaroText.rowSubtitle.copy(fontFamily = MaroText.forText(note.preview)), color = colors.secondaryLabel, maxLines = 1)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .pressable(onClick = { onRestore(note) })
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(strings.restore, style = MaroText.footnote, color = colors.accent)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .pressable(onClick = { onDeleteForever(note) })
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Trash, contentDescription = strings.deleteForever, tint = colors.destructive, modifier = Modifier.size(18.dp))
                            }
                        }
                        RowDivider(startIndent = 24)
                    }
                }
            }
        }
    }
}
