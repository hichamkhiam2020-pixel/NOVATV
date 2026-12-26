package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// HI TV Premium Cinematic Palette: Netflix Red (#E50914), Obsidian Black (#101010), White (#FFFFFF)
val HiRed = Color(0xFFE50914)
val HiRedBright = Color(0xFFFF1E2D)
val HiRedDeep = Color(0xFFA80710)
val HiRedMuted = Color(0xFF3B090C)

val HiBlack = Color(0xFF101010)
val HiDeepBlack = Color(0xFF080808)
val HiSurface = Color(0xFF181818)
val HiSurfaceElevated = Color(0xFF222222)
val HiSurfaceHighlight = Color(0xFF2C2C2C)
val HiOutline = Color(0xFF303030)

val HiWhite = Color(0xFFFFFFFF)
val HiTextSecondary = Color(0xFFCCCCCC)
val HiTextMuted = Color(0xFF8C8C8C)

val HiLiveGreen = Color(0xFF00C853)
val HiWarningAmber = Color(0xFFFFB300)
val HiFavoriteGold = Color(0xFFFFD600)

val HiRedGlowBrush = Brush.verticalGradient(
    colors = listOf(HiRed.copy(alpha = 0.28f), HiBlack)
)

val HiHeroOverlayBrush = Brush.verticalGradient(
    colors = listOf(
        HiBlack.copy(alpha = 0.55f),
        HiBlack.copy(alpha = 0.20f),
        HiBlack.copy(alpha = 0.78f),
        HiBlack,
    )
)

val HiPosterOverlayBrush = Brush.verticalGradient(
    colors = listOf(
        Color.Transparent,
        HiBlack.copy(alpha = 0.35f),
        HiBlack.copy(alpha = 0.94f),
    )
)
