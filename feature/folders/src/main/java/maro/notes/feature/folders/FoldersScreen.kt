package maro.notes.feature.folders

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.MaroText
import maro.notes.ui.components.FolderGlyph
import maro.notes.ui.components.CircledEllipsis
import maro.notes.ui.components.Icons
import maro.notes.ui.components.InsetGroup
import maro.notes.ui.components.LargeTitle
import maro.notes.ui.components.RoundButton
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.SearchPill
import maro.notes.ui.components.SectionHeader
import maro.notes.ui.components.mirrorForRtl
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.squircle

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
    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 24
        }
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
    val topInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

    Box(Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = topInset + 44.dp, bottom = 140.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item { LargeTitle(strings.folders) }
            item {
                SearchPill(text = strings.search, onClick = onSearch)
                Spacer(Modifier.height(16.dp))
            }
            item {
                InsetGroup {
                    folders.forEachIndexed { index, folder ->
                        FolderRow(
                            name = folder.name,
                            count = strings.noteCount(folder.noteCount),
                            onClick = { onOpenFolder(folder.id) },
                        )
                        if (index != folders.lastIndex) RowDivider(startIndent = 44)
                    }
                }
            }
            if (smartFolders.isNotEmpty()) {
                item { SectionHeader(strings.smartFolders) }
                item {
                    InsetGroup {
                        smartFolders.forEachIndexed { index, folder ->
                            SmartFolderRow(
                                name = folder.name,
                                subtitle = folder.subtitle,
                                count = strings.noteCount(folder.noteCount),
                                onClick = { onOpenFolder(folder.id) },
                            )
                            if (index != smartFolders.lastIndex) RowDivider(startIndent = 44)
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(22.dp))
                InsetGroup {
                    SimpleRow(
                        icon = Icons.Trash,
                        title = strings.recentlyDeleted,
                        onClick = onRecentlyDeleted,
                    )
                }
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.barBackground.copy(alpha = barAlpha))
                .statusBarsPadding(),
        ) {
            TopBar(
                smallTitle = if (smallAlpha > 0.5f) strings.folders else null,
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
private fun FolderRow(name: String, count: String, onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FolderGlyph(size = 26)
        Spacer(Modifier.width(13.dp))
        Text(name, style = MaroText.rowTitle, color = colors.label, modifier = Modifier.weight(1f))
        Text(count, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.ChevronRight, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(16.dp).mirrorForRtl())
    }
}

@Composable
private fun SmartFolderRow(name: String, subtitle: String?, count: String, onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Tag, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaroText.rowTitle, color = colors.label, maxLines = 1)
            if (subtitle != null) {
                Text(subtitle, style = MaroText.footnote, color = colors.secondaryLabel, maxLines = 1)
            }
        }
        Text(count, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.ChevronRight, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(16.dp).mirrorForRtl())
    }
}

@Composable
fun SimpleRow(
    icon: ImageVector,
    title: String,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.pressable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: colors.secondaryLabel, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(13.dp))
        Text(title, style = MaroText.rowTitle, color = colors.label, modifier = Modifier.weight(1f))
        if (onClick != null) {
            Icon(Icons.ChevronRight, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(16.dp).mirrorForRtl())
        }
    }
}
