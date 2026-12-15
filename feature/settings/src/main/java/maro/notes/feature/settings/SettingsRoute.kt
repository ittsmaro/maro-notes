package maro.notes.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Entry point for the settings destination.
 *
 * @param versionName shown in the About card
 * @param onBack pops back to the folders screen
 */
@Composable
fun SettingsRoute(versionName: String, onBack: () -> Unit, onDiagnostics: () -> Unit = {}) {
    val viewModel: SettingsViewModel = viewModel()
    val themeMode by viewModel.themeMode.collectAsState()
    val accentId by viewModel.accent.collectAsState()
    val appLock by viewModel.appLock.collectAsState()
    val language by viewModel.language.collectAsState()
    SettingsScreen(
        themeMode = themeMode,
        accentId = accentId,
        onThemeMode = { viewModel.onEvent(SettingsUiEvent.SetTheme(it)) },
        onAccent = { viewModel.onEvent(SettingsUiEvent.SetAccent(it)) },
        appLock = appLock,
        onAppLock = { viewModel.onEvent(SettingsUiEvent.SetAppLock(it)) },
        language = language,
        onLanguage = { viewModel.onEvent(SettingsUiEvent.SetLanguage(it)) },
        onBack = onBack,
        versionName = versionName,
        onDiagnostics = onDiagnostics,
    )
}
