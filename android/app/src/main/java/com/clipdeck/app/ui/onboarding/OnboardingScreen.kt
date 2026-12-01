package com.clipdeck.app.ui.onboarding

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.clipdeck.app.ui.components.ActionPill
import com.clipdeck.app.ui.components.Mark
import com.clipdeck.app.ui.components.SwapIcon
import com.clipdeck.app.ui.components.SwapText
import com.clipdeck.app.ui.components.pressScale
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.accentContentColor
import com.clipdeck.app.ui.theme.raised

data class OnboardingUiState(val step: Int = 0)

private data class Step(val icon: String, val title: String, val body: String)

private val STEPS = listOf(
    Step(
        icon = "extension",
        title = "Rooted? Enable the module",
        body = "In Vector, enable Clipdeck, scope it to System Framework and reboot once. Every copy is then captured automatically.",
    ),
    Step(
        icon = "content_copy",
        title = "No root? Save as you go",
        body = "Open Clipdeck, tap its tile or bubble to save what you copied. Or pick Share → Clipdeck, or Save to Clipdeck on selected text.",
    ),
    Step(
        icon = "content_paste",
        title = "Tap to copy",
        body = "Open a clip and tap Copy. With root, the bubble can also paste it for you.",
    ),
)

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onNext: () -> Unit,
    onRequestNotifications: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val index = state.step.coerceIn(0, STEPS.lastIndex)
    val step = STEPS[index]
    val last = index == STEPS.lastIndex
    val ctaShape = RoundedCornerShape(ClipTokens.RadiusButton)
    val ctaPress = remember { MutableInteractionSource() }

    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(ClipTokens.SpacingLg)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(ClipTokens.TouchTargetMin)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusRow)),
                ) {
                    Mark(size = ClipTokens.SpacingXl)
                }
                Spacer(Modifier.width(ClipTokens.SpacingMd))
                Column {
                    Text(
                        "clipdeck",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = ClipdeckFonts.Nunito,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    SwapText(
                        "STEP ${index + 1} OF ${STEPS.size} · LOCAL ONLY",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(ClipTokens.SpacingXl))
            Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingXs), modifier = Modifier.fillMaxWidth()) {
                repeat(STEPS.size) { segment ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(ClipTokens.SpacingXs)
                            .clip(CircleShape)
                            .background(
                                if (segment <= index) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                    )
                }
            }

            Spacer(Modifier.height(ClipTokens.SpacingXxl))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(ClipTokens.SpacingXxl + ClipTokens.SpacingXl)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusCard)),
            ) {
                SwapIcon(step.icon, tint = accentContentColor(), size = ClipTokens.SpacingXl)
            }

            Spacer(Modifier.height(ClipTokens.SpacingLg))
            Text(
                step.title,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(ClipTokens.SpacingMd))
            Text(
                step.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (index == 0) {
                Spacer(Modifier.height(ClipTokens.SpacingLg))
                ActionPill(label = "Grant notifications", onClick = onRequestNotifications)
            }

            Spacer(Modifier.weight(1f))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ClipTokens.TouchTargetMin + ClipTokens.SpacingSm)
                    .pressScale(ctaPress)
                    .raised(ClipTokens.ElevationRaised, ctaShape)
                    .clip(ctaShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(interactionSource = ctaPress, indication = LocalIndication.current, onClick = onNext),
            ) {
                SwapText(
                    if (last) "Start capture" else "Continue",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.width(ClipTokens.SpacingSm))
                Symbol("arrow_forward", tint = MaterialTheme.colorScheme.onPrimary, size = ClipTokens.SpacingLg)
            }

            Spacer(Modifier.height(ClipTokens.SpacingMd))
            Text(
                "Change any of this later in Settings.",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = ClipdeckFonts.Nunito,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun OnboardingDarkPreview() {
    ClipdeckTheme(darkTheme = true) { OnboardingScreen(OnboardingUiState(0), {}) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun OnboardingLightPreview() {
    ClipdeckTheme(darkTheme = false) { OnboardingScreen(OnboardingUiState(2), {}) }
}
