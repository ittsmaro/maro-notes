package maro.notes.feature.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import maro.notes.data.Note

/**
 * Entry point for the notes list of one folder.
 *
 * @param folderId folder whose notes are listed
 * @param onOpenNote opens the editor for a note id
 * @param onNewNote creates a note in this folder and opens it
 * @param onBack pops back to the folders screen
 */
@Composable
fun NotesRoute(
    folderId: String,
    onOpenNote: (String) -> Unit,
    onNewNote: () -> Unit,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onRename: () -> Unit,
    onDeleteFolder: () -> Unit,
    onNoteTrashed: (Note) -> Unit = {},
    onToggleLock: (Note) -> Unit = {},
) {
    val viewModel: NotesViewModel = viewModel(
        key = "notes-$folderId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = NotesViewModel(folderId) as T
        },
    )
    val state by viewModel.state.collectAsState()
    NotesListScreen(
        title = state.folderName,
        notes = state.notes,
        onOpenNote = onOpenNote,
        onNewNote = onNewNote,
        onBack = onBack,
        onSearch = onSearch,
        onRename = onRename,
        onDeleteFolder = onDeleteFolder,
        onDeleteNote = { note ->
            viewModel.onEvent(NotesUiEvent.Trash(note.id))
            onNoteTrashed(note)
        },
        onTogglePin = { note -> viewModel.onEvent(NotesUiEvent.TogglePin(note.id)) },
        onToggleLock = onToggleLock,
    )
}
