package maro.notes.security

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import maro.notes.ui.LocalStrings
import maro.notes.ui.components.Icons
import maro.notes.ui.components.pressable
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText

/**
 * The screen that stands in front of locked content. It never shows what is
 * behind it, and it says plainly when the device cannot check the user instead
 * of offering a button that cannot work.
 */
@Composable
fun LockScreen(
    title: String,
    subtitle: String,
    available: Boolean,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMaroColors.current
    val strings = LocalStrings.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
            .padding(horizontal = Dimens.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Lock, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaroText.rowTitle, color = colors.label, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (available) subtitle else strings.biometricUnavailableHint,
            style = MaroText.rowSubtitle,
            color = colors.secondaryLabel,
            textAlign = TextAlign.Center,
        )
        if (available) {
            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accent)
                    .pressable(onClick = onUnlock),
                contentAlignment = Alignment.Center,
            ) {
                Text(strings.unlock, style = MaroText.button, color = colors.onAccent)
            }
        }
    }
}
