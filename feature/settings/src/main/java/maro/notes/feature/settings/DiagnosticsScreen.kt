package maro.notes.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import maro.notes.ui.LocalStrings
import maro.notes.ui.components.InsetGroup
import maro.notes.ui.components.LargeTitle
import maro.notes.ui.components.RowDivider
import maro.notes.ui.components.SectionHeader
import maro.notes.ui.components.TopBar
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText

/**
 * What the app knows about the last problem: the full text of the error, which
 * the user can copy in one tap, plus the device and build it happened on.
 */
@Composable
fun DiagnosticsScreen(
    info: String,
    crashText: String?,
    onClear: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = LocalMaroColors.current
    val clipboard = LocalClipboardManager.current
    val copyLabel = if (strings.isArabic) "نسخ" else "Copy"
    val clearLabel = if (strings.isArabic) "مسح السجل" else "Clear log"

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout)),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar(onBack = onBack, backLabel = strings.settings)
            LazyColumn(contentPadding = PaddingValues(bottom = 60.dp)) {
                item { LargeTitle(strings.diagnostics) }
                item {
                    SectionHeader(strings.deviceInfo)
                    InsetGroup {
                        Text(
                            text = info,
                            style = MaroText.footnote,
                            color = colors.secondaryLabel,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                item {
                    SectionHeader(strings.lastCrash)
                    InsetGroup {
                        if (crashText.isNullOrBlank()) {
                            Text(
                                text = strings.noCrash,
                                style = MaroText.rowSubtitle,
                                color = colors.secondaryLabel,
                                modifier = Modifier.padding(16.dp),
                            )
                        } else {
                            SelectionContainer {
                                Text(
                                    text = crashText,
                                    style = MaroText.footnote.copy(fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                                    color = colors.label,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(320.dp)
                                        .padding(14.dp),
                                )
                            }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(12.dp))
                    InsetGroup {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .pressable(onClick = {
                                    clipboard.setText(AnnotatedString(buildString {
                                        appendLine(info)
                                        appendLine()
                                        appendLine(crashText ?: strings.noCrash)
                                    }))
                                })
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) { Text(copyLabel, style = MaroText.button, color = colors.accent) }
                        RowDivider(startIndent = 16)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .pressable(onClick = onClear)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) { Text(clearLabel, style = MaroText.button, color = colors.destructive) }
                    }
                }
            }
        }
    }
}
