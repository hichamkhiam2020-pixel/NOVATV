package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight vector icons so HI TV avoids bundling the heavy material-icons-extended artifact.
 */
object HiTvIcons {
    val Tv: ImageVector by lazy {
        simpleIcon("HiTv") {
            path(fill = SolidColor(Color.White)) {
                moveTo(21f, 3f); lineTo(3f, 3f)
                curveTo(1.9f, 3f, 1f, 3.9f, 1f, 5f); verticalLineTo(17f)
                curveTo(1f, 18.1f, 1.9f, 19f, 3f, 19f); horizontalLineTo(8f)
                verticalLineTo(21f); horizontalLineTo(16f); verticalLineTo(19f)
                horizontalLineTo(21f); curveTo(22.1f, 19f, 23f, 18.1f, 23f, 17f)
                verticalLineTo(5f); curveTo(23f, 3.9f, 22.1f, 3f, 21f, 3f); close()
                moveTo(21f, 17f); lineTo(3f, 17f); lineTo(3f, 5f)
                horizontalLineTo(21f); verticalLineTo(17f); close()
            }
        }
    }

    val Globe: ImageVector by lazy {
        simpleIcon("HiGlobe") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
                reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f); close()
                moveTo(4f, 12f); curveToRelative(0f, -0.6f, 0.08f, -1.18f, 0.21f, -1.74f)
                lineTo(8.5f, 14.5f); verticalLineTo(15.5f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                verticalLineToRelative(2.38f); curveTo(6.8f, 19.16f, 4f, 15.9f, 4f, 12f); close()
                moveTo(17.9f, 17.39f); curveToRelative(-0.26f, -0.81f, -1f, -1.39f, -1.9f, -1.39f)
                horizontalLineToRelative(-1f); verticalLineToRelative(-3f)
                curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f); horizontalLineTo(8f)
                verticalLineToRelative(-2f); horizontalLineToRelative(2f)
                curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f); verticalLineTo(7f)
                horizontalLineToRelative(2f); curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                verticalLineToRelative(-0.41f); curveToRelative(2.93f, 1.19f, 5f, 4.06f, 5f, 7.41f)
                curveToRelative(0f, 2.08f, -0.8f, 3.97f, -2.1f, 5.39f); close()
            }
        }
    }

    val News: ImageVector by lazy {
        simpleIcon("HiNews") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 4f); horizontalLineToRelative(16f); verticalLineToRelative(16f); horizontalLineTo(4f); close()
                moveTo(6f, 6f); verticalLineToRelative(4f); horizontalLineToRelative(5f); verticalLineTo(6f); close()
                moveTo(13f, 6f); verticalLineToRelative(2f); horizontalLineToRelative(5f); verticalLineTo(6f); close()
                moveTo(13f, 9f); verticalLineToRelative(2f); horizontalLineToRelative(5f); verticalLineTo(9f); close()
                moveTo(6f, 12f); verticalLineToRelative(2f); horizontalLineToRelative(12f); verticalLineTo(12f); close()
                moveTo(6f, 16f); verticalLineToRelative(2f); horizontalLineToRelative(12f); verticalLineTo(16f); close()
            }
        }
    }

    val Sports: ImageVector by lazy {
        simpleIcon("HiSports") {
            path(fill = SolidColor(Color.White)) {
                moveTo(19f, 5f); horizontalLineToRelative(-2f); verticalLineTo(3f); horizontalLineTo(7f)
                verticalLineToRelative(2f); horizontalLineTo(5f); curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
                verticalLineToRelative(1f); curveToRelative(0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
                curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f); verticalLineTo(19f)
                horizontalLineTo(7f); verticalLineToRelative(2f); horizontalLineToRelative(10f)
                verticalLineToRelative(-2f); horizontalLineToRelative(-4f); verticalLineToRelative(-3.1f)
                curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
                curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f); verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f); close()
            }
        }
    }

    val Documentary: ImageVector by lazy {
        simpleIcon("HiDoc") {
            path(fill = SolidColor(Color.White)) {
                moveTo(17f, 10.5f); verticalLineTo(7f); curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
                horizontalLineTo(4f); curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f); verticalLineToRelative(10f)
                curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f); horizontalLineToRelative(12f)
                curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f); verticalLineToRelative(-3.5f)
                lineToRelative(4f, 4f); verticalLineToRelative(-11f); lineToRelative(-4f, 4f); close()
            }
        }
    }

    val Movies: ImageVector by lazy {
        simpleIcon("HiMovies") {
            path(fill = SolidColor(Color.White)) {
                moveTo(18f, 4f); lineToRelative(2f, 4f); horizontalLineToRelative(-3f); lineToRelative(-2f, -4f)
                horizontalLineToRelative(-2f); lineToRelative(2f, 4f); horizontalLineToRelative(-3f)
                lineToRelative(-2f, -4f); horizontalLineTo(8f); lineToRelative(2f, 4f); horizontalLineTo(7f)
                lineTo(5f, 4f); horizontalLineTo(4f); curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
                lineTo(2f, 18f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(16f)
                curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(4f); horizontalLineToRelative(-4f); close()
            }
        }
    }

    val Kids: ImageVector by lazy {
        simpleIcon("HiKids") {
            path(fill = SolidColor(Color.White)) {
                moveTo(11.99f, 2f); curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                reflectiveCurveTo(17.52f, 2f, 11.99f, 2f); close()
                moveTo(12f, 20f); curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
                reflectiveCurveToRelative(3.58f, -8f, 8f, -8f); reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
                reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f); close()
                moveTo(15.5f, 11f); curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
                reflectiveCurveTo(16.33f, 8f, 15.5f, 8f); reflectiveCurveTo(14f, 8.67f, 14f, 9.5f)
                reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f); close()
                moveTo(8.5f, 11f); curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
                reflectiveCurveTo(9.33f, 8f, 8.5f, 8f); reflectiveCurveTo(7f, 8.67f, 7f, 9.5f)
                reflectiveCurveTo(7.67f, 11f, 8.5f, 11f); close()
                moveTo(12f, 17.5f); curveToRelative(2.33f, 0f, 4.31f, -1.46f, 5.11f, -3.5f)
                horizontalLineTo(6.89f); curveToRelative(0.8f, 2.04f, 2.78f, 3.5f, 5.11f, 3.5f); close()
            }
        }
    }

    val Music: ImageVector by lazy {
        simpleIcon("HiMusic") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f); verticalLineToRelative(10.55f)
                curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2f, -0.55f)
                curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
                reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
                reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
                verticalLineTo(7f); horizontalLineToRelative(4f); verticalLineTo(3f)
                horizontalLineToRelative(-6f); close()
            }
        }
    }

    val Culture: ImageVector by lazy {
        simpleIcon("HiCulture") {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3f); lineTo(1f, 9f); lineTo(12f, 15f); lineTo(21f, 10.09f)
                verticalLineTo(17f); horizontalLineTo(23f); verticalLineTo(9f); lineTo(12f, 3f); close()
                moveTo(5f, 13.18f); verticalLineTo(17.18f); lineTo(12f, 21f); lineTo(19f, 17.18f)
                verticalLineTo(13.18f); lineTo(12f, 17f); lineTo(5f, 13.18f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        simpleIcon("HiPause") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 19f); horizontalLineToRelative(4f); verticalLineTo(5f); horizontalLineTo(6f); verticalLineToRelative(14f); close()
                moveTo(14f, 5f); verticalLineToRelative(14f); horizontalLineToRelative(4f); verticalLineTo(5f); horizontalLineToRelative(-4f); close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        simpleIcon("HiSkipNext") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 18f); lineToRelative(8.5f, -6f); lineTo(6f, 6f); verticalLineToRelative(12f); close()
                moveTo(16f, 6f); verticalLineToRelative(12f); horizontalLineToRelative(2f); verticalLineTo(6f); horizontalLineToRelative(-2f); close()
            }
        }
    }

    val SkipPrev: ImageVector by lazy {
        simpleIcon("HiSkipPrev") {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 6f); horizontalLineToRelative(2f); verticalLineToRelative(12f); horizontalLineTo(6f); close()
                moveTo(9.5f, 12f); lineToRelative(8.5f, 6f); verticalLineTo(6f); close()
            }
        }
    }

    val VolumeUp: ImageVector by lazy {
        simpleIcon("HiVolumeUp") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 9f); verticalLineToRelative(6f); horizontalLineToRelative(4f); lineToRelative(5f, 5f)
                verticalLineTo(4f); lineTo(7f, 9f); horizontalLineTo(3f); close()
                moveTo(16.5f, 12f); curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
                verticalLineToRelative(8.05f); curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f); close()
                moveTo(14f, 3.23f); verticalLineToRelative(2.06f)
                curveToRelative(2.89f, 0.86f, 5f, 3.54f, 5f, 6.71f)
                reflectiveCurveToRelative(-2.11f, 5.85f, -5f, 6.71f); verticalLineToRelative(2.06f)
                curveToRelative(4.01f, -0.91f, 7f, -4.49f, 7f, -8.77f)
                reflectiveCurveToRelative(-2.99f, -7.86f, -7f, -8.77f); close()
            }
        }
    }

    val VolumeOff: ImageVector by lazy {
        simpleIcon("HiVolumeOff") {
            path(fill = SolidColor(Color.White)) {
                moveTo(16.5f, 12f); curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
                verticalLineToRelative(2.21f); lineToRelative(2.45f, 2.45f)
                curveToRelative(0.03f, -0.2f, 0.05f, -0.41f, 0.05f, -0.63f); close()
                moveTo(4.27f, 3f); lineTo(3f, 4.27f); lineTo(7.73f, 9f); horizontalLineTo(3f)
                verticalLineToRelative(6f); horizontalLineToRelative(4f); lineToRelative(5f, 5f)
                verticalLineToRelative(-6.73f); lineToRelative(4.25f, 4.25f)
                curveToRelative(-0.67f, 0.52f, -1.42f, 0.93f, -2.25f, 1.18f); verticalLineToRelative(2.06f)
                curveToRelative(1.38f, -0.31f, 2.63f, -0.95f, 3.69f, -1.81f); lineTo(19.73f, 21f)
                lineTo(21f, 19.73f); lineTo(4.27f, 3f); close()
                moveTo(12f, 4f); lineTo(9.91f, 6.09f); lineTo(12f, 8.18f); verticalLineTo(4f); close()
            }
        }
    }

    val SettingsTune: ImageVector by lazy {
        simpleIcon("HiQuality") {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 17f); verticalLineToRelative(2f); horizontalLineToRelative(6f); verticalLineToRelative(-2f); horizontalLineTo(3f); close()
                moveTo(3f, 5f); verticalLineToRelative(2f); horizontalLineToRelative(10f); verticalLineTo(5f); horizontalLineTo(3f); close()
                moveTo(13f, 21f); verticalLineToRelative(-2f); horizontalLineToRelative(8f); verticalLineToRelative(-2f); horizontalLineToRelative(-8f)
                verticalLineToRelative(-2f); horizontalLineToRelative(-2f); verticalLineToRelative(6f); horizontalLineToRelative(2f); close()
                moveTo(7f, 9f); verticalLineToRelative(2f); horizontalLineTo(3f); verticalLineToRelative(2f); horizontalLineToRelative(4f)
                verticalLineToRelative(2f); horizontalLineToRelative(2f); verticalLineTo(9f); horizontalLineTo(7f); close()
                moveTo(21f, 13f); verticalLineToRelative(-2f); horizontalLineTo(11f); verticalLineToRelative(2f); horizontalLineToRelative(10f); close()
                moveTo(15f, 9f); horizontalLineToRelative(2f); verticalLineTo(7f); horizontalLineToRelative(4f); verticalLineTo(5f)
                horizontalLineToRelative(-4f); verticalLineTo(3f); horizontalLineToRelative(-2f); verticalLineToRelative(6f); close()
            }
        }
    }

    val Fullscreen: ImageVector by lazy {
        simpleIcon("HiFullscreen") {
            path(fill = SolidColor(Color.White)) {
                moveTo(7f, 14f); horizontalLineTo(5f); verticalLineToRelative(5f); horizontalLineToRelative(5f)
                verticalLineToRelative(-2f); horizontalLineTo(7f); verticalLineToRelative(-3f); close()
                moveTo(5f, 10f); horizontalLineToRelative(2f); verticalLineTo(7f); horizontalLineToRelative(3f)
                verticalLineTo(5f); horizontalLineTo(5f); verticalLineToRelative(5f); close()
                moveTo(17f, 17f); horizontalLineToRelative(-3f); verticalLineToRelative(2f); horizontalLineToRelative(5f)
                verticalLineToRelative(-5f); horizontalLineToRelative(-2f); verticalLineToRelative(3f); close()
                moveTo(14f, 5f); verticalLineToRelative(2f); horizontalLineToRelative(3f); verticalLineToRelative(3f)
                horizontalLineToRelative(2f); verticalLineTo(5f); horizontalLineToRelative(-5f); close()
            }
        }
    }

    val FullscreenExit: ImageVector by lazy {
        simpleIcon("HiFullscreenExit") {
            path(fill = SolidColor(Color.White)) {
                moveTo(5f, 16f); horizontalLineToRelative(3f); verticalLineToRelative(3f); horizontalLineToRelative(2f)
                verticalLineToRelative(-5f); horizontalLineTo(5f); verticalLineToRelative(2f); close()
                moveTo(8f, 8f); horizontalLineTo(5f); verticalLineToRelative(2f); horizontalLineToRelative(5f)
                verticalLineTo(5f); horizontalLineTo(8f); verticalLineToRelative(3f); close()
                moveTo(14f, 19f); horizontalLineToRelative(2f); verticalLineToRelative(-3f); horizontalLineToRelative(3f)
                verticalLineToRelative(-2f); horizontalLineToRelative(-5f); verticalLineToRelative(5f); close()
                moveTo(16f, 8f); verticalLineTo(5f); horizontalLineToRelative(-2f); verticalLineToRelative(5f)
                horizontalLineToRelative(5f); verticalLineTo(8f); horizontalLineToRelative(-3f); close()
            }
        }
    }

    val StarOutline: ImageVector by lazy {
        simpleIcon("HiStarOutline") {
            path(fill = SolidColor(Color.White)) {
                moveTo(22f, 9.24f); lineToRelative(-7.19f, -0.62f); lineTo(12f, 2f)
                lineTo(9.19f, 8.63f); lineTo(2f, 9.24f); lineToRelative(5.46f, 4.73f)
                lineTo(5.82f, 21f); lineTo(12f, 17.27f); lineTo(18.18f, 21f)
                lineToRelative(-1.63f, -7.03f); lineTo(22f, 9.24f); close()
                moveTo(12f, 15.4f); lineToRelative(-3.76f, 2.27f); lineToRelative(1f, -4.28f)
                lineToRelative(-3.32f, -2.88f); lineToRelative(4.38f, -0.38f); lineTo(12f, 6.1f)
                lineToRelative(1.71f, 4.04f); lineToRelative(4.38f, 0.38f); lineToRelative(-3.32f, 2.88f)
                lineToRelative(1f, 4.28f); lineTo(12f, 15.4f); close()
            }
        }
    }

    val Lock: ImageVector by lazy {
        simpleIcon("HiLock") {
            path(fill = SolidColor(Color.White)) {
                moveTo(18f, 8f); horizontalLineToRelative(-1f); verticalLineTo(6f)
                curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f); reflectiveCurveTo(7f, 3.24f, 7f, 6f)
                verticalLineToRelative(2f); horizontalLineTo(6f); curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                verticalLineToRelative(10f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(12f)
                curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(10f)
                curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
                moveTo(12f, 17f); curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
                reflectiveCurveToRelative(0.9f, -2f, 2f, -2f); reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
                reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f); close()
                moveTo(15.1f, 8f); horizontalLineTo(8.9f); verticalLineTo(6f)
                curveToRelative(0f, -1.71f, 1.39f, -3.1f, 3.1f, -3.1f)
                reflectiveCurveToRelative(3.1f, 1.39f, 3.1f, 3.1f); verticalLineToRelative(2f); close()
            }
        }
    }

    private fun simpleIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()
    }
}
