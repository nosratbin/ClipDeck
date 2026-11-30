package com.clipdeck.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp

/**
 * Elevation that works in both modes. On paper it is a soft black shadow; on
 * near-black a black shadow is invisible, so it switches to a low-alpha light
 * halo. Neutral only - elevation never carries accent color.
 */
@Composable
fun Modifier.raised(elevation: Dp, shape: Shape, clip: Boolean = false): Modifier {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return shadow(
        elevation = elevation,
        shape = shape,
        clip = clip,
        ambientColor = if (dark) ClipdeckColor.DarkShadowAmbient else ClipdeckColor.LightShadowAmbient,
        spotColor = if (dark) ClipdeckColor.DarkShadowSpot else ClipdeckColor.LightShadowSpot,
    )
}
