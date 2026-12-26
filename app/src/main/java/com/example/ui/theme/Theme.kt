package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HiTvDarkColorScheme = darkColorScheme(
    primary = HiRed,
    onPrimary = HiWhite,
    primaryContainer = HiRedMuted,
    onPrimaryContainer = HiWhite,
    secondary = HiRedBright,
    onSecondary = HiWhite,
    secondaryContainer = HiSurfaceElevated,
    onSecondaryContainer = HiWhite,
    tertiary = HiFavoriteGold,
    onTertiary = HiBlack,
    background = HiBlack,
    onBackground = HiWhite,
    surface = HiSurface,
    onSurface = HiWhite,
    surfaceVariant = HiSurfaceElevated,
    onSurfaceVariant = HiTextSecondary,
    outline = HiOutline,
    outlineVariant = HiSurfaceHighlight,
    error = HiRedBright,
    onError = HiWhite,
)

private val HiTvShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun HiTvTheme(
    isArabic: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = HiTvDarkColorScheme,
        typography = buildHiTvTypography(isArabic),
        shapes = HiTvShapes,
        content = content,
    )
}
