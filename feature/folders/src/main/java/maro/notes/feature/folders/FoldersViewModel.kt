package maro.notes.feature.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import maro.notes.data.Graph
import maro.notes.data.NotesData

/** One folder as the folders screen shows it. */
data class FolderRowUi(val id: String, val name: String, val noteCount: Int)

/** Everything the folders screen renders. Immutable. */
data class FoldersUiState(
    val folders: List<FolderRowUi> = emptyList(),
    val loading: Boolean = true,
)

/** What the user can do on the folders screen. */
sealed interface FoldersUiEvent {
    data class CreateFolder(val name: String) : FoldersUiEvent
    data class RenameFolder(val id: String, val name: String) : FoldersUiEvent
    data class DeleteFolder(val id: String) : FoldersUiEvent
}

/**
 * Holds the folders screen state. The repository is the single source of truth;
 * the view model only maps it into an immutable [FoldersUiState].
 */
class FoldersViewModel : ViewModel() {

    val state: StateFlow<FoldersUiState> = Graph.repo.data
        .map { data -> FoldersUiState(folders = data.toRows(), loading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoldersUiState())

    fun onEvent(event: FoldersUiEvent) {
        when (event) {
            is FoldersUiEvent.CreateFolder -> Graph.repo.createFolder(event.name)
            is FoldersUiEvent.RenameFolder -> Graph.repo.renameFolder(event.id, event.name)
            is FoldersUiEvent.DeleteFolder -> Graph.repo.deleteFolder(event.id)
        }
    }
}

private fun NotesData.toRows(): List<FolderRowUi> = folders.map { folder ->
    FolderRowUi(
        id = folder.id,
        name = folder.name,
        noteCount = notes.count { it.folderId == folder.id && !it.trashed },
    )
}
