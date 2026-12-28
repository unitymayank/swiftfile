package com.swiftfile.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight, SF-Symbols-inspired vector icon set.
 * Zero dependency bloat compared to material-icons-extended (~15 MB saved).
 */
object SwiftIcons {

    private fun stroked(
        name: String,
        strokeWidth: Float = 1.9f,
        builder: androidx.compose.ui.graphics.vector.ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(builder).build()

    private fun androidx.compose.ui.graphics.vector.ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.9f,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    private fun androidx.compose.ui.graphics.vector.ImageVector.Builder.fillPath(
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = SolidColor(Color.Black),
            pathBuilder = block
        )
    }

    val FolderFilled: ImageVector by lazy {
        stroked("FolderFilled") {
            fillPath {
                moveTo(3f, 6.5f)
                curveTo(3f, 5.12f, 4.12f, 4f, 5.5f, 4f)
                horizontalLineTo(9.1f)
                curveTo(9.7f, 4f, 10.28f, 4.27f, 10.66f, 4.74f)
                lineTo(11.9f, 6.26f)
                curveTo(12.28f, 6.73f, 12.86f, 7f, 13.46f, 7f)
                horizontalLineTo(18.5f)
                curveTo(19.88f, 7f, 21f, 8.12f, 21f, 9.5f)
                verticalLineTo(17.5f)
                curveTo(21f, 18.88f, 19.88f, 20f, 18.5f, 20f)
                horizontalLineTo(5.5f)
                curveTo(4.12f, 20f, 3f, 18.88f, 3f, 17.5f)
                close()
            }
        }
    }

    val FolderOutline: ImageVector by lazy {
        stroked("FolderOutline") {
            strokePath {
                moveTo(3f, 7.5f)
                curveTo(3f, 6.12f, 4.12f, 5f, 5.5f, 5f)
                horizontalLineTo(9.1f)
                curveTo(9.7f, 5f, 10.25f, 5.26f, 10.63f, 5.72f)
                lineTo(11.87f, 7.2f)
                horizontalLineTo(18.5f)
                curveTo(19.88f, 7.2f, 21f, 8.32f, 21f, 9.7f)
                verticalLineTo(17f)
                curveTo(21f, 18.38f, 19.88f, 19.5f, 18.5f, 19.5f)
                horizontalLineTo(5.5f)
                curveTo(4.12f, 19.5f, 3f, 18.38f, 3f, 17f)
                close()
            }
        }
    }

    val Clock: ImageVector by lazy {
        stroked("Clock") {
            strokePath {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 0.01f, 0f)
                close()
                moveTo(12f, 7.2f)
                verticalLineTo(12f)
                lineTo(15.2f, 14f)
            }
        }
    }

    val Storage: ImageVector by lazy {
        stroked("Storage") {
            strokePath {
                moveTo(4f, 6.5f)
                curveTo(4f, 5.12f, 5.12f, 4f, 6.5f, 4f)
                horizontalLineTo(17.5f)
                curveTo(18.88f, 4f, 20f, 5.12f, 20f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(20f, 18.88f, 18.88f, 20f, 17.5f, 20f)
                horizontalLineTo(6.5f)
                curveTo(5.12f, 20f, 4f, 18.88f, 4f, 17.5f)
                close()
                moveTo(4f, 13.5f)
                horizontalLineTo(20f)
                moveTo(7.5f, 16.8f)
                horizontalLineTo(8.5f)
            }
        }
    }

    val Search: ImageVector by lazy {
        stroked("Search") {
            strokePath {
                moveTo(11f, 4f)
                arcToRelative(7f, 7f, 0f, true, false, 0.01f, 0f)
                close()
                moveTo(16.2f, 16.2f)
                lineTo(20.5f, 20.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        stroked("Close") {
            strokePath {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        stroked("ChevronRight") {
            strokePath(2.0f) {
                moveTo(9.5f, 6f)
                lineTo(15.5f, 12f)
                lineTo(9.5f, 18f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        stroked("ChevronLeft") {
            strokePath(2.1f) {
                moveTo(14.5f, 6f)
                lineTo(8.5f, 12f)
                lineTo(14.5f, 18f)
            }
        }
    }

    val PlusFolder: ImageVector by lazy {
        stroked("PlusFolder") {
            strokePath {
                moveTo(3f, 7.5f)
                curveTo(3f, 6.12f, 4.12f, 5f, 5.5f, 5f)
                horizontalLineTo(9.1f)
                lineTo(11.3f, 7.2f)
                horizontalLineTo(18.5f)
                curveTo(19.88f, 7.2f, 21f, 8.32f, 21f, 9.7f)
                verticalLineTo(17f)
                curveTo(21f, 18.38f, 19.88f, 19.5f, 18.5f, 19.5f)
                horizontalLineTo(5.5f)
                curveTo(4.12f, 19.5f, 3f, 18.38f, 3f, 17f)
                close()
                moveTo(12f, 10.6f)
                verticalLineTo(16f)
                moveTo(9.3f, 13.3f)
                horizontalLineTo(14.7f)
            }
        }
    }

    val GridView: ImageVector by lazy {
        stroked("GridView") {
            strokePath {
                moveTo(4f, 4f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(4f); close()
                moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(14f); close()
                moveTo(4f, 14f); horizontalLineTo(10f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(14f, 14f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(14f); close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        stroked("ListView") {
            strokePath {
                moveTo(8f, 6.5f); horizontalLineTo(20f)
                moveTo(8f, 12f); horizontalLineTo(20f)
                moveTo(8f, 17.5f); horizontalLineTo(20f)
                moveTo(4f, 6.5f); horizontalLineTo(4.5f)
                moveTo(4f, 12f); horizontalLineTo(4.5f)
                moveTo(4f, 17.5f); horizontalLineTo(4.5f)
            }
        }
    }

    val MoreHoriz: ImageVector by lazy {
        stroked("MoreHoriz") {
            fillPath {
                moveTo(5.5f, 12f); arcToRelative(1.6f, 1.6f, 0f, true, false, 0.01f, 0f); close()
                moveTo(12f, 12f); arcToRelative(1.6f, 1.6f, 0f, true, false, 0.01f, 0f); close()
                moveTo(18.5f, 12f); arcToRelative(1.6f, 1.6f, 0f, true, false, 0.01f, 0f); close()
            }
        }
    }

    val Sort: ImageVector by lazy {
        stroked("Sort") {
            strokePath {
                moveTo(7.5f, 5f); verticalLineTo(19f)
                moveTo(4f, 8.5f); lineTo(7.5f, 5f); lineTo(11f, 8.5f)
                moveTo(16.5f, 19f); verticalLineTo(5f)
                moveTo(13f, 15.5f); lineTo(16.5f, 19f); lineTo(20f, 15.5f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        stroked("Copy") {
            strokePath {
                moveTo(9f, 9f); horizontalLineTo(19f); verticalLineTo(20f); horizontalLineTo(9f); close()
                moveTo(5f, 15f); verticalLineTo(5f); horizontalLineTo(15f)
            }
        }
    }

    val Move: ImageVector by lazy {
        stroked("Move") {
            strokePath {
                moveTo(3f, 7.5f); horizontalLineTo(9.5f); lineTo(11.5f, 9.5f); horizontalLineTo(21f)
                verticalLineTo(18.5f); horizontalLineTo(3f); close()
                moveTo(9f, 14f); horizontalLineTo(15f)
                moveTo(12.5f, 11.5f); lineTo(15f, 14f); lineTo(12.5f, 16.5f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        stroked("Trash") {
            strokePath {
                moveTo(4f, 7f); horizontalLineTo(20f)
                moveTo(9f, 7f); verticalLineTo(4.5f); horizontalLineTo(15f); verticalLineTo(7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 19.5f); horizontalLineTo(16.5f); lineTo(17.5f, 7f)
                moveTo(10f, 11f); verticalLineTo(16f)
                moveTo(14f, 11f); verticalLineTo(16f)
            }
        }
    }

    val Share: ImageVector by lazy {
        stroked("Share") {
            strokePath {
                moveTo(12f, 3.5f); verticalLineTo(14.5f)
                moveTo(8f, 7.5f); lineTo(12f, 3.5f); lineTo(16f, 7.5f)
                moveTo(5f, 12.5f); verticalLineTo(19f); horizontalLineTo(19f); verticalLineTo(12.5f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        stroked("Edit") {
            strokePath {
                moveTo(4f, 20f); lineTo(8.5f, 19f); lineTo(18.5f, 9f); lineTo(15f, 5.5f); lineTo(5f, 15.5f); close()
                moveTo(13.2f, 7.3f); lineTo(16.7f, 10.8f)
            }
        }
    }

    val Info: ImageVector by lazy {
        stroked("Info") {
            strokePath {
                moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, true, false, 0.01f, 0f); close()
                moveTo(12f, 11f); verticalLineTo(16f)
                moveTo(12f, 7.7f); horizontalLineTo(12.01f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        stroked("CheckCircle") {
            fillPath {
                moveTo(12f, 2.5f)
                arcToRelative(9.5f, 9.5f, 0f, true, false, 0.01f, 0f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 12.2f)
                lineTo(10.8f, 15f)
                lineTo(16.2f, 9.2f)
            }
        }
    }

    val CircleOutline: ImageVector by lazy {
        stroked("CircleOutline") {
            strokePath(1.6f) {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 0.01f, 0f)
                close()
            }
        }
    }

    val Image: ImageVector by lazy {
        stroked("Image") {
            strokePath {
                moveTo(4f, 5f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(4f); close()
                moveTo(4f, 16f); lineTo(9f, 11f); lineTo(13f, 15f); lineTo(16f, 12f); lineTo(20f, 16f)
                moveTo(8.5f, 9f); arcToRelative(1.2f, 1.2f, 0f, true, false, 0.01f, 0f); close()
            }
        }
    }

    val Video: ImageVector by lazy {
        stroked("Video") {
            strokePath {
                moveTo(3.5f, 6.5f); horizontalLineTo(16f); verticalLineTo(17.5f); horizontalLineTo(3.5f); close()
                moveTo(16f, 10f); lineTo(20.5f, 7.5f); verticalLineTo(16.5f); lineTo(16f, 14f)
            }
        }
    }

    val Audio: ImageVector by lazy {
        stroked("Audio") {
            strokePath {
                moveTo(9f, 18f); arcToRelative(2.2f, 2.2f, 0f, true, false, 0.01f, 0f); close()
                moveTo(17f, 16.5f); arcToRelative(2.2f, 2.2f, 0f, true, false, 0.01f, 0f); close()
                moveTo(11.2f, 18f); verticalLineTo(6.5f); lineTo(19.2f, 5f); verticalLineTo(16.5f)
            }
        }
    }

    val Document: ImageVector by lazy {
        stroked("Document") {
            strokePath {
                moveTo(6f, 3.5f); horizontalLineTo(14f); lineTo(18.5f, 8f); verticalLineTo(20.5f); horizontalLineTo(6f); close()
                moveTo(13.5f, 3.5f); verticalLineTo(8.5f); horizontalLineTo(18.5f)
                moveTo(9f, 12.5f); horizontalLineTo(15.5f)
                moveTo(9f, 16f); horizontalLineTo(13.5f)
            }
        }
    }

    val Archive: ImageVector by lazy {
        stroked("Archive") {
            strokePath {
                moveTo(4f, 5f); horizontalLineTo(20f); verticalLineTo(9f); horizontalLineTo(4f); close()
                moveTo(5.5f, 9f); verticalLineTo(19.5f); horizontalLineTo(18.5f); verticalLineTo(9f)
                moveTo(9.5f, 13f); horizontalLineTo(14.5f)
            }
        }
    }

    val PackageApk: ImageVector by lazy {
        stroked("PackageApk") {
            strokePath {
                moveTo(12f, 3.5f); lineTo(20f, 8f); verticalLineTo(16f); lineTo(12f, 20.5f); lineTo(4f, 16f); verticalLineTo(8f); close()
                moveTo(4f, 8f); lineTo(12f, 12.5f); lineTo(20f, 8f)
                moveTo(12f, 12.5f); verticalLineTo(20.5f)
            }
        }
    }

    val Download: ImageVector by lazy {
        stroked("Download") {
            strokePath {
                moveTo(12f, 4f); verticalLineTo(15f)
                moveTo(7.5f, 10.5f); lineTo(12f, 15f); lineTo(16.5f, 10.5f)
                moveTo(5f, 19.5f); horizontalLineTo(19f)
            }
        }
    }

    val Paste: ImageVector by lazy {
        stroked("Paste") {
            strokePath {
                moveTo(8f, 5f); horizontalLineTo(6f); verticalLineTo(20f); horizontalLineTo(18f); verticalLineTo(5f); horizontalLineTo(16f)
                moveTo(9f, 3.5f); horizontalLineTo(15f); verticalLineTo(6.5f); horizontalLineTo(9f); close()
                moveTo(9f, 11.5f); horizontalLineTo(15f)
                moveTo(9f, 15f); horizontalLineTo(13.5f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        stroked("Refresh") {
            strokePath {
                moveTo(19.5f, 12f)
                arcToRelative(7.5f, 7.5f, 0f, true, true, -2.2f, -5.3f)
                moveTo(19.5f, 4.5f)
                verticalLineTo(9f)
                horizontalLineTo(15f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        stroked("Settings") {
            strokePath {
                moveTo(12f, 8.8f); arcToRelative(3.2f, 3.2f, 0f, true, false, 0.01f, 0f); close()
                moveTo(12f, 3.2f); verticalLineTo(5.6f)
                moveTo(12f, 18.4f); verticalLineTo(20.8f)
                moveTo(3.2f, 12f); horizontalLineTo(5.6f)
                moveTo(18.4f, 12f); horizontalLineTo(20.8f)
                moveTo(5.8f, 5.8f); lineTo(7.5f, 7.5f)
                moveTo(16.5f, 16.5f); lineTo(18.2f, 18.2f)
                moveTo(18.2f, 5.8f); lineTo(16.5f, 7.5f)
                moveTo(7.5f, 16.5f); lineTo(5.8f, 18.2f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        stroked("Palette") {
            strokePath {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 9f, 9f)
                curveTo(21f, 10f, 19.2f, 9f, 17.5f, 9f)
                horizontalLineTo(16f)
                curveTo(14.5f, 9f, 13.5f, 8f, 13.5f, 6.5f)
                curveTo(13.5f, 4.5f, 12.8f, 3f, 12f, 3f)
                close()
                moveTo(8f, 10f); horizontalLineTo(8.05f)
                moveTo(7.5f, 14f); horizontalLineTo(7.55f)
                moveTo(11f, 17f); horizontalLineTo(11.05f)
            }
        }
    }

    val StarOutline: ImageVector by lazy {
        stroked("StarOutline") {
            strokePath {
                moveTo(12f, 3.5f); lineTo(14.6f, 8.8f); lineTo(20.5f, 9.6f); lineTo(16.2f, 13.7f)
                lineTo(17.2f, 19.5f); lineTo(12f, 16.8f); lineTo(6.8f, 19.5f); lineTo(7.8f, 13.7f)
                lineTo(3.5f, 9.6f); lineTo(9.4f, 8.8f); close()
            }
        }
    }

    val StarFilled: ImageVector by lazy {
        stroked("StarFilled") {
            fillPath {
                moveTo(12f, 3.5f); lineTo(14.6f, 8.8f); lineTo(20.5f, 9.6f); lineTo(16.2f, 13.7f)
                lineTo(17.2f, 19.5f); lineTo(12f, 16.8f); lineTo(6.8f, 19.5f); lineTo(7.8f, 13.7f)
                lineTo(3.5f, 9.6f); lineTo(9.4f, 8.8f); close()
            }
        }
    }

    val Shield: ImageVector by lazy {
        stroked("Shield") {
            strokePath {
                moveTo(12f, 3f); lineTo(19f, 6f); verticalLineTo(11.5f)
                curveTo(19f, 16f, 16f, 19.2f, 12f, 21f)
                curveTo(8f, 19.2f, 5f, 16f, 5f, 11.5f)
                verticalLineTo(6f); close()
                moveTo(9.2f, 12.2f); lineTo(11.2f, 14.2f); lineTo(15f, 10f)
            }
        }
    }

    val Bolt: ImageVector by lazy {
        stroked("Bolt") {
            strokePath {
                moveTo(13.2f, 3f); lineTo(5.5f, 13.5f); horizontalLineTo(11.5f)
                lineTo(10.8f, 21f); lineTo(18.5f, 10.5f); horizontalLineTo(12.5f); close()
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        stroked("Sparkles") {
            strokePath {
                moveTo(12f, 3.5f); lineTo(13.8f, 9.2f); lineTo(19.5f, 11f); lineTo(13.8f, 12.8f)
                lineTo(12f, 18.5f); lineTo(10.2f, 12.8f); lineTo(4.5f, 11f); lineTo(10.2f, 9.2f); close()
                moveTo(18.5f, 4f); verticalLineTo(6.8f)
                moveTo(17.1f, 5.4f); horizontalLineTo(19.9f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        stroked("Layers") {
            strokePath {
                moveTo(12f, 4f); lineTo(20f, 8.5f); lineTo(12f, 13f); lineTo(4f, 8.5f); close()
                moveTo(4f, 12.5f); lineTo(12f, 17f); lineTo(20f, 12.5f)
                moveTo(4f, 16f); lineTo(12f, 20.5f); lineTo(20f, 16f)
            }
        }
    }

    val Check: ImageVector by lazy {
        stroked("Check") {
            strokePath(2.3f) {
                moveTo(5.5f, 12.5f)
                lineTo(10f, 17f)
                lineTo(18.5f, 7.5f)
            }
        }
    }

    val Play: ImageVector by lazy {
        stroked("Play") {
            fillPath {
                moveTo(7f, 4.8f)
                lineTo(19f, 12f)
                lineTo(7f, 19.2f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        stroked("Pause") {
            fillPath {
                moveTo(6.5f, 5f); horizontalLineTo(10.2f); verticalLineTo(19f); horizontalLineTo(6.5f); close()
                moveTo(13.8f, 5f); horizontalLineTo(17.5f); verticalLineTo(19f); horizontalLineTo(13.8f); close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        stroked("SkipNext") {
            fillPath {
                moveTo(5f, 6f); lineTo(14.5f, 12f); lineTo(5f, 18f); close()
                moveTo(16f, 6f); horizontalLineTo(18.8f); verticalLineTo(18f); horizontalLineTo(16f); close()
            }
        }
    }

    val SkipPrev: ImageVector by lazy {
        stroked("SkipPrev") {
            fillPath {
                moveTo(19f, 6f); lineTo(9.5f, 12f); lineTo(19f, 18f); close()
                moveTo(5.2f, 6f); horizontalLineTo(8f); verticalLineTo(18f); horizontalLineTo(5.2f); close()
            }
        }
    }

    val Lock: ImageVector by lazy {
        stroked("Lock") {
            strokePath {
                moveTo(5.5f, 11f); horizontalLineTo(18.5f); verticalLineTo(20f); horizontalLineTo(5.5f); close()
                moveTo(8f, 11f); verticalLineTo(8f)
                curveTo(8f, 5.8f, 9.8f, 4f, 12f, 4f)
                curveTo(14.2f, 4f, 16f, 5.8f, 16f, 8f)
                verticalLineTo(11f)
            }
        }
    }

    val Restore: ImageVector by lazy {
        stroked("Restore") {
            strokePath {
                moveTo(4.5f, 12f)
                arcToRelative(7.5f, 7.5f, 0f, true, true, 2.2f, 5.3f)
                moveTo(4.5f, 16.5f); verticalLineTo(12f); horizontalLineTo(9f)
                moveTo(12f, 8.5f); verticalLineTo(12.2f); lineTo(14.6f, 13.8f)
            }
        }
    }

    val PlusFile: ImageVector by lazy {
        stroked("PlusFile") {
            strokePath {
                moveTo(6f, 3.5f); horizontalLineTo(14f); lineTo(18.5f, 8f); verticalLineTo(20.5f); horizontalLineTo(6f); close()
                moveTo(13.5f, 3.5f); verticalLineTo(8.5f); horizontalLineTo(18.5f)
                moveTo(12f, 11.2f); verticalLineTo(16.8f)
                moveTo(9.2f, 14f); horizontalLineTo(14.8f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        stroked("ChevronDown") {
            strokePath(2.2f) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        stroked("Shuffle") {
            strokePath {
                moveTo(3.5f, 7f); horizontalLineTo(7.5f); lineTo(16.5f, 17f); horizontalLineTo(20.5f)
                moveTo(18f, 14.5f); lineTo(20.5f, 17f); lineTo(18f, 19.5f)
                moveTo(3.5f, 17f); horizontalLineTo(7.5f); lineTo(10.2f, 14f)
                moveTo(13.8f, 10f); lineTo(16.5f, 7f); horizontalLineTo(20.5f)
                moveTo(18f, 4.5f); lineTo(20.5f, 7f); lineTo(18f, 9.5f)
            }
        }
    }

    val Repeat: ImageVector by lazy {
        stroked("Repeat") {
            strokePath {
                moveTo(17f, 4f); lineTo(20f, 7f); lineTo(17f, 10f)
                moveTo(4f, 12f); verticalLineTo(9f); curveTo(4f, 7.9f, 4.9f, 7f, 6f, 7f); horizontalLineTo(20f)
                moveTo(7f, 20f); lineTo(4f, 17f); lineTo(7f, 14f)
                moveTo(20f, 12f); verticalLineTo(15f); curveTo(20f, 16.1f, 19.1f, 17f, 18f, 17f); horizontalLineTo(4f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        stroked("Heart") {
            strokePath(1.9f) {
                moveTo(12f, 20f)
                curveTo(12f, 20f, 4f, 14.8f, 4f, 9.2f)
                curveTo(4f, 6.4f, 6.2f, 4.3f, 8.7f, 4.3f)
                curveTo(10.3f, 4.3f, 11.4f, 5.1f, 12f, 6.2f)
                curveTo(12.6f, 5.1f, 13.7f, 4.3f, 15.3f, 4.3f)
                curveTo(17.8f, 4.3f, 20f, 6.4f, 20f, 9.2f)
                curveTo(20f, 14.8f, 12f, 20f, 12f, 20f)
                close()
            }
        }
    }

    val HeartFilled: ImageVector by lazy {
        stroked("HeartFilled") {
            path(fill = SolidColor(Color.Black), stroke = null) {
                moveTo(12f, 20.2f)
                curveTo(12f, 20.2f, 3.8f, 14.9f, 3.8f, 9.2f)
                curveTo(3.8f, 6.3f, 6.1f, 4.1f, 8.7f, 4.1f)
                curveTo(10.3f, 4.1f, 11.4f, 4.9f, 12f, 6f)
                curveTo(12.6f, 4.9f, 13.7f, 4.1f, 15.3f, 4.1f)
                curveTo(17.9f, 4.1f, 20.2f, 6.3f, 20.2f, 9.2f)
                curveTo(20.2f, 14.9f, 12f, 20.2f, 12f, 20.2f)
                close()
            }
        }
    }

    val Expand: ImageVector by lazy {
        stroked("Expand") {
            strokePath(1.9f) {
                moveTo(14.5f, 4.5f); horizontalLineTo(19.5f); verticalLineTo(9.5f)
                moveTo(19.5f, 4.5f); lineTo(13.5f, 10.5f)
                moveTo(9.5f, 19.5f); horizontalLineTo(4.5f); verticalLineTo(14.5f)
                moveTo(4.5f, 19.5f); lineTo(10.5f, 13.5f)
            }
        }
    }
}

