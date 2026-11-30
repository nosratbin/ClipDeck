package com.clipdeck.app.ui.theme

import androidx.compose.ui.graphics.Color

// All hex lives here. No other file may contain a color literal. docs/DESIGN.md.
object ClipdeckColor {
    // Signal accent (both modes)
    val Accent = Color(0xFF00B7C9)
    val OnAccent = Color(0xFF111113)

    // Dark
    val DarkBackground = Color(0xFF0B0B0C)
    val DarkSurface = Color(0xFF0E0E10)
    val DarkSurfaceContainerLow = Color(0xFF141416)
    val DarkSurfaceContainer = Color(0xFF18181B)
    val DarkSurfaceContainerHigh = Color(0xFF1F1F23)
    val DarkSurfaceContainerHighest = Color(0xFF26262B)
    val DarkOnSurface = Color(0xFFF2F2F0)
    val DarkOnSurfaceVariant = Color(0xFFA0A0A6)
    val DarkOutline = Color(0xFF3A3A40)
    val DarkOutlineVariant = Color(0xFF26262B)
    val DarkPrimaryContainer = Color(0xFF06363E)
    val DarkOnPrimaryContainer = Color(0xFFA5F3FC)
    val DarkWarning = Color(0xFFF0B37E)
    val DarkError = Color(0xFFFF6B6B)

    // Elevation. On paper a shadow is black; on near-black it has to be a
    // low-alpha light halo or there is nothing to see.
    val LightShadowAmbient = Color(0x14000000)
    val LightShadowSpot = Color(0x1F000000)
    val DarkShadowAmbient = Color(0x1AFFFFFF)
    val DarkShadowSpot = Color(0x24FFFFFF)

    // Light (warm paper)
    val LightBackground = Color(0xFFF6F6F1)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceContainerLow = Color(0xFFFFFFFF)
    val LightSurfaceContainer = Color(0xFFEEEEE7)
    val LightSurfaceContainerHigh = Color(0xFFEEEEE7)
    val LightSurfaceContainerHighest = Color(0xFFFFFFFF)
    val LightOnSurface = Color(0xFF16160F)
    val LightOnSurfaceVariant = Color(0xFF5E5E57)
    val LightOutline = Color(0xFFDEDED4)
    val LightOutlineVariant = Color(0xFFC6C6BA)
    val LightPrimaryContainer = Color(0xFFCFFAFE)
    val LightOnPrimaryContainer = Color(0xFF0C6F78)
    val LightAccentText = Color(0xFF005E68)
    val LightWarning = Color(0xFFA86400)
    val LightError = Color(0xFFCE3B3B)
    val LightSuccess = Color(0xFF4F7A46)
}
