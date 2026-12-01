package com.clipdeck.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens

// Strong ease-out: defaults like EaseOut read weak for a label roll.
private val SwapEase = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private const val LETTER_STAGGER_MS = 25
private const val LETTER_ENTER_MS = 280
private const val LETTER_EXIT_MS = 160

// Clips vertically (letters roll out of a slot) but never horizontally, so a
// longer label leaving is not cut while the button narrows.
private val RollSlot = GenericShape { size, _ -> addRect(Rect(-1e5f, 0f, size.width + 1e5f, size.height)) }

// Width glide when the label length changes; critically damped, no bounce.
private val WidthGlide = spring(dampingRatio = 1f, stiffness = 600f, visibilityThreshold = IntSize.VisibilityThreshold)

/**
 * A label that rolls to its new text one letter at a time, left to right.
 * Old and new labels are separate layers, so proportional glyph widths never
 * jitter. TalkBack reads the whole label, not the letters.
 */
@Composable
fun SwapText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.None using SizeTransform(clip = false) { _, _ -> WidthGlide } },
        contentAlignment = Alignment.CenterStart,
        label = "swap-text",
        modifier = modifier
            .clip(RollSlot)
            .clearAndSetSemantics { contentDescription = text },
    ) { label ->
        Row {
            label.forEachIndexed { i, char ->
                Text(
                    char.toString(),
                    style = style,
                    color = color,
                    modifier = Modifier.animateEnterExit(
                        enter = slideInVertically(tween(LETTER_ENTER_MS, i * LETTER_STAGGER_MS, SwapEase)) { (it * 1.05f).toInt() } +
                            fadeIn(tween(LETTER_ENTER_MS, i * LETTER_STAGGER_MS, SwapEase)),
                        // Exits cascade at half the stagger so the old tail lingers briefly.
                        exit = slideOutVertically(tween(LETTER_EXIT_MS, i * LETTER_STAGGER_MS / 2, SwapEase)) { -(it * 1.05f).toInt() } +
                            fadeOut(tween(LETTER_EXIT_MS, i * LETTER_STAGGER_MS / 2, SwapEase)),
                    ),
                )
            }
        }
    }
}

/** A Material Symbol that rolls up to its replacement (glyph or FILL change). */
@Composable
fun SwapIcon(
    name: String,
    tint: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    fill: Float = 0f,
) {
    AnimatedContent(
        targetState = name to fill,
        transitionSpec = {
            (slideInVertically(tween(LETTER_ENTER_MS, easing = SwapEase)) { it / 2 } + fadeIn(tween(LETTER_ENTER_MS, easing = SwapEase))) togetherWith
                (slideOutVertically(tween(LETTER_EXIT_MS, easing = SwapEase)) { -it / 2 } + fadeOut(tween(LETTER_EXIT_MS, easing = SwapEase)))
        },
        contentAlignment = Alignment.Center,
        label = "swap-icon",
        modifier = modifier.clip(RollSlot),
    ) { (glyph, glyphFill) ->
        Box { Symbol(glyph, fill = glyphFill, tint = tint, size = size) }
    }
}

/** Press feedback for any tappable surface: scale 0.97, 160 ms ease-out. docs/DESIGN.md section 6. */
@Composable
fun Modifier.pressScale(interaction: InteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) ClipTokens.PressScale else 1f,
        tween(ClipTokens.PressDurationMs, easing = EaseOut),
        label = "press-scale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
