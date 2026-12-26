package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NovaTvDarkColorScheme = darkColorScheme(
    primary = NovaLightBlue,
    onPrimary = NovaBackground,
    primaryContainer = NovaDarkBlue,
    onPrimaryContainer = NovaTextPrimary,
    secondary = NovaMainBlue,
    onSecondary = NovaTextPrimary,
    secondaryContainer = NovaSurfaceElevated,
    onSecondaryContainer = NovaLightBlue,
    tertiary = FavoriteGold,
    onTertiary = NovaBackground,
    background = NovaBackground,
    onBackground = NovaTextPrimary,
    surface = NovaSurface,
    onSurface = NovaTextPrimary,
    surfaceVariant = NovaSurfaceElevated,
    onSurfaceVariant = NovaTextSecondary,
    outline = NovaOutline,
    outlineVariant = NovaSurfaceHighest,
    error = StatusOffline,
    onError = NovaTextPrimary,
)

private val NovaTvShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NovaTvTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = NovaTvDarkColorScheme,
        typography = buildNovaTvTypography(isArabic),
        shapes = NovaTvShapes,
        content = content,
    )
}
