package maro.notes.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object Icons {
    val ChevronLeft: ImageVector by lazy {
        ImageVector.Builder("ChevronLeft", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(15f, 4f); lineTo(7.5f, 12f); lineTo(15f, 20f)
            }
        }.build()
    }
    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder("ChevronRight", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
            }
        }.build()
    }
    val Search: ImageVector by lazy {
        ImageVector.Builder("Search", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round) {
                moveTo(10.5f, 3.5f)
                arcTo(7f, 7f, 0f, true, true, 10.49f, 3.5f)
                close()
                moveTo(16f, 16f); lineTo(21f, 21f)
            }
        }.build()
    }
    val Folder: ImageVector by lazy {
        ImageVector.Builder("Folder", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(2.5f, 6.5f)
                curveTo(2.5f, 5.4f, 3.4f, 4.5f, 4.5f, 4.5f)
                lineTo(9.2f, 4.5f)
                lineTo(11f, 6.6f)
                lineTo(19.5f, 6.6f)
                curveTo(20.6f, 6.6f, 21.5f, 7.5f, 21.5f, 8.6f)
                lineTo(21.5f, 17.5f)
                curveTo(21.5f, 18.6f, 20.6f, 19.5f, 19.5f, 19.5f)
                lineTo(4.5f, 19.5f)
                curveTo(3.4f, 19.5f, 2.5f, 18.6f, 2.5f, 17.5f)
                close()
            }
        }.build()
    }
    val FolderPlus: ImageVector by lazy {
        ImageVector.Builder("FolderPlus", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(3f, 7f)
                curveTo(3f, 6.2f, 3.6f, 5.5f, 4.5f, 5.5f)
                lineTo(9f, 5.5f)
                lineTo(10.8f, 7.6f)
                lineTo(19.5f, 7.6f)
                curveTo(20.3f, 7.6f, 21f, 8.2f, 21f, 9f)
                lineTo(21f, 17.5f)
                curveTo(21f, 18.3f, 20.3f, 19f, 19.5f, 19f)
                lineTo(4.5f, 19f)
                curveTo(3.6f, 19f, 3f, 18.3f, 3f, 17.5f)
                close()
                moveTo(12f, 10.5f); lineTo(12f, 15.5f)
                moveTo(9.5f, 13f); lineTo(14.5f, 13f)
            }
        }.build()
    }
    val Compose: ImageVector by lazy {
        ImageVector.Builder("Compose", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(3.5f, 20.5f)
                lineTo(4.2f, 16.6f)
                lineTo(16.2f, 4.6f)
                curveTo(16.9f, 3.9f, 18f, 3.9f, 18.7f, 4.6f)
                lineTo(19.4f, 5.3f)
                curveTo(20.1f, 6f, 20.1f, 7.1f, 19.4f, 7.8f)
                lineTo(7.4f, 19.8f)
                close()
                moveTo(3.5f, 20.5f); lineTo(7.4f, 19.8f)
            }
        }.build()
    }
    val More: ImageVector by lazy {
        ImageVector.Builder("More", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 10f); arcTo(2f, 2f, 0f, true, true, 5f, 14f); arcTo(2f, 2f, 0f, true, true, 5f, 10f); close()
                moveTo(12f, 10f); arcTo(2f, 2f, 0f, true, true, 12f, 14f); arcTo(2f, 2f, 0f, true, true, 12f, 10f); close()
                moveTo(19f, 10f); arcTo(2f, 2f, 0f, true, true, 19f, 14f); arcTo(2f, 2f, 0f, true, true, 19f, 10f); close()
            }
        }.build()
    }
    val Trash: ImageVector by lazy {
        ImageVector.Builder("Trash", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(4f, 6.5f); lineTo(20f, 6.5f)
                moveTo(9.5f, 6.5f); lineTo(9.5f, 4.2f)
                curveTo(9.5f, 3.9f, 9.7f, 3.7f, 10f, 3.7f)
                lineTo(14f, 3.7f)
                curveTo(14.3f, 3.7f, 14.5f, 3.9f, 14.5f, 4.2f)
                lineTo(14.5f, 6.5f)
                moveTo(6f, 6.5f); lineTo(7f, 20f)
                curveTo(7.05f, 20.6f, 7.5f, 21f, 8.1f, 21f)
                lineTo(15.9f, 21f)
                curveTo(16.5f, 21f, 16.95f, 20.6f, 17f, 20f)
                lineTo(18f, 6.5f)
            }
        }.build()
    }
    val Pin: ImageVector by lazy {
        ImageVector.Builder("Pin", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(14.2f, 2.6f)
                lineTo(21.4f, 9.8f)
                lineTo(19.6f, 11.6f)
                lineTo(18.6f, 11.1f)
                lineTo(15.1f, 14.6f)
                lineTo(14.6f, 18.6f)
                lineTo(13.2f, 20f)
                lineTo(9.4f, 16.2f)
                lineTo(4.4f, 21.2f)
                lineTo(3.1f, 19.9f)
                lineTo(8.1f, 14.9f)
                lineTo(4.3f, 11.1f)
                lineTo(5.7f, 9.7f)
                lineTo(9.7f, 9.2f)
                lineTo(13.2f, 5.7f)
                lineTo(12.7f, 4.7f)
                close()
            }
        }.build()
    }
    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f) {
                moveTo(12f, 8.2f); arcTo(3.8f, 3.8f, 0f, true, true, 12f, 15.8f); arcTo(3.8f, 3.8f, 0f, true, true, 12f, 8.2f); close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(12f, 2.5f); lineTo(13.4f, 4.6f); lineTo(15.9f, 4.2f); lineTo(16.6f, 6.6f); lineTo(18.9f, 7.6f)
                lineTo(18.3f, 10f); lineTo(19.8f, 12f); lineTo(18.3f, 14f); lineTo(18.9f, 16.4f); lineTo(16.6f, 17.4f)
                lineTo(15.9f, 19.8f); lineTo(13.4f, 19.4f); lineTo(12f, 21.5f); lineTo(10.6f, 19.4f); lineTo(8.1f, 19.8f)
                lineTo(7.4f, 17.4f); lineTo(5.1f, 16.4f); lineTo(5.7f, 14f); lineTo(4.2f, 12f); lineTo(5.7f, 10f)
                lineTo(5.1f, 7.6f); lineTo(7.4f, 6.6f); lineTo(8.1f, 4.2f); lineTo(10.6f, 4.6f); close()
            }
        }.build()
    }
    val Checklist: ImageVector by lazy {
        ImageVector.Builder("Checklist", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(3.5f, 6.5f); lineTo(5f, 8f); lineTo(7.5f, 5f)
                moveTo(3.5f, 15.5f); lineTo(5f, 17f); lineTo(7.5f, 14f)
                moveTo(10.5f, 6.5f); lineTo(20.5f, 6.5f)
                moveTo(10.5f, 15.5f); lineTo(20.5f, 15.5f)
            }
        }.build()
    }
    val Image: ImageVector by lazy {
        ImageVector.Builder("Image", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(3.5f, 5.5f); lineTo(20.5f, 5.5f); lineTo(20.5f, 18.5f); lineTo(3.5f, 18.5f); close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.5f, 9.5f); arcTo(1.6f, 1.6f, 0f, true, true, 8.5f, 12.7f); arcTo(1.6f, 1.6f, 0f, true, true, 8.5f, 9.5f); close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(3.8f, 16.5f); lineTo(9f, 11.5f); lineTo(13.5f, 16f); lineTo(16f, 13.5f); lineTo(20.2f, 17.5f)
            }
        }.build()
    }
    val Table: ImageVector by lazy {
        ImageVector.Builder("Table", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
                moveTo(3.5f, 5.5f); lineTo(20.5f, 5.5f); lineTo(20.5f, 18.5f); lineTo(3.5f, 18.5f); close()
                moveTo(3.5f, 10f); lineTo(20.5f, 10f)
                moveTo(3.5f, 14.2f); lineTo(20.5f, 14.2f)
                moveTo(10f, 5.5f); lineTo(10f, 18.5f)
            }
        }.build()
    }
    val TextFormat: ImageVector by lazy {
        ImageVector.Builder("TextFormat", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3.2f, 18f); lineTo(7.6f, 6f); lineTo(9.8f, 6f); lineTo(14.2f, 18f); lineTo(12.1f, 18f); lineTo(11f, 15f); lineTo(6.3f, 15f); lineTo(5.2f, 18f); close()
                moveTo(6.9f, 13.3f); lineTo(10.4f, 13.3f); lineTo(8.7f, 8.4f); close()
                moveTo(15.4f, 18f); lineTo(15.4f, 9.6f); lineTo(17.2f, 9.6f); lineTo(17.2f, 18f); close()
                moveTo(16.3f, 8.2f); curveTo(15.9f, 8.2f, 15.6f, 8f, 15.6f, 7.6f); curveTo(15.6f, 7.2f, 15.9f, 7f, 16.3f, 7f); curveTo(16.7f, 7f, 17f, 7.2f, 17f, 7.6f); curveTo(17f, 8f, 16.7f, 8.2f, 16.3f, 8.2f); close()
            }
        }.build()
    }

    val EllipsisCircle: ImageVector by lazy {
        ImageVector.Builder("EllipsisCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.3f) {
                moveTo(12f, 2.6f)
                arcTo(9.4f, 9.4f, 0f, true, true, 12f, 21.4f)
                arcTo(9.4f, 9.4f, 0f, true, true, 12f, 2.6f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.6f, 11f); arcTo(1f, 1f, 0f, true, true, 7.6f, 13f); arcTo(1f, 1f, 0f, true, true, 7.6f, 11f); close()
                moveTo(12f, 11f); arcTo(1f, 1f, 0f, true, true, 12f, 13f); arcTo(1f, 1f, 0f, true, true, 12f, 11f); close()
                moveTo(16.4f, 11f); arcTo(1f, 1f, 0f, true, true, 16.4f, 13f); arcTo(1f, 1f, 0f, true, true, 16.4f, 11f); close()
            }
        }.build()
    }
    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.4f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(4.5f, 12.5f); lineTo(9.5f, 17.5f); lineTo(19.5f, 6.5f)
            }
        }.build()
    }
    val Undo: ImageVector by lazy {
        ImageVector.Builder("Undo", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(9f, 6f); lineTo(4f, 11f); lineTo(9f, 16f)
                moveTo(4f, 11f); lineTo(14.5f, 11f)
                curveTo(17.5f, 11f, 20f, 13.5f, 20f, 16.5f)
                curveTo(20f, 18.4f, 19f, 20f, 17.5f, 21f)
            }
        }.build()
    }
    val Redo: ImageVector by lazy {
        ImageVector.Builder("Redo", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(15f, 6f); lineTo(20f, 11f); lineTo(15f, 16f)
                moveTo(20f, 11f); lineTo(9.5f, 11f)
                curveTo(6.5f, 11f, 4f, 13.5f, 4f, 16.5f)
                curveTo(4f, 18.4f, 5f, 20f, 6.5f, 21f)
            }
        }.build()
    }
    val CheckCircle: ImageVector by lazy {
        ImageVector.Builder("CheckCircle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2.8f); arcTo(9.2f, 9.2f, 0f, true, true, 12f, 21.2f); arcTo(9.2f, 9.2f, 0f, true, true, 12f, 2.8f); close()
            }
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round) {
                moveTo(7.8f, 12.3f); lineTo(10.7f, 15.2f); lineTo(16.3f, 9.2f)
            }
        }.build()
    }
    val Circle: ImageVector by lazy {
        ImageVector.Builder("Circle", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f) {
                moveTo(12f, 3f); arcTo(9f, 9f, 0f, true, true, 12f, 21f); arcTo(9f, 9f, 0f, true, true, 12f, 3f); close()
            }
        }.build()
    }
    val Share: ImageVector by lazy {
        ImageVector.Builder("share", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
                strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round,
            ) {
                moveTo(12f, 15.5f)
                lineTo(12f, 3.5f)
                moveTo(8f, 7.2f)
                lineTo(12f, 3.2f)
                lineTo(16f, 7.2f)
                moveTo(6.5f, 12.5f)
                lineTo(5f, 12.5f)
                lineTo(5f, 20.5f)
                lineTo(19f, 20.5f)
                lineTo(19f, 12.5f)
                lineTo(17.5f, 12.5f)
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("lock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
                strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round,
            ) {
                moveTo(6f, 10.5f)
                lineTo(18f, 10.5f)
                lineTo(18f, 20f)
                lineTo(6f, 20f)
                close()
                moveTo(8.5f, 10.5f)
                lineTo(8.5f, 7.5f)
                curveTo(8.5f, 5.6f, 10.1f, 4f, 12f, 4f)
                curveTo(13.9f, 4f, 15.5f, 5.6f, 15.5f, 7.5f)
                lineTo(15.5f, 10.5f)
            }
        }.build()
    }

    val Paperclip: ImageVector by lazy {
        ImageVector.Builder("paperclip", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round,
                strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round,
            ) {
                moveTo(17.5f, 8.5f)
                lineTo(9.2f, 16.8f)
                curveTo(7.7f, 18.3f, 5.3f, 18.3f, 3.9f, 16.8f)
                curveTo(2.4f, 15.3f, 2.4f, 13f, 3.9f, 11.5f)
                lineTo(12.6f, 2.9f)
                curveTo(13.6f, 1.9f, 15.3f, 1.9f, 16.3f, 2.9f)
                curveTo(17.3f, 3.9f, 17.3f, 5.5f, 16.3f, 6.5f)
                lineTo(7.7f, 15.2f)
                curveTo(7.2f, 15.7f, 6.4f, 15.7f, 5.9f, 15.2f)
                curveTo(5.4f, 14.7f, 5.4f, 13.9f, 5.9f, 13.4f)
                lineTo(13.7f, 5.6f)
            }
        }.build()
    }

    val Tag: ImageVector by lazy {
        ImageVector.Builder("tag", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(11.6f, 2.6f)
                lineTo(21.0f, 12.0f)
                lineTo(12.0f, 21.0f)
                lineTo(2.6f, 11.6f)
                lineTo(2.6f, 2.6f)
                close()
                moveTo(7.0f, 7.0f)
                curveTo(7.55f, 7f, 8.0f, 7.45f, 8.0f, 8f)
                curveTo(8.0f, 8.55f, 7.55f, 9f, 7.0f, 9f)
                curveTo(6.45f, 9f, 6.0f, 8.55f, 6.0f, 8f)
                curveTo(6.0f, 7.45f, 6.45f, 7f, 7.0f, 7f)
                close()
            }
        }.build()
    }

    val Note: ImageVector by lazy {
        ImageVector.Builder("Note", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 3f); lineTo(19f, 3f); lineTo(19f, 21f); lineTo(5f, 21f); close()
                moveTo(7.5f, 7f); lineTo(16.5f, 7f); lineTo(16.5f, 8.2f); lineTo(7.5f, 8.2f); close()
                moveTo(7.5f, 10.5f); lineTo(16.5f, 10.5f); lineTo(16.5f, 11.7f); lineTo(7.5f, 11.7f); close()
                moveTo(7.5f, 14f); lineTo(13f, 14f); lineTo(13f, 15.2f); lineTo(7.5f, 15.2f); close()
            }
        }.build()
    }
}
