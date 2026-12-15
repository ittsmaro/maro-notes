package maro.notes.feature.trash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

/** Entry point for the recently-deleted destination. */
@Composable
fun TrashRoute(onBack: () -> Unit) {
    val viewModel: TrashViewModel = viewModel()
    val state by viewModel.state.collectAsState()
    TrashScreen(
        notes = state.notes,
        onRestore = { viewModel.onEvent(TrashUiEvent.Restore(it.id)) },
        onDeleteForever = { viewModel.onEvent(TrashUiEvent.DeleteForever(it.id)) },
        onBack = onBack,
    )
}
