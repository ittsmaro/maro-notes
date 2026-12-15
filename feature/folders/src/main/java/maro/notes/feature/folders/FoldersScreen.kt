package maro.notes.feature.folders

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import maro.notes.ui.LocalStrings
import maro.notes.ui.components.CapsuleRow
import maro.notes.ui.components.FloatingSearchBar
import maro.notes.ui.components.FolderGlyph
import maro.notes.ui.components.GlassGroup
import maro.notes.ui.components.GroupButton
import maro.notes.ui.components.Icons
import maro.notes.ui.components.LargeTitle
import maro.notes.ui.components.SectionTitle
import maro.notes.ui.components.mirrorForRtl
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText

/**
 * The folders screen: a large title, floating capsule rows, the actions in glass
 * circles at the top right, and search plus compose floating above the bottom.
 */
@Composable
fun FoldersScreen(
    folders: List<FolderRowUi>,
    smartFolders: List<FolderRowUi> = emptyList(),
    onOpenFolder: (String) -> Unit,
    onNewFolder: () -> Unit,
    onNewSmartFolder: () -> Unit = {},
    onNewNote: () -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onRecentlyDeleted: () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val topInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

    Box(Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            contentPadding = PaddingValues(top = topInset + 56.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { LargeTitle(strings.folders) }
            items(folders, key = { it.id }) { folder ->
                CapsuleRow(
                    onClick = { onOpenFolder(folder.id) },
                    modifier = Modifier.padding(horizontal = Dimens.screenPadding),
                ) {
                    FolderGlyph(size = 26)
                    Spacer(Modifier.width(13.dp))
                    Text(folder.name, style = MaroText.rowTitle, color = colors.label, modifier = Modifier.weight(1f))
                    Text(strings.noteCount(folder.noteCount), style = MaroText.rowSubtitle, color = colors.secondaryLabel)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.ChevronRight,
                        contentDescription = null,
                        tint = colors.tertiaryLabel,
                        modifier = Modifier.size(15.dp).mirrorForRtl(),
                    )
                }
            }
            if (smartFolders.isNotEmpty()) {
                item { SectionTitle(strings.smartFolders) }
                items(smartFolders, key = { it.id }) { folder ->
                    CapsuleRow(
                        onClick = { onOpenFolder(folder.id) },
                        modifier = Modifier.padding(horizontal = Dimens.screenPadding),
                    ) {
                        Icon(Icons.Tag, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(15.dp))
                        Column(Modifier.weight(1f)) {
                            Text(folder.name, style = MaroText.rowTitle, color = colors.label, maxLines = 1)
                            folder.subtitle?.let {
                                Text(it, style = MaroText.footnote, color = colors.secondaryLabel, maxLines = 1)
                            }
                        }
                        Text(strings.noteCount(folder.noteCount), style = MaroText.rowSubtitle, color = colors.secondaryLabel)
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.ChevronRight,
                            contentDescription = null,
                            tint = colors.tertiaryLabel,
                            modifier = Modifier.size(15.dp).mirrorForRtl(),
                        )
                    }
                }
            }
            item {
                CapsuleRow(
                    onClick = onRecentlyDeleted,
                    modifier = Modifier.padding(horizontal = Dimens.screenPadding),
                ) {
                    Icon(Icons.Trash, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(15.dp))
                    Text(strings.recentlyDeleted, style = MaroText.rowTitle, color = colors.label, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.ChevronRight,
                        contentDescription = null,
                        tint = colors.tertiaryLabel,
                        modifier = Modifier.size(15.dp).mirrorForRtl(),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = Dimens.screenPadding, vertical = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassGroup {
                GroupButton(Icons.FolderPlus, onClick = onNewFolder, contentDescription = strings.newFolder)
                Box {
                    GroupButton(Icons.More, onClick = { menuOpen = true }, contentDescription = strings.more)
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.newFolder, style = MaroText.button) },
                            onClick = { menuOpen = false; onNewFolder() },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.newSmartFolder, style = MaroText.button) },
                            onClick = { menuOpen = false; onNewSmartFolder() },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.recentlyDeleted, style = MaroText.button) },
                            onClick = { menuOpen = false; onRecentlyDeleted() },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.settings, style = MaroText.button) },
                            onClick = { menuOpen = false; onSettings() },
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
