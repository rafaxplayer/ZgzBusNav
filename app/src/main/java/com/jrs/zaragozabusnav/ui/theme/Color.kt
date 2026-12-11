package com.jrs.zaragozabusnav.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val ZgzPrimary = Color(0xFF0F4C81)       // #0F4C81
val ZgzSecondary = Color(0xFF2B7A78)     // #2B7A78
val ZgzAccentAlert = Color(0xFFE05A47)   // #E05A47
val ZgzBackground = Color(0xFFF4F7FA)    // #F4F7FA
val ZgzSurface = Color(0xFFFFFFFF)       // #FFFFFF
val ZgzText = Color(0xFF14213D)          // #14213D

// Gradients
val HubHeaderGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF0F4C81), Color(0xFF1C63A8), Color(0xFF0F4C81))
)

val HubGoldGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF2B7A78), Color(0xFF0F4C81), Color(0xFF14213D))
)

val HubCardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF4F7FA))
)
