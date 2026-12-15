package maro.notes.feature.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import maro.notes.data.Graph
import maro.notes.data.ThemeMode

/** Settings the user can change. */
sealed interface SettingsUiEvent {
    data class SetTheme(val mode: ThemeMode) : SettingsUiEvent
    data class SetAccent(val id: String) : SettingsUiEvent
    data class SetAppLock(val enabled: Boolean) : SettingsUiEvent
}

/** Reads and writes the appearance settings. */
class SettingsViewModel : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = Graph.settings.themeMode
    val accent: StateFlow<String> = Graph.settings.accent
    val appLock: StateFlow<Boolean> = Graph.settings.appLock

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.SetTheme -> Graph.settings.setTheme(event.mode)
            is SettingsUiEvent.SetAccent -> Graph.settings.setAccent(event.id)
            is SettingsUiEvent.SetAppLock -> Graph.settings.setAppLock(event.enabled)
        }
    }
}
