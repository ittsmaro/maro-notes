package maro.notes.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * A continuous-corner shape ("squircle"), approximating Apple's corners.
 *
 * A plain rounded rectangle turns with a constant radius; Apple's corners ease into the
 * straight edge. Each corner is drawn with a cubic Bezier whose control points sit at
 * [SMOOTHING] of the radius, which is what makes the curve read as continuous.
 */
class SquircleShape(private val corner: Dp = 10.dp, private val smoothing: Float = 0.45f) : Shape {

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val r = with(density) { corner.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2f)
        val k = r * smoothing
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(r, 0f)
            lineTo(w - r, 0f)
            cubicTo(w - k, 0f, w, k, w, r)
            lineTo(w, h - r)
            cubicTo(w, h - k, w - k, h, w - r, h)
            lineTo(r, h)
            cubicTo(k, h, 0f, h - k, 0f, h - r)
            lineTo(0f, r)
            cubicTo(0f, k, k, 0f, r, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

fun squircle(corner: Dp) = SquircleShape(corner)
