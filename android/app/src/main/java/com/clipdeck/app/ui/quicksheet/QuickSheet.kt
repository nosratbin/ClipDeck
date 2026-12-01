package com.clipdeck.app.ui.quicksheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.IconPill
import com.clipdeck.app.ui.components.SwapText
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme

data class QuickSheetUiState(
    val clips: List<Clip> = emptyList(),
)

/**
 * Compact quick-copy sheet opened from the bubble: the eight newest clips as
 * dashboard cards, one search field, nothing else. docs/DESIGN.md section 8.
 */
@Composable
fun QuickSheet(
    state: QuickSheetUiState,
    modifier: Modifier = Modifier,
    onCopy: (Clip) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    val visible = remember(state.clips, query) {
        val recent = state.clips.take(SHEET_LIMIT)
        if (query.isBlank()) recent else recent.filter { it.title.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = ClipTokens.SpacingLg, end = ClipTokens.SpacingLg, bottom = ClipTokens.SpacingLg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Quick copy",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                SwapText(
                    "${state.clips.take(SHEET_LIMIT).size} most recent",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconPill(icon = "content_copy", text = "tap")
        }

        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search recents") },
            leadingIcon = { Symbol("search", tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.SpacingLg) },
            singleLine = true,
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth().padding(top = ClipTokens.SpacingMd),
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = ClipTokens.SpacingMd),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(visible, key = { it.id }) { clip ->
                QuickRow(clip = clip, onCopy = { onCopy(clip) })
            }
            if (visible.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(ClipTokens.RadiusCard))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(ClipTokens.RadiusCard))
                            .padding(ClipTokens.SpacingMd),
                    ) {
                        Text(
                            if (query.isBlank()) "Nothing captured yet. Copy anything and it lands here." else "No recent clip matches that.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickRow(clip: Clip, onCopy: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ClipTokens.QuickRowHeight)
            .clip(RoundedCornerShape(ClipTokens.RadiusButton))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(ClipTokens.RadiusButton))
            .clickable(onClick = onCopy)
            .padding(horizontal = ClipTokens.SpacingMd, vertical = ClipTokens.SpacingSm),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(ClipTokens.SpacingXxl)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(ClipTokens.RadiusChip)),
        ) {
            Symbol(glyphFor(clip.kind), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.SpacingLg)
        }
        Spacer(Modifier.width(ClipTokens.SpacingSm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                clip.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                listOfNotNull(clip.sourceLabel ?: clip.sourcePackage, if (clip.kind == "image") null else "${clip.displayChars} chars").joinToString(" · "),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = ClipdeckFonts.Nunito,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(ClipTokens.SpacingSm))
        Symbol("content_copy", tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.SpacingLg)
    }
}

private fun glyphFor(kind: String): String = when (kind) {
    "link" -> "link"
    "image" -> "image"
    "code" -> "code"
    else -> "description"
}

private const val SHEET_LIMIT = 8

@Preview(showBackground = true)
@Composable
private fun QuickSheetEmptyPreview() {
    ClipdeckTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.surfaceContainer)) {
            QuickSheet(QuickSheetUiState())
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickSheetPopulatedPreview() {
    ClipdeckTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.surfaceContainer)) {
            QuickSheet(
                QuickSheetUiState(
                    clips = listOf(
                        Clip(id = 1, kind = "link", title = "developer.android.com/studio", preview = "", createdAt = 0, sourceLabel = "Chrome", charCount = 28),
                        Clip(id = 2, kind = "text", title = "The hook must never block system_server", preview = "", createdAt = 0, sourceLabel = "Notes", charCount = 40),
                        Clip(id = 3, kind = "code", title = "adb shell dumpsys clipboard", preview = "", createdAt = 0, sourceLabel = "Termux", charCount = 27),
                    ),
                ),
            )
        }
    }
}
