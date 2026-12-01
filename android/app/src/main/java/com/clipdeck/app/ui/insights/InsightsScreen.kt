package com.clipdeck.app.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.DayCount
import com.clipdeck.app.ui.components.IconPill
import com.clipdeck.app.ui.components.Mark
import com.clipdeck.app.ui.components.MetricBar
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.components.SectionLabel
import com.clipdeck.app.ui.components.StatTile
import com.clipdeck.app.ui.components.WeekBarChart
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.accentContentColor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

data class InsightsUiState(
    val clips: List<Clip> = emptyList(),
    val pinnedCount: Int = 0,
)

data class WeekStats(
    val days: List<DayCount>,
    val todayCount: Int,
    val thisWeek: Int,
    val lastWeek: Int,
    val bestDay: Int,
    val kinds: List<Pair<String, Int>>,
    val allTimeKinds: List<Pair<String, Int>>,
)

/** Week + kind breakdown for the Insights page. Pure, so it stays previewable. */
fun weekStats(clips: List<Clip>): WeekStats {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val weekStart = today.minusDays(6)
    val prevStart = today.minusDays(13)
    val days = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        DayCount(
            label = date.dayOfWeek.name.take(1),
            day = date.dayOfMonth,
            count = clips.count { clipDate(it, zone) == date },
            isToday = offset == 0,
        )
    }
    val inThisWeek = clips.filter { val day = clipDate(it, zone); !day.isBefore(weekStart) && !day.isAfter(today) }
    return WeekStats(
        days = days,
        todayCount = days.last().count,
        thisWeek = inThisWeek.size,
        lastWeek = clips.count { val day = clipDate(it, zone); !day.isBefore(prevStart) && day.isBefore(weekStart) },
        bestDay = days.maxOf { it.count },
        kinds = kindCounts(inThisWeek),
        allTimeKinds = kindCounts(clips),
    )
}

fun dayLabel(createdAt: Long): String {
    val today = LocalDate.now(ZoneId.systemDefault())
    val day = Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
    return when (day) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> "Earlier"
    }
}

@Composable
fun InsightsScreen(
    state: InsightsUiState,
    modifier: Modifier = Modifier,
) {
    val stats = remember(state.clips) { weekStats(state.clips) }

    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = ClipTokens.SpacingLg, end = ClipTokens.SpacingLg, bottom = ClipTokens.SpacingXxl),
            verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = ClipTokens.SpacingSm),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(ClipTokens.SpacingXxl + ClipTokens.SpacingSm)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusRow)),
                    ) {
                        Mark(size = ClipTokens.SpacingXl)
                    }
                    Spacer(Modifier.width(ClipTokens.SpacingMd))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Insights",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "last 7 days · local only",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ClipdeckFonts.Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconPill(icon = "content_copy", text = state.clips.size.toString())
                }
            }

            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Captured this week",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${stats.thisWeek} / ${state.clips.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ClipdeckFonts.Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(ClipTokens.SpacingLg))
                    WeekBarChart(stats.days)
                }
            }

            item {
                SectionCard {
                    WeekHeadline(stats)
                    if (stats.kinds.isNotEmpty()) {
                        Spacer(Modifier.height(ClipTokens.SpacingLg))
                        val total = stats.kinds.sumOf { it.second }.coerceAtLeast(1)
                        Column(verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingMd)) {
                            stats.kinds.forEach { (label, count) ->
                                MetricBar(label = label, value = count, fraction = count.toFloat() / total)
                            }
                        }
                    } else {
                        Spacer(Modifier.height(ClipTokens.SpacingXs))
                        Text(
                            "Nothing captured this week yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        value = stats.todayCount.toString(),
                        label = "clips today",
                        caption = "since midnight",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = stats.bestDay.toString(),
                        label = "best day",
                        caption = "this week",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        value = state.clips.size.toString(),
                        label = "clips kept",
                        caption = "all time",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = state.pinnedCount.toString(),
                        label = "pinned",
                        caption = "kept forever",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item { SectionLabel("Kind mix", trailing = "all time", modifier = Modifier.padding(top = ClipTokens.SpacingSm)) }
            item {
                SectionCard {
                    if (stats.allTimeKinds.isEmpty()) {
                        Text(
                            "Copy something and the mix appears here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        val total = stats.allTimeKinds.sumOf { it.second }.coerceAtLeast(1)
                        Column(verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingMd)) {
                            stats.allTimeKinds.forEach { (label, count) ->
                                MetricBar(label = label, value = count, fraction = count.toFloat() / total)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekHeadline(stats: WeekStats) {
    val accent = SpanStyle(color = accentContentColor(), fontWeight = FontWeight.SemiBold)
    val delta = stats.thisWeek - stats.lastWeek
    val text = buildAnnotatedString {
        withStyle(accent) { append(stats.thisWeek.toString()) }
        append(if (stats.thisWeek == 1) " clip saved this week, " else " clips saved this week, ")
        if (delta == 0) {
            append("level with last week.")
        } else {
            withStyle(accent) { append(abs(delta).toString()) }
            append(if (delta > 0) " more than last week." else " fewer than last week.")
        }
    }
    Text(text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
}

private fun clipDate(clip: Clip, zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(clip.createdAt).atZone(zone).toLocalDate()

private fun kindCounts(clips: List<Clip>): List<Pair<String, Int>> = listOf(
    "Text" to clips.count { it.kind == "text" || it.kind == "html" },
    "Links" to clips.count { it.kind == "link" },
    "Images" to clips.count { it.kind == "image" },
    "Code" to clips.count { it.kind == "code" },
    "Other" to clips.count { it.kind !in setOf("text", "html", "link", "image", "code") },
).filter { it.second > 0 }

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun InsightsScreenEmptyPreview() {
    ClipdeckTheme(darkTheme = true) { InsightsScreen(InsightsUiState()) }
}

@Preview(showBackground = true, heightDp = 1000)
@Composable
private fun InsightsScreenPopulatedPreview() {
    val now = System.currentTimeMillis()
    ClipdeckTheme(darkTheme = false) {
        InsightsScreen(
            InsightsUiState(
                clips = listOf(
                    Clip(id = 1, kind = "link", title = "developer.android.com/studio", preview = "", createdAt = now, sourceLabel = "Chrome", charCount = 28),
                    Clip(id = 2, kind = "code", title = "adb shell dumpsys clipboard", preview = "", createdAt = now, sourceLabel = "Termux", charCount = 27),
                    Clip(id = 3, kind = "text", title = "The hook must never block system_server", preview = "", createdAt = now, sourceLabel = "Notes", charCount = 41),
                ),
                pinnedCount = 1,
            ),
        )
    }
}
