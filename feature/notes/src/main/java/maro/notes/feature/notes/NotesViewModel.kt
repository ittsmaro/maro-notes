package maro.notes.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import maro.notes.data.Graph
import maro.notes.data.Note

/** Everything the notes list renders for one folder. Immutable. */
data class NotesUiState(
    val folderName: String = "",
    val notes: List<Note> = emptyList(),
    val loading: Boolean = true,
)

/** What the user can do with a note from the list. */
sealed interface NotesUiEvent {
    data class TogglePin(val id: String) : NotesUiEvent
    data class Trash(val id: String) : NotesUiEvent
    data class Restore(val id: String) : NotesUiEvent
    data class Move(val id: String, val folderId: String) : NotesUiEvent
    data class RenameFolder(val name: String) : NotesUiEvent
}

/**
 * State for one folder's note list. Pinned notes come first, then newest first,
 * which is the order the list shows.
 */
class NotesViewModel(private val folderId: String) : ViewModel() {

    val state: StateFlow<NotesUiState> = Graph.repo.data
        .map { data ->
            NotesUiState(
                folderName = data.folders.firstOrNull { it.id == folderId }?.name.orEmpty(),
                notes = data.notes
                    .filter { it.folderId == folderId && !it.trashed }
                    .sortedWith(compareByDescending<Note> { it.pinned }.thenByDescending { it.updatedAt }),
                loading = false,
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesUiState())

    fun onEvent(event: NotesUiEvent) {
        when (event) {
            is NotesUiEvent.TogglePin -> {
                val note = Graph.repo.note(event.id) ?: return
                Graph.repo.setPinned(event.id, !note.pinned)
            }
            is NotesUiEvent.Trash -> Graph.repo.trashNote(event.id)
            is NotesUiEvent.Restore -> Graph.repo.restoreNote(event.id)
            is NotesUiEvent.Move -> Graph.repo.moveNote(event.id, event.folderId)
            is NotesUiEvent.RenameFolder -> Graph.repo.renameFolder(folderId, event.name)
        }
    }
}
