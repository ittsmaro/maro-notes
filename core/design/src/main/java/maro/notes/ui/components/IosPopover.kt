package maro.notes.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import maro.notes.ui.theme.LocalMaroColors
import maro.notes.ui.theme.MaroText

/**
 * A menu the way iOS shows one next to the thing it acts on: a rounded card with
 * an arrow pointing at the row, springing open instead of dropping down flat.
 *
 * Place it inside the same `Box` as the button it belongs to: the popup is
 * positioned from that box's bounds, so it opens under the button and stays on
 * screen at both edges.
 */
@Composable
fun IosPopover(
    expanded: Boolean,
    onDismiss: () -> Unit,
    width: androidx.compose.ui.unit.Dp = 230.dp,
    anchor: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalMaroColors.current
    val density = LocalDensity.current
    val gap = with(density) { 8.dp.roundToPx() }
    val margin = with(density) { 8.dp.roundToPx() }
    val widthPx = with(density) { width.roundToPx() }
    var anchorRect by remember { mutableStateOf(IntRect.Zero) }
    val state = remember { MutableTransitionState(false).apply { targetState = true } }

    Box(
        Modifier.onGloballyPositioned { coords ->
            anchorRect = coords.boundsInWindow().roundToIntRect()
        },
    ) { anchor() }

    if (!expanded) return
    val windowWidth = with(density) {
        androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp.roundToPx()
    }
    val x = (anchorRect.right - widthPx).coerceIn(margin, (windowWidth - widthPx - margin).coerceAtLeast(margin))
    val y = anchorRect.bottom + gap

    Popup(
        alignment = Alignment.TopStart,
        offset = IntOffset(x, y),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Box {
            // the little arrow that points back at the button
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 18.dp)
                    .offset(y = 4.dp)
                    .size(14.dp)
                    .rotate(45f)
                    .background(colors.card),
            )
            AnimatedVisibility(
                visibleState = state,
                enter = scaleIn(
                    initialScale = 0.9f,
                    transformOrigin = TransformOrigin(0.85f, 0f),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.8f),
                ) + fadeIn(animationSpec = tween(120)),
                exit = scaleOut(targetScale = 0.94f, transformOrigin = TransformOrigin(0.85f, 0f)) + fadeOut(animationSpec = tween(90)),
            ) {
                Column(
                    Modifier
                        .width(width)
                        .shadow(16.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.card),
                ) {
                    Box(Modifier.fillMaxWidth().height(10.dp))
                    content()
                    Box(Modifier.fillMaxWidth().height(6.dp))
                }
            }
        }
    }
}

/** One row inside a popover. */
@Composable
fun PopoverItem(
    text: String,
    onClick: () -> Unit,
    destructive: Boolean = false,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val colors = LocalMaroColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (destructive) colors.destructive else colors.label,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaroText.button,
            color = if (destructive) colors.destructive else colors.label,
        )
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
            .height(0.5.dp)
            .background(colors.separator),
    )
}
