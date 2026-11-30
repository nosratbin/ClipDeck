package com.clipdeck.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.ChoiceChip
import com.clipdeck.app.ui.components.IconPill
import com.clipdeck.app.ui.components.Mark
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.components.SectionLabel
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.insights.dayLabel
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.accentContentColor
import com.clipdeck.app.ui.theme.raised

data class HistoryUiState(
    val clips: List<Clip> = emptyList(),
    val isLoading: Boolean = false,
    val pinnedCount: Int = 0,
)

private data class Chip(val label: String, val kind: String?)
private val CHIPS = listOf(Chip("All", null), Chip("Text", "text"), Chip("Links", "link"), Chip("Images", "image"), Chip("Code", "code"))

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    searchResults: List<Clip> = emptyList(),
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit = {},
    onCopy: (Clip, Boolean) -> Unit = { _, _ -> },
    onShare: (Clip) -> Unit = {},
    onPin: (Clip) -> Unit = {},
    onDelete: (Clip) -> Unit = {},
    onEdit: (Clip, String) -> Unit = { _, _ -> },
) {
    var query by remember { mutableStateOf("") }
    var activeChip by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Clip?>(null) }
    val searching = query.isNotBlank()
    val all = if (searching) searchResults else state.clips
    val filtered = all.filter { clip -> CHIPS[activeChip].kind == null || clip.kind == CHIPS[activeChip].kind }
    val groups = filtered.groupBy { dayLabel(it.createdAt) }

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
                            "History",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${state.clips.size} clips · ${state.pinnedCount} pinned",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ClipdeckFonts.Mono,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconPill(icon = "search", text = "find")
                }
            }

            item {
                TextField(
                    value = query,
                    onValueChange = { query = it; onQueryChange(it) },
                    placeholder = { Text("Search ${state.clips.size} clips") },
                    leadingIcon = { Symbol("search", tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.SpacingLg) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth().padding(top = ClipTokens.SpacingXs),
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingXs),
                    modifier = Modifier
                        .padding(vertical = ClipTokens.SpacingXs)
                        .horizontalScroll(rememberScrollState()),
                ) {
                    CHIPS.forEachIndexed { index, chip ->
                        ChoiceChip(label = chip.label, selected = activeChip == index) { activeChip = index }
                    }
                }
            }

            item {
                SectionLabel(
                    text = if (searching) "Results" else "Clips",
                    trailing = if (searching) "${filtered.size} found" else "${state.clips.size} total",
                    modifier = Modifier.padding(top = ClipTokens.SpacingSm),
                )
            }

            groups.forEach { (label, clips) ->
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = ClipTokens.SpacingXs),
                    ) {
                        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${clips.size} ${label.lowercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ClipdeckFonts.Mono,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(clips, key = { it.id }) { clip ->
                    ClipRow(
                        clip,
                        onClick = { selected = clip },
                        onCopy = { onCopy(it, true) },
                        onPin = { onPin(it) },
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    SectionCard {
                        Text(
                            when {
                                state.isLoading -> "Loading clips"
                                searching -> "No results for that search."
                                else -> "Nothing captured yet. Copy anything and it lands here."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    selected?.let { clip ->
        ClipDetailSheet(
            clip = clip,
            onDismiss = { selected = null },
            onCopy = { onCopy(it, true); selected = null },
            onPin = { onPin(it); selected = null },
            onShare = onShare,
            onDelete = { onDelete(it); selected = null },
            onSaveEdit = { edited, text -> onEdit(edited, text); selected = null },
        )
    }
}

@Composable
private fun ClipRow(clip: Clip, onClick: () -> Unit, onCopy: (Clip) -> Unit, onPin: (Clip) -> Unit) {
    var dragX by remember { mutableStateOf(0f) }
    val shape = RoundedCornerShape(ClipTokens.RadiusCard)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ClipTokens.RowMinHeight)
            .raised(ClipTokens.ElevationRow, shape)
            .clip(shape)
            .clickable(onClick = onClick)
            .pointerInput(clip.id) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> dragX += amount },
                    onDragEnd = {
                        when {
                            dragX > 80f -> onCopy(clip)
                            dragX < -80f -> onPin(clip)
                        }
                        dragX = 0f
                    },
                )
            }
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = ClipTokens.SpacingMd, vertical = ClipTokens.SpacingMd),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(ClipTokens.SpacingXxl + ClipTokens.SpacingXs)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusRow)),
        ) {
            Symbol(glyphFor(clip.kind), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.SpacingLg)
        }
        Spacer(Modifier.width(ClipTokens.SpacingMd))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                clip.title,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = if (clip.kind == "link" || clip.kind == "code") ClipdeckFonts.Mono else FontFamily.Default,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (clip.preview.isNotBlank() && clip.preview != clip.title) {
                Text(clip.preview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                listOfNotNull(clip.sourceLabel ?: clip.sourcePackage, "${clip.displayChars} chars").joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = ClipdeckFonts.Mono,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (clip.isPinned) {
            Spacer(Modifier.width(ClipTokens.SpacingSm))
            Symbol("push_pin", fill = 1f, tint = accentContentColor(), size = ClipTokens.SpacingLg)
        }
    }
}

private fun glyphFor(kind: String): String = when (kind) {
    "link" -> "link"
    "image" -> "image"
    "code" -> "code"
    else -> "description"
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HistoryScreenEmptyPreview() {
    ClipdeckTheme(darkTheme = true) { HistoryScreen(HistoryUiState()) }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun HistoryScreenPopulatedPreview() {
    ClipdeckTheme(darkTheme = true) {
        HistoryScreen(
            HistoryUiState(
                clips = listOf(
                    Clip(id = 1, kind = "link", title = "developer.android.com/studio", preview = "", createdAt = System.currentTimeMillis(), sourceLabel = "Chrome", charCount = 28, isPinned = true),
                    Clip(id = 2, kind = "code", title = "adb shell dumpsys clipboard", preview = "", createdAt = System.currentTimeMillis(), sourceLabel = "Termux", charCount = 27),
                ),
                pinnedCount = 1,
            ),
        )
    }
}
