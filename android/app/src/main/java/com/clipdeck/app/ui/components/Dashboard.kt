package com.clipdeck.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.accentContentColor
import com.clipdeck.app.ui.theme.raised

/** One day of the capture chart. */
data class DayCount(
    val label: String,
    val day: Int,
    val count: Int,
    val isToday: Boolean,
)

/**
 * The raised dark surface the dashboard is built from: 20 dp radius, hairline
 * outline, `surfaceContainerLow`. docs/DESIGN.md sections 5 and 7.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(ClipTokens.RadiusCard)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .raised(ClipTokens.ElevationCard, shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(ClipTokens.SpacingLg),
        content = content,
    )
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (trailing != null) {
            Text(
                trailing,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = ClipdeckFonts.Nunito,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Small tonal pill for header meta: pin count, capture state. */
@Composable
fun IconPill(icon: String, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = ClipTokens.SpacingSm, vertical = ClipTokens.SpacingXs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingXs),
    ) {
        Symbol(icon, size = ClipTokens.SpacingMd + ClipTokens.SpacingXs, tint = accentContentColor())
        SwapText(
            text,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Accent-on-tonal pill for a tap action (not a toggle). */
@Composable
fun ActionPill(label: String, modifier: Modifier = Modifier, ink: Color = accentContentColor(), onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interaction)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = ClipTokens.SpacingMd, vertical = ClipTokens.SpacingSm),
    ) {
        SwapText(label, style = MaterialTheme.typography.labelLarge, color = ink)
    }
}

/** Segmented-control option: accent fill when selected, tonal when not. */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // Fill and ink cross-fade on a spring; size never changes, so no layout shift.
    val fill by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "chip-fill",
    )
    val ink by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "chip-ink",
    )
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = ink,
        modifier = modifier
            .clip(CircleShape)
            .background(fill)
            .clickable(onClick = onClick)
            .padding(horizontal = ClipTokens.SpacingMd, vertical = ClipTokens.SpacingSm),
    )
}

/**
 * Seven columns, one per day. Today is the accent column with a filled date
 * pill. Height is proportional to the busiest day, so a quiet day stays short.
 */
@Composable
fun WeekBarChart(days: List<DayCount>, modifier: Modifier = Modifier) {
    val max = days.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingXs),
    ) {
        days.forEach { day ->
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(ClipTokens.ChartHeight),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .width(ClipTokens.ChartBarWidth)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusFull)),
                    )
                    if (day.count > 0) {
                        Box(
                            modifier = Modifier
                                .width(ClipTokens.ChartBarWidth)
                                .fillMaxHeight((day.count.toFloat() / max).coerceAtLeast(0.14f))
                                .background(
                                    if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    RoundedCornerShape(ClipTokens.RadiusFull),
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(ClipTokens.SpacingSm))
                Text(
                    day.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(ClipTokens.SpacingXs))
                Box(
                    modifier = Modifier
                        .size(ClipTokens.SpacingXl)
                        .background(
                            if (day.isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        day.day.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Nunito,
                        color = if (day.isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** Label + value over a proportional track, one per clip kind. */
@Composable
fun MetricBar(
    label: String,
    value: Int,
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = ClipdeckFonts.Nunito,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(ClipTokens.SpacingXs))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ClipTokens.SpacingSm)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
            )
        }
    }
}

/** Big number, caption, Nunito footnote. */
@Composable
fun StatTile(
    value: String,
    label: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier) {
        SwapText(
            value,
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(ClipTokens.SpacingXs))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        Text(
            caption,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = ClipdeckFonts.Nunito,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
