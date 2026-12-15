package maro.notes.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import maro.notes.data.ThemeMode
import maro.notes.ui.LocalStrings
import maro.notes.ui.theme.MaroText
import maro.notes.ui.components.Icons
import maro.notes.ui.components.mirrorForRtl
import maro.notes.ui.components.InsetGroup
import maro.notes.ui.components.LargeTitle
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.SectionHeader
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Accents
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    accentId: String,
    onThemeMode: (ThemeMode) -> Unit,
    onAccent: (String) -> Unit,
    appLock: Boolean = false,
    onAppLock: (Boolean) -> Unit = {},
    language: String = "system",
    onLanguage: (String) -> Unit = {},
    onBack: () -> Unit,
    versionName: String,
    onDiagnostics: () -> Unit = {},
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack, backLabel = strings.folders)
            LazyColumn(contentPadding = PaddingValues(bottom = 60.dp)) {
                item { LargeTitle(strings.settings) }
                item {
                    SectionHeader(strings.appearance)
                    InsetGroup {
                        ThemeModeRow(strings.system, themeMode == ThemeMode.SYSTEM) { onThemeMode(ThemeMode.SYSTEM) }
                        RowDivider(startIndent = 20)
                        ThemeModeRow(strings.light, themeMode == ThemeMode.LIGHT) { onThemeMode(ThemeMode.LIGHT) }
                        RowDivider(startIndent = 20)
                        ThemeModeRow(strings.dark, themeMode == ThemeMode.DARK) { onThemeMode(ThemeMode.DARK) }
                    }
                }
                item {
                    SectionHeader(strings.accentColor)
                    InsetGroup {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Accents.forEach { accent ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(accent.color(colors.isDark))
                                        .then(
                                            if (accent.id == accentId) Modifier.border(2.dp, colors.label.copy(alpha = 0.35f), CircleShape)
                                            else Modifier
                                        )
                                        .pressable(onClick = { onAccent(accent.id) }),
                                )
                            }
                        }
                    }
                }
                item {
                    SectionHeader(strings.language)
                    InsetGroup {
                        ThemeModeRow(strings.languageSystem, language == "system") { onLanguage("system") }
                        RowDivider(startIndent = 20)
                        ThemeModeRow(strings.english, language == "en") { onLanguage("en") }
                        RowDivider(startIndent = 20)
                        ThemeModeRow(strings.arabicName, language == "ar") { onLanguage("ar") }
                    }
                }
                item {
                    SectionHeader(strings.security)
                    InsetGroup {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(strings.appLock, style = MaroText.rowTitle, color = colors.label)
                                Spacer(Modifier.height(2.dp))
                                Text(strings.appLockHint, style = MaroText.footnote, color = colors.secondaryLabel)
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(checked = appLock, onCheckedChange = onAppLock)
                        }
                    }
                }
                item {
                    SectionHeader(strings.diagnostics)
                    InsetGroup {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pressable(onClick = onDiagnostics)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Text(strings.diagnostics, style = MaroText.rowTitle, color = colors.label, modifier = Modifier.weight(1f))
                            Icon(Icons.ChevronLeft, contentDescription = null, tint = colors.tertiaryLabel, modifier = Modifier.size(16.dp).mirrorForRtl())
                        }
                    }
                }
                item {
                    SectionHeader(strings.about)
                    InsetGroup {
                        Column(Modifier.padding(16.dp)) {
                            Text("Maro Notes", style = MaroText.rowTitle, color = colors.label)
                            Spacer(Modifier.height(4.dp))
                            Text(strings.aboutText, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
                            Spacer(Modifier.height(6.dp))
                            Text("${strings.version} $versionName", style = MaroText.footnote, color = colors.tertiaryLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaroText.rowTitle, color = colors.label, modifier = Modifier.weight(1f))
        if (selected) {
            Icon(Icons.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
        }
    }
}
