package maro.notes.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import maro.notes.data.Graph
import maro.notes.data.Note

/** What the search screen shows for the current query. */
data class SearchUiState(
    val query: String = "",
    val results: List<Note> = emptyList(),
    val tags: List<String> = emptyList(),
    val loading: Boolean = true,
) {
    val showingResults: Boolean get() = query.isNotBlank()
}

/** Live search over every note, plus the tags currently in use. */
class SearchViewModel : ViewModel() {

    private val query = MutableStateFlow("")

    val state: StateFlow<SearchUiState> = combine(Graph.repo.data, query) { data, text ->
        val needle = text.trim()
        SearchUiState(
            query = text,
            results = if (needle.isEmpty()) emptyList() else data.notes
                .filter { !it.trashed }
                .filter {
                    it.title.contains(needle, ignoreCase = true) ||
                        it.plainText.contains(needle, ignoreCase = true)
                }
                .sortedByDescending { it.updatedAt },
            tags = data.notes
                .filter { !it.trashed }
                .flatMap { it.tags }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .map { it.key },
            loading = false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun onQueryChange(text: String) {
        query.value = text
    }
}
