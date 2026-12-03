package co.edu.iub.gallery.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Clean, lightweight vector icons tailored to the Revela photo gallery UI.
 * Self-contained so previews and offline builds render crisply without extra icon packs.
 */
object RevelaIcons {

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }

    val InfoOutlined: ImageVector by lazy {
        strokeIcon("InfoOutlined") {
            // Outer circle
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, -18f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, 18f)
                close()
            }
            // Stem of 'i'
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 11f)
                verticalLineTo(16f)
            }
            // Dot of 'i'
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 8.2f)
                arcToRelative(1f, 1f, 0f, true, false, 0f, -2f)
                arcToRelative(1f, 1f, 0f, true, false, 0f, 2f)
                close()
            }
        }
    }

    val ShareOutlined: ImageVector by lazy {
        strokeIcon("ShareOutlined") {
            // Connecting edges
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.6f, 10.7f)
                lineTo(15.4f, 6.8f)
                moveTo(8.6f, 13.3f)
                lineTo(15.4f, 17.2f)
            }
            // Three hollow circles
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f
            ) {
                // Left node
                moveTo(6f, 14.5f)
                arcToRelative(2.5f, 2.5f, 0f, true, false, 0f, -5f)
                arcToRelative(2.5f, 2.5f, 0f, true, false, 0f, 5f)
                close()
                // Top-right node
                moveTo(17.8f, 8f)
                arcToRelative(2.5f, 2.5f, 0f, true, false, 0f, -5f)
                arcToRelative(2.5f, 2.5f, 0f, true, false, 0f, 5f)
                close()
                // Bottom-right node
                moveTo(17.8f, 21f)
                arcToRelative(2.5f, 2.5f, 0f, true, false, 0f, -5f)
                arcToRelative(2.5f, 2.5f, 0f, true, false, 0f, 5f)
                close()
            }
        }
    }

    val DeleteOutlined: ImageVector by lazy {
        strokeIcon("DeleteOutlined") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Lid top bar
                moveTo(4.5f, 6.5f)
                horizontalLineTo(19.5f)
                // Handle
                moveTo(9.5f, 6.5f)
                verticalLineTo(4.8f)
                curveTo(9.5f, 4.1f, 10.1f, 3.5f, 10.8f, 3.5f)
                horizontalLineTo(13.2f)
                curveTo(13.9f, 3.5f, 14.5f, 4.1f, 14.5f, 4.8f)
                verticalLineTo(6.5f)
                // Can body
                moveTo(6.5f, 6.5f)
                lineTo(7.4f, 18.8f)
                curveTo(7.5f, 19.7f, 8.2f, 20.5f, 9.2f, 20.5f)
                horizontalLineTo(14.8f)
                curveTo(15.8f, 20.5f, 16.5f, 19.7f, 16.6f, 18.8f)
                lineTo(17.5f, 6.5f)
                // Inner ribs
                moveTo(10.2f, 10.5f)
                verticalLineTo(16.5f)
                moveTo(13.8f, 10.5f)
                verticalLineTo(16.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        strokeIcon("Calendar") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 5.5f)
                horizontalLineTo(19f)
                curveTo(19.8f, 5.5f, 20.5f, 6.2f, 20.5f, 7f)
                verticalLineTo(18.5f)
                curveTo(20.5f, 19.3f, 19.8f, 20f, 19f, 20f)
                horizontalLineTo(5f)
                curveTo(4.2f, 20f, 3.5f, 19.3f, 3.5f, 18.5f)
                verticalLineTo(7f)
                curveTo(3.5f, 6.2f, 4.2f, 5.5f, 5f, 5.5f)
                close()
                moveTo(3.5f, 10f)
                horizontalLineTo(20.5f)
                moveTo(8f, 3.5f)
                verticalLineTo(6.5f)
                moveTo(16f, 3.5f)
                verticalLineTo(6.5f)
            }
        }
    }

    val LocationPin: ImageVector by lazy {
        strokeIcon("LocationPin") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 18.5f, 15.2f, 18.5f, 10f)
                arcToRelative(6.5f, 6.5f, 0f, true, false, -13f, 0f)
                curveTo(5.5f, 15.2f, 12f, 21f, 12f, 21f)
                close()
                moveTo(12f, 12.2f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, -4.4f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, 4.4f)
                close()
            }
        }
    }

    val Camera: ImageVector by lazy {
        strokeIcon("Camera") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 7.5f)
                horizontalLineTo(7.5f)
                lineTo(9f, 5f)
                horizontalLineTo(15f)
                lineTo(16.5f, 7.5f)
                horizontalLineTo(20f)
                curveTo(20.8f, 7.5f, 21.5f, 8.2f, 21.5f, 9f)
                verticalLineTo(18f)
                curveTo(21.5f, 18.8f, 20.8f, 19.5f, 20f, 19.5f)
                horizontalLineTo(4f)
                curveTo(3.2f, 19.5f, 2.5f, 18.8f, 2.5f, 18f)
                verticalLineTo(9f)
                curveTo(2.5f, 8.2f, 3.2f, 7.5f, 4f, 7.5f)
                close()
                moveTo(12f, 16.5f)
                arcToRelative(3.2f, 3.2f, 0f, true, false, 0f, -6.4f)
                arcToRelative(3.2f, 3.2f, 0f, true, false, 0f, 6.4f)
                close()
            }
        }
    }

    val PhotoFile: ImageVector by lazy {
        strokeIcon("PhotoFile") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 4f)
                horizontalLineTo(19f)
                curveTo(19.8f, 4f, 20.5f, 4.7f, 20.5f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(20.5f, 19.3f, 19.8f, 20f, 19f, 20f)
                horizontalLineTo(5f)
                curveTo(4.2f, 20f, 3.5f, 19.3f, 3.5f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(3.5f, 4.7f, 4.2f, 4f, 5f, 4f)
                close()
                moveTo(4f, 16.5f)
                lineTo(8.8f, 11.7f)
                lineTo(13f, 15.8f)
                lineTo(15.8f, 13f)
                lineTo(20f, 17f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.2f, 9.8f)
                arcToRelative(1.3f, 1.3f, 0f, true, false, 0f, -2.6f)
                arcToRelative(1.3f, 1.3f, 0f, true, false, 0f, 2.6f)
                close()
            }
        }
    }

    val Message: ImageVector by lazy {
        strokeIcon("Message") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 5f)
                horizontalLineTo(19f)
                curveTo(19.8f, 5f, 20.5f, 5.7f, 20.5f, 6.5f)
                verticalLineTo(15.5f)
                curveTo(20.5f, 16.3f, 19.8f, 17f, 19f, 17f)
                horizontalLineTo(9f)
                lineTo(4.5f, 20f)
                verticalLineTo(6.5f)
                curveTo(4.5f, 5.7f, 5f, 5f, 5f, 5f)
                close()
            }
        }
    }

    val Mail: ImageVector by lazy {
        strokeIcon("Mail") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 6f)
                horizontalLineTo(19.5f)
                curveTo(20.3f, 6f, 21f, 6.7f, 21f, 7.5f)
                verticalLineTo(16.5f)
                curveTo(21f, 17.3f, 20.3f, 18f, 19.5f, 18f)
                horizontalLineTo(4.5f)
                curveTo(3.7f, 18f, 3f, 17.3f, 3f, 16.5f)
                verticalLineTo(7.5f)
                curveTo(3f, 6.7f, 3.7f, 6f, 4.5f, 6f)
                close()
                moveTo(3.8f, 7.2f)
                lineTo(12f, 13f)
                lineTo(20.2f, 7.2f)
            }
        }
    }

    val Link: ImageVector by lazy {
        strokeIcon("Link") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10f, 14f)
                lineTo(14f, 10f)
                moveTo(7.5f, 11.5f)
                lineTo(5.8f, 13.2f)
                curveTo(4.2f, 14.8f, 4.2f, 17.2f, 5.8f, 18.8f)
                curveTo(7.4f, 20.4f, 9.8f, 20.4f, 11.4f, 18.8f)
                lineTo(13.1f, 17.1f)
                moveTo(16.5f, 12.5f)
                lineTo(18.2f, 10.8f)
                curveTo(19.8f, 9.2f, 19.8f, 6.8f, 18.2f, 5.2f)
                curveTo(16.6f, 3.6f, 14.2f, 3.6f, 12.6f, 5.2f)
                lineTo(10.9f, 6.9f)
            }
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4.5f)
                verticalLineTo(15f)
                moveTo(7.5f, 11f)
                lineTo(12f, 15.5f)
                lineTo(16.5f, 11f)
                moveTo(5f, 19.5f)
                horizontalLineTo(19f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                arcToRelative(7f, 7f, 0f, true, true, -2.1f, -5f)
                moveTo(19f, 4.5f)
                verticalLineTo(8.5f)
                horizontalLineTo(15f)
            }
        }
    }

    val Play: ImageVector by lazy {
        strokeIcon("Play") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5.5f)
                lineTo(19f, 12f)
                lineTo(8f, 18.5f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        strokeIcon("Pause") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 5.5f)
                horizontalLineTo(10.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(7f)
                close()
                moveTo(13.5f, 5.5f)
                horizontalLineTo(17f)
                verticalLineTo(18.5f)
                horizontalLineTo(13.5f)
                close()
            }
        }
    }

    private inline fun strokeIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()
}
