package maro.notes.feature.folders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Entry point for the folders destination: owns the view model and hands the
 * screen an immutable state plus navigation callbacks.
 */
@Composable
fun FoldersRoute(
    onOpenFolder: (String) -> Unit,
    onNewNote: (String) -> Unit,
    onNewSmartFolder: () -> Unit = {},
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onRecentlyDeleted: () -> Unit,
) {
    val viewModel: FoldersViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    FoldersScreen(
        folders = state.folders,
        smartFolders = state.smartFolders,
        onOpenFolder = onOpenFolder,
        onNewSmartFolder = onNewSmartFolder,
        onNewFolder = { viewModel.onEvent(FoldersUiEvent.CreateFolder("New Folder")) },
        onNewNote = {
            val first = state.folders.firstOrNull()
            if (first != null) onNewNote(first.id)
        },
        onSearch = onSearch,
        onSettings = onSettings,
        onRecentlyDeleted = onRecentlyDeleted,
    )
}
