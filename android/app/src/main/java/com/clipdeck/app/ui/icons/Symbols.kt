package com.clipdeck.app.ui.icons

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.clipdeck.app.R
import kotlin.math.roundToInt

private val families = mutableMapOf<Float, FontFamily>()

private fun familyFor(fill: Float): FontFamily {
    val key = (fill.coerceIn(0f, 1f) * 20f).roundToInt() / 20f
    return families.getOrPut(key) {
        FontFamily(
            Font(
                R.font.material_symbols_rounded,
                variationSettings = FontVariation.Settings(
                    FontVariation.Setting("FILL", key),
                    FontVariation.Setting("wght", 400f),
                    FontVariation.Setting("opsz", 24f),
                ),
            ),
        )
    }
}

/**
 * Material Symbols Rounded variable font. The FILL axis is the state axis:
 * 0 outlined, 1 filled. Animated only on state change, never for decoration.
 * docs/DESIGN.md sections 4 and 6.
 */
@Composable
fun Symbol(
    name: String,
    modifier: Modifier = Modifier,
    fill: Float = 0f,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
) {
    val family = familyFor(fill)
    val fontSize = with(LocalDensity.current) { size.toSp() }
    BasicText(
        text = name,
        modifier = modifier,
        style = TextStyle(
            fontFamily = family,
            fontSize = fontSize,
            color = tint,
            fontFeatureSettings = "'liga' 1",
        ),
        maxLines = 1,
    )
}

@Composable
fun AnimatedSymbol(
    name: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    activeTint: Color,
    inactiveTint: Color,
) {
    val fillSpec = spring<Float>(stiffness = Spring.StiffnessMedium, dampingRatio = 0.6f)
    val colorSpec = spring<Color>(stiffness = Spring.StiffnessMedium, dampingRatio = 0.6f)
    val fill by animateFloatAsState(if (active) 1f else 0f, animationSpec = fillSpec, label = "symbol-fill")
    val tint by animateColorAsState(if (active) activeTint else inactiveTint, animationSpec = colorSpec, label = "symbol-tint")
    Symbol(name = name, modifier = modifier, fill = fill, size = size, tint = tint)
}

@Composable
fun AnimatedEqualizerSymbol(
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    activeTint: Color,
    inactiveTint: Color,
) {
    val colorSpec = spring<Color>(stiffness = Spring.StiffnessMedium, dampingRatio = 0.6f)
    val tint by animateColorAsState(if (active) activeTint else inactiveTint, animationSpec = colorSpec, label = "equalizer-tint")
    Icon(
        painter = painterResource(R.drawable.equalizer_24),
        contentDescription = null,
        modifier = modifier.size(size),
        tint = tint,
    )
}
