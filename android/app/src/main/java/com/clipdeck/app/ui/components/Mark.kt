package com.clipdeck.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The Fold, drawn directly from the approved geometry in brand/clipdeck-mark.svg.
 * No raster asset, no opacity tricks, no theme color literals.
 */
@Composable
fun Mark(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    val back = MaterialTheme.colorScheme.surfaceContainerHighest
    val middle = MaterialTheme.colorScheme.surfaceContainerHigh
    val front = MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier.then(Modifier.size(size))) {
        val scale = this.size.minDimension / 1024f
        val backPath = Path().apply { addRoundRect(roundRect(216f, 216f, 872f, 872f, 150f, scale)) }
        val middlePath = Path().apply { addRoundRect(roundRect(184f, 184f, 840f, 840f, 150f, scale)) }
        val frontPath = Path().apply {
            addRoundRect(roundRect(152f, 152f, 808f, 808f, 150f, scale))
            addRoundRect(
                RoundRect(
                    360f * scale,
                    152f * scale,
                    600f * scale,
                    240f * scale,
                    CornerRadius(0f),
                    CornerRadius(0f),
                    CornerRadius(16f * scale),
                    CornerRadius(16f * scale),
                ),
            )
            fillType = PathFillType.EvenOdd
        }
        drawPath(backPath, back)
        drawPath(middlePath, middle)
        drawPath(frontPath, front)
    }
}

private fun roundRect(l: Float, t: Float, r: Float, b: Float, radius: Float, scale: Float) =
    RoundRect(
        l * scale,
        t * scale,
        r * scale,
        b * scale,
        CornerRadius(radius * scale),
        CornerRadius(radius * scale),
        CornerRadius(radius * scale),
        CornerRadius(radius * scale),
    )
