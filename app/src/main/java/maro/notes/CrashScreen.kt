package maro.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shown instead of letting the app close: the whole error text, selectable,
 * with a copy button, so a problem can be reported instead of guessed at.
 */
@Composable
fun CrashScreen(
    stack: String,
    info: String,
    onRestart: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val bg = if (dark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val card = if (dark) Color(0xFF1C1C1E) else Color.White
    val label = if (dark) Color.White else Color.Black
    val secondary = if (dark) Color(0x99EBEBF5) else Color(0x993C3C43)
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val full = "$info\n\n$stack"

    Column(
        Modifier
            .fillMaxSize()
            .background(bg)
            .safeDrawingPadding()
            .padding(20.dp),
    ) {
        Text(
            text = "Maro Notes hit a problem",
            color = label,
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "The app stayed open so you can copy this text. Nothing was deleted.",
            color = secondary,
            fontSize = 14.sp,
            fontFamily = FontFamily.SansSerif,
        )
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(card)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
        ) {
            SelectionContainer {
                Text(
                    text = full,
                    color = label,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(full))
                    copied = true
                },
                modifier = Modifier.weight(1f),
            ) { Text(if (copied) "Copied" else "Copy") }
            Button(
                onClick = onRestart,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFCC00), contentColor = Color.Black),
            ) { Text("Back to notes") }
        }
    }
}
