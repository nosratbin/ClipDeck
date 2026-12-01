package com.clipdeck.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ClipdeckColor.Accent,
    onPrimary = ClipdeckColor.OnAccent,
    primaryContainer = ClipdeckColor.DarkPrimaryContainer,
    onPrimaryContainer = ClipdeckColor.DarkOnPrimaryContainer,
    background = ClipdeckColor.DarkBackground,
    onBackground = ClipdeckColor.DarkOnSurface,
    surface = ClipdeckColor.DarkSurface,
    onSurface = ClipdeckColor.DarkOnSurface,
    surfaceVariant = ClipdeckColor.DarkSurfaceContainer,
    onSurfaceVariant = ClipdeckColor.DarkOnSurfaceVariant,
    surfaceContainerLowest = ClipdeckColor.DarkSurface,
    surfaceContainerLow = ClipdeckColor.DarkSurfaceContainerLow,
    surfaceContainer = ClipdeckColor.DarkSurfaceContainer,
    surfaceContainerHigh = ClipdeckColor.DarkSurfaceContainerHigh,
    surfaceContainerHighest = ClipdeckColor.DarkSurfaceContainerHighest,
    outline = ClipdeckColor.DarkOutline,
    outlineVariant = ClipdeckColor.DarkOutlineVariant,
    tertiary = ClipdeckColor.DarkWarning,
    error = ClipdeckColor.DarkError,
)

private val LightColorScheme = lightColorScheme(
    primary = ClipdeckColor.Accent,
    onPrimary = ClipdeckColor.OnAccent,
    primaryContainer = ClipdeckColor.LightPrimaryContainer,
    onPrimaryContainer = ClipdeckColor.LightOnPrimaryContainer,
    background = ClipdeckColor.LightBackground,
    onBackground = ClipdeckColor.LightOnSurface,
    surface = ClipdeckColor.LightSurface,
    onSurface = ClipdeckColor.LightOnSurface,
    surfaceVariant = ClipdeckColor.LightSurfaceContainer,
    onSurfaceVariant = ClipdeckColor.LightOnSurfaceVariant,
    surfaceContainerLowest = ClipdeckColor.LightSurface,
    surfaceContainerLow = ClipdeckColor.LightSurfaceContainerLow,
    surfaceContainer = ClipdeckColor.LightSurfaceContainer,
    surfaceContainerHigh = ClipdeckColor.LightSurfaceContainerHigh,
    surfaceContainerHighest = ClipdeckColor.LightSurfaceContainerHighest,
    outline = ClipdeckColor.LightOutline,
    outlineVariant = ClipdeckColor.LightOutlineVariant,
    tertiary = ClipdeckColor.LightWarning,
    error = ClipdeckColor.LightError,
)

/**
 * Accent for *foreground* use (text, icons). On paper the raw accent fails
 * 4.5:1, so it darkens to `accentText`; on dark it stays the signal cyan.
 * docs/DESIGN.md section 2.
 */
@Composable
fun accentContentColor(): Color =
    if (MaterialTheme.colorScheme.background.luminance() > 0.5f) ClipdeckColor.LightAccentText else ClipdeckColor.Accent

@Composable
fun ClipdeckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    LaunchedEffect(darkTheme) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = ClipdeckTypography,
        content = content,
    )
}
