package maro.notes.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Entry point for search.
 *
 * @param onOpenNote opens the editor for a matching note
 * @param onClose leaves search and returns to the list behind it
 */
@Composable
fun SearchRoute(
    onOpenNote: (String) -> Unit,
    onClose: () -> Unit,
) {
    val viewModel: SearchViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    SearchScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onOpenNote = onOpenNote,
        onTag = { viewModel.onQueryChange("#$it") },
        onClose = onClose,
    )
}
