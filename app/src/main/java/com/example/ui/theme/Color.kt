package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// NOVATV Blue Gradient Dark Palette
val NovaLightBlue = Color(0xFF38BDF8)
val NovaMainBlue = Color(0xFF2563EB)
val NovaDarkBlue = Color(0xFF312E81)
val NovaBackground = Color(0xFF0F172A)

val NovaSurface = Color(0xFF162038)
val NovaSurfaceElevated = Color(0xFF1E2B4A)
val NovaSurfaceHighest = Color(0xFF25355B)
val NovaOutline = Color(0xFF2E406B)

val NovaTextPrimary = Color(0xFFF8FAFC)
val NovaTextSecondary = Color(0xFFB4C5E4)
val NovaTextMuted = Color(0xFF7B90B8)

val StatusOnline = Color(0xFF22C55E)
val StatusOffline = Color(0xFFEF4444)
val StatusWarning = Color(0xFFF59E0B)
val FavoriteGold = Color(0xFFFBBF24)

val NovaBlueGradient = Brush.linearGradient(
    colors = listOf(NovaLightBlue, NovaMainBlue, NovaDarkBlue)
)

val NovaButtonGradient = Brush.horizontalGradient(
    colors = listOf(NovaLightBlue, NovaMainBlue)
)

val NovaCardGradient = Brush.verticalGradient(
    colors = listOf(NovaSurfaceElevated, NovaSurface)
)

val NovaHeaderGradient = Brush.horizontalGradient(
    colors = listOf(NovaDarkBlue, NovaMainBlue.copy(alpha = 0.85f))
)
