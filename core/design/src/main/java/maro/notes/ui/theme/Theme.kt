package maro.notes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.Typography
import maro.notes.design.R

data class AccentColor(
    val id: String,
    val name: String,
    val light: Color,
    val dark: Color,
    val onAccentDark: Color = Color.Black,
) {
    fun color(isDark: Boolean): Color = if (isDark) dark else light
}

val Accents = listOf(
    AccentColor("yellow", "Yellow", Color(0xFFFFCC00), Color(0xFFFFD60A)),
    AccentColor("blue", "Blue", Color(0xFF007AFF), Color(0xFF0A84FF), Color.White),
    AccentColor("green", "Green", Color(0xFF34C759), Color(0xFF30D158)),
    AccentColor("pink", "Pink", Color(0xFFFF2D55), Color(0xFFFF375F), Color.White),
    AccentColor("purple", "Purple", Color(0xFFAF52DE), Color(0xFFBF5AF2), Color.White),
    AccentColor("orange", "Orange", Color(0xFFFF9500), Color(0xFFFF9F0A)),
    AccentColor("graphite", "Graphite", Color(0xFF8E8E93), Color(0xFF98989D), Color.White),
)

fun accentById(id: String): AccentColor = Accents.firstOrNull { it.id == id } ?: Accents.first()

data class MaroColors(
    val accent: Color,
    val onAccent: Color,
    val background: Color,
    val card: Color,
    val elevated: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val separator: Color,
    val searchFill: Color,
    val barBackground: Color,
    val destructive: Color,
    val isDark: Boolean,
)

val LocalMaroColors = staticCompositionLocalOf {
    MaroColors(
        accent = Color(0xFFFFCC00),
        onAccent = Color.Black,
        background = Color(0xFFF2F2F7),
        card = Color.White,
        elevated = Color.White,
        label = Color.Black,
        secondaryLabel = Color(0x993C3C43),
        tertiaryLabel = Color(0x4D3C3C43),
        separator = Color(0x4A3C3C43),
        searchFill = Color(0xFFE3E3E8),
        barBackground = Color(0xFFF9F9F9),
        destructive = Color(0xFFFF3B30),
        isDark = false,
    )
}

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

val MaroTypography = Typography(
    displayLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 41.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 25.sp),
    titleSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp),
    labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
)

object MaroText {
    val largeTitle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 41.sp, letterSpacing = (-0.4).sp)
    val navTitle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp)
    val rowTitle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp)
    val rowSubtitle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 20.sp)
    val footnote = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp)
    val sectionHeader = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.2.sp)
    val button = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 22.sp)
}

@Composable
fun MaroTheme(
    dark: Boolean = isSystemInDarkTheme(),
    accentId: String = "yellow",
    content: @Composable () -> Unit,
) {
    val accent = accentById(accentId)
    val colors = if (dark) {
        MaroColors(
            accent = accent.dark,
            onAccent = accent.onAccentDark,
            background = Color(0xFF000000),
            card = Color(0xFF1C1C1E),
            elevated = Color(0xFF2C2C2E),
            label = Color(0xFFFFFFFF),
            secondaryLabel = Color(0x99EBEBF5),
            tertiaryLabel = Color(0x4DEBEBF5),
            separator = Color(0x99545458),
            searchFill = Color(0xFF1C1C1E),
            barBackground = Color(0xFF1C1C1E),
            destructive = Color(0xFFFF453A),
            isDark = true,
        )
    } else {
        MaroColors(
            accent = accent.light,
            onAccent = accent.onAccentDark,
            background = Color(0xFFF2F2F7),
            card = Color(0xFFFFFFFF),
            elevated = Color(0xFFFFFFFF),
            label = Color(0xFF000000),
            secondaryLabel = Color(0x993C3C43),
            tertiaryLabel = Color(0x4D3C3C43),
            separator = Color(0x4A3C3C43),
            searchFill = Color(0xFFE3E3E8),
            barBackground = Color(0xFFF9F9F9),
            destructive = Color(0xFFFF3B30),
            isDark = false,
        )
    }
    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.background,
            onBackground = colors.label,
            surface = colors.card,
            onSurface = colors.label,
            surfaceVariant = colors.elevated,
            onSurfaceVariant = colors.secondaryLabel,
            error = colors.destructive,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.background,
            onBackground = colors.label,
            surface = colors.card,
            onSurface = colors.label,
            surfaceVariant = colors.elevated,
            onSurfaceVariant = colors.secondaryLabel,
            error = colors.destructive,
        )
    }
    CompositionLocalProvider(LocalMaroColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = MaroTypography, content = content)
    }
}

object Dimens {
    val screenPadding = 20.dp
    val rowPadding = 16.dp
    val rowHeight = 44.dp
    val corner = 10.dp
}
