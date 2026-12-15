package maro.notes.feature.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import maro.notes.data.Graph
import maro.notes.data.Note

/** Everything the recently-deleted screen renders. Immutable. */
data class TrashUiState(val notes: List<Note> = emptyList())

/** Actions available on a deleted note. */
sealed interface TrashUiEvent {
    data class Restore(val id: String) : TrashUiEvent
    data class DeleteForever(val id: String) : TrashUiEvent
}

/** Lists deleted notes, newest deletion first. */
class TrashViewModel : ViewModel() {

    val state: StateFlow<TrashUiState> = Graph.repo.data
        .map { data -> TrashUiState(data.notes.filter { it.trashed }.sortedByDescending { it.deletedAt ?: it.updatedAt }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrashUiState())

    fun onEvent(event: TrashUiEvent) {
        when (event) {
            is TrashUiEvent.Restore -> Graph.repo.restoreNote(event.id)
            is TrashUiEvent.DeleteForever -> Graph.repo.deleteForever(event.id)
        }
    }
}
