package maro.notes.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import maro.notes.ui.theme.Dimens
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText

/** The radius Apple uses for a row that floats on the grouped background. */
val CapsuleRadius: Dp = 26.dp

/**
 * A white capsule row on the grouped background: no separators, no ripple. The
 * row dims slightly under the finger, which is what a tap feels like on iOS.
 */
@Composable
fun CapsuleRow(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: Dp = 16.dp,
    minHeight: Dp = 64.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = LocalMaroColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.9f),
        label = "rowPress",
    )
    val dim by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "rowDim",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(CapsuleRadius))
            .background(colors.card)
            .background(colors.label.copy(alpha = 0.05f * dim))
            .pressable(interactionSource = interaction, onClick = onClick)
            .heightIn(min = minHeight)
            .padding(horizontal = contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** A circular glass button, the iOS 26 way to carry a bar action. */
@Composable
fun GlassCircle(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String? = null,
    tint: Color? = null,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    filled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMaroColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.85f),
        label = "circlePress",
    )
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .shadow(if (colors.isDark) 0.dp else 6.dp, CircleShape)
            .clip(CircleShape)
            .background(if (filled) colors.accent else colors.card)
            .then(if (filled) Modifier else Modifier.border(0.5.dp, colors.label.copy(alpha = 0.08f), CircleShape))
            .pressable(interactionSource = interaction, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: if (filled) colors.onAccent else colors.label,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** A capsule that groups a few circular buttons, like the top-right bar group. */
@Composable
fun GlassGroup(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val colors = LocalMaroColors.current
    Row(
        modifier = modifier
            .shadow(if (colors.isDark) 0.dp else 6.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(colors.card)
            .border(0.5.dp, colors.label.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** A bar action inside a [GlassGroup]: no own background, just the glyph. */
@Composable
fun GroupButton(
    icon: ImageVector? = null,
    onClick: () -> Unit,
    contentDescription: String? = null,
    tint: Color? = null,
    enabled: Boolean = true,
    label: String? = null,
) {
    val colors = LocalMaroColors.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "groupPress",
    )
    Box(
        modifier = Modifier
            .size(36.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(colors.label.copy(alpha = if (pressed) 0.06f else 0f))
            .pressable(enabled = enabled, interactionSource = interaction, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaroText.button.copy(fontSize = 16.sp),
                color = tint ?: if (enabled) colors.label else colors.tertiaryLabel,
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint ?: if (enabled) colors.label else colors.tertiaryLabel,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

/** Section title in the size Apple uses above a group of rows. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    val colors = LocalMaroColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Dimens.screenPadding, end = Dimens.screenPadding, top = 18.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaroText.sectionTitle,
            color = colors.label,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** The floating search + compose bar that sits above the home indicator. */
@Composable
fun FloatingSearchBar(
    searchLabel: String,
    onSearch: () -> Unit,
    onCompose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalMaroColors.current
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = Dimens.screenPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .shadow(if (colors.isDark) 0.dp else 6.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(colors.card)
                .border(0.5.dp, colors.label.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                .pressable(onClick = onSearch)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Search, contentDescription = null, tint = colors.secondaryLabel, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text(searchLabel, style = MaroText.rowSubtitle, color = colors.secondaryLabel)
        }
        GlassCircle(
            icon = Icons.Compose,
            onClick = onCompose,
            contentDescription = null,
            size = 44.dp,
            iconSize = 21.dp,
        )
    }
}
