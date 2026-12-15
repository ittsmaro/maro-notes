package maro.notes.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import maro.notes.ui.theme.MaroText
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.squircle

@Composable
fun Modifier.pressable(
    onClick: () -> Unit,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
): Modifier {
    val colors = LocalMaroColors.current
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed) 0.10f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "press",
    )
    return this
        .background(colors.label.copy(alpha = alpha))
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}

/** Flips a directional glyph (chevron, arrow) when the layout is right-to-left. */
@Composable
fun Modifier.mirrorForRtl(): Modifier {
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    return if (rtl) this.graphicsLayer { scaleX = -1f } else this
}

@Composable
fun TopBar(
    smallTitle: String? = null,
    onBack: (() -> Unit)? = null,
    backLabel: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .pressable(onClick = onBack)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.ChevronLeft,
                    contentDescription = "Back",
                    tint = colors.accent,
                    modifier = Modifier.size(26.dp).mirrorForRtl(),
                )
                if (backLabel != null) {
                    Text(backLabel, style = MaroText.button, color = colors.accent, maxLines = 1)
                }
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        Spacer(Modifier.weight(1f))
        if (smallTitle != null) {
            Text(
                text = smallTitle,
                style = MaroText.navTitle,
                color = colors.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

@Composable
fun LargeTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaroText.largeTitle,
        color = LocalMaroColors.current.label,
        modifier = modifier.padding(start = Dimens.screenPadding, end = Dimens.screenPadding, top = 2.dp, bottom = 10.dp),
    )
}

@Composable
fun SearchPill(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalMaroColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenPadding)
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.searchFill)
            .pressable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Search, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
    }
}

@Composable
fun InsetGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalMaroColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenPadding)
            .shadow(if (colors.isDark) 0.dp else 4.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(colors.card)
            .padding(vertical = 2.dp),
        content = content,
    )
}

@Composable
fun RowDivider(startIndent: Int = 0, endIndent: Int = 0) {
    val colors = LocalMaroColors.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = startIndent.dp, end = endIndent.dp)
            .height(0.5.dp)
            .background(colors.separator),
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaroText.sectionTitle,
        color = LocalMaroColors.current.label,
        modifier = modifier.padding(start = Dimens.screenPadding, top = 18.dp, bottom = 8.dp),
    )
}

@Composable
fun IconTile(
    icon: ImageVector,
    size: Int = 29,
    corner: Int = 7,
    tint: Color? = null,
    background: Color? = null,
) {
    val colors = LocalMaroColors.current
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(corner.dp))
            .background(background ?: colors.accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint ?: colors.accent,
            modifier = Modifier.size((size * 0.62f).dp),
        )
    }
}

/**
 * Apple's circled-ellipsis button: a filled accent circle with three white dots.
 */
@Composable
fun CircledEllipsis(size: Int = 24) {
    val colors = LocalMaroColors.current
    Canvas(Modifier.size(size.dp)) {
        drawCircle(color = colors.accent)
        val dot = this.size.minDimension * 0.072f
        val cy = this.size.height / 2f
        val gap = this.size.width * 0.205f
        listOf(-gap, 0f, gap).forEach { dx ->
            drawCircle(color = Color.White, radius = dot, center = Offset(this.size.width / 2f + dx, cy))
        }
    }
}

@Composable
fun FolderGlyph(size: Int = 26) {
    val colors = LocalMaroColors.current
    Icon(
        imageVector = Icons.Folder,
        contentDescription = null,
        tint = colors.accent,
        modifier = Modifier.size(size.dp),
    )
}

@Composable
fun RoundButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 56,
) {
    val colors = LocalMaroColors.current
    Box(
        modifier = modifier
            .size(size.dp)
            .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
            .clip(CircleShape)
            .background(colors.accent)
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size((size * 0.42f).dp))
    }
}

@Composable
fun ToolbarIcon(icon: ImageVector, label: String, onClick: () -> Unit, enabled: Boolean = true) {
    val colors = LocalMaroColors.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .pressable(onClick = onClick, enabled = enabled),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (enabled) colors.accent else colors.tertiaryLabel,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    val colors = LocalMaroColors.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 90.dp, start = 40.dp, end = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaroText.rowTitle, color = colors.label)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
    }
}
