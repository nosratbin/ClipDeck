package com.clipdeck.app.ui.pinned

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.ActionPill
import com.clipdeck.app.ui.components.IconPill
import com.clipdeck.app.ui.components.Mark
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.components.SectionLabel
import com.clipdeck.app.ui.components.StatTile
import com.clipdeck.app.ui.components.SwapText
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.accentContentColor
import com.clipdeck.app.ui.theme.raised
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class PinnedUiState(
    val clips: List<Clip> = emptyList(),
    val isLoading: Boolean = false,
)

@Composable
fun PinnedScreen(
    state: PinnedUiState,
    modifier: Modifier = Modifier,
    onCopy: (Clip) -> Unit = {},
    onUnpin: (Clip) -> Unit = {},
    onBrowse: () -> Unit = {},
) {
    val pinnedBytes = state.clips.sumOf { it.approxBytes }
    val oldest = state.clips.minOfOrNull { it.createdAt }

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
                            "Pinned",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "kept forever · never pruned",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ClipdeckFonts.Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconPill(icon = "push_pin", text = state.clips.size.toString())
                }
            }

            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(modifier = Modifier.weight(1f)) {
                            SwapText(
                                state.clips.size.toString(),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            SwapText(
                                if (state.clips.size == 1) "clip kept forever" else "clips kept forever",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                "survives clear all and retention",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = ClipdeckFonts.Nunito,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Symbol("push_pin", fill = 1f, tint = accentContentColor(), size = ClipTokens.SpacingXl)
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        value = oldest?.let(::formatDay) ?: "—",
                        label = "oldest pin",
                        caption = "kept since",
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = formatBytes(pinnedBytes),
                        label = "on device",
                        caption = "pinned only",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (state.clips.isEmpty()) {
                item {
                    SectionCard {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(vertical = ClipTokens.SpacingXl),
                        ) {
                            Mark(size = ClipTokens.MarkWatermarkSize, modifier = Modifier.alpha(0.12f))
                            Spacer(Modifier.height(ClipTokens.SpacingMd))
                            Text(
                                "Nothing pinned yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(ClipTokens.SpacingXs))
                            Text(
                                "Swipe a clip left in History to keep it here. Pinned clips are never pruned or reordered.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(ClipTokens.SpacingLg))
                            ActionPill(label = "Browse history", onClick = onBrowse)
                        }
                    }
                }
            } else {
                item { SectionLabel("Saved clips", trailing = "${state.clips.size} pinned", modifier = Modifier.padding(top = ClipTokens.SpacingSm)) }
                items(state.clips, key = { it.id }) { clip ->
                    val shape = RoundedCornerShape(ClipTokens.RadiusRow)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .animateItem()
                            .fillMaxWidth()
                            .heightIn(min = ClipTokens.RowMinHeight)
                            .raised(ClipTokens.ElevationRow, shape)
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, shape)
                            .clickable { onCopy(clip) }
                            .padding(horizontal = ClipTokens.SpacingLg, vertical = ClipTokens.SpacingMd),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(ClipTokens.SpacingXxl + ClipTokens.SpacingXs)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusChip)),
                        ) {
                            Symbol("push_pin", fill = 1f, tint = accentContentColor(), size = ClipTokens.IconRow)
                        }
                        Spacer(Modifier.width(ClipTokens.SpacingMd))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                clip.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                listOfNotNull(clip.sourceLabel ?: clip.sourcePackage, "${clip.displayChars} chars", formatBytes(clip.approxBytes))
                                    .joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = ClipdeckFonts.Nunito,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(ClipTokens.SpacingSm))
                        ActionPill(label = "Unpin", onClick = { onUnpin(clip) })
                    }
                }
            }
        }
    }
}

private fun formatDay(createdAt: Long): String =
    DateTimeFormatter.ofPattern("d MMM").format(Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()))

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format("%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PinnedScreenEmptyPreview() {
    ClipdeckTheme(darkTheme = true) { PinnedScreen(PinnedUiState()) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PinnedScreenPopulatedPreview() {
    ClipdeckTheme(darkTheme = true) {
        PinnedScreen(
            PinnedUiState(
                clips = listOf(
                    Clip(id = 1, kind = "link", title = "developer.android.com/studio", preview = "", createdAt = System.currentTimeMillis(), sourceLabel = "Chrome", charCount = 28, sizeBytes = 28, isPinned = true),
                    Clip(id = 2, kind = "text", title = "The hook must never block system_server", preview = "", createdAt = System.currentTimeMillis(), sourceLabel = "Notes", charCount = 41, sizeBytes = 41, isPinned = true),
                ),
            ),
        )
    }
}
