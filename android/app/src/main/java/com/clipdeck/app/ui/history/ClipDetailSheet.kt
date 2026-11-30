package com.clipdeck.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.IconPill
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.raised
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * One clip, full size. The header and the action bar are pinned; only the body
 * scrolls, so a 1000-line clip never buries Copy or Save. The body swaps to an
 * editor in place - same sheet, same height, no second screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipDetailSheet(
    clip: Clip,
    onDismiss: () -> Unit,
    onCopy: (Clip) -> Unit = {},
    onPin: (Clip) -> Unit = {},
    onShare: (Clip) -> Unit = {},
    onDelete: (Clip) -> Unit = {},
    onSaveEdit: (Clip, String) -> Unit = { _, _ -> },
) {
    var editing by remember(clip.id) { mutableStateOf(false) }
    var draft by remember(clip.id) { mutableStateOf("") }
    // A fresh scroll position per clip, so a long clip never opens mid-content.
    val bodyScroll = remember(clip.id) { ScrollState(0) }
    val mono = clip.kind == "link" || clip.kind == "code"
    val content = clipContent(clip)
    // Only long clips (or the editor) need the full-height scroll region.
    val longBody = content.length > 600

    ModalBottomSheet(
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (editing || longBody) Modifier.fillMaxHeight(0.94f) else Modifier)
                .imePadding()
                .padding(horizontal = ClipTokens.SpacingLg)
                .padding(bottom = ClipTokens.SpacingMd),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(ClipTokens.SpacingXxl + ClipTokens.SpacingXs)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusRow)),
                ) {
                    Symbol(kindGlyph(clip.kind), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.SpacingLg)
                }
                Spacer(Modifier.width(ClipTokens.SpacingMd))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (editing) "EDITING · ${kindLabel(clip.kind).uppercase()}" else kindLabel(clip.kind).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${relativeTime(clip.createdAt)} · ${clip.sourceLabel ?: clip.sourcePackage ?: "unknown app"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (clip.isPinned) IconPill(icon = "push_pin", text = "pinned")
            }

            Spacer(Modifier.height(ClipTokens.SpacingMd))

            if (editing) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(ClipTokens.RadiusCard))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(ClipTokens.RadiusCard))
                        .verticalScroll(bodyScroll)
                        .padding(ClipTokens.SpacingMd),
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = if (mono) ClipdeckFonts.Mono else null,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        "${draft.length} chars",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Mono,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = ClipTokens.SpacingSm),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (longBody) Modifier.weight(1f) else Modifier)
                        .verticalScroll(bodyScroll),
                ) {
                    Text(
                        clip.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = if (mono) ClipdeckFonts.Mono else null,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    if (content != clip.title) {
                        Spacer(Modifier.height(ClipTokens.SpacingLg))
                        SectionCard {
                            SelectionContainer {
                                Text(
                                    content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = if (mono) ClipdeckFonts.Mono else null,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(ClipTokens.SpacingSm))
                    SectionCard {
                        DetailStat("Characters", clip.displayChars.toString())
                        if (clip.sizeBytes > 0) {
                            DetailDivider()
                            DetailStat("Size", formatBytes(clip.sizeBytes))
                        }
                        DetailDivider()
                        DetailStat("Source", clip.sourceLabel ?: clip.sourcePackage ?: "unknown")
                        DetailDivider()
                        DetailStat("Captured", absoluteTime(clip.createdAt))
                    }
                }
            }

            Spacer(Modifier.height(ClipTokens.SpacingMd))

            if (editing) {
                Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                    SheetButton(
                        label = "Cancel",
                        modifier = Modifier.weight(1f),
                        filled = false,
                        onClick = { editing = false },
                    )
                    SheetButton(
                        label = "Save",
                        modifier = Modifier.weight(1f),
                        filled = true,
                        enabled = draft.isNotBlank() && draft != clipContent(clip),
                        onClick = { onSaveEdit(clip, draft) },
                    )
                }
            } else {
                SheetButton(
                    label = "Copy to clipboard",
                    icon = "content_copy",
                    modifier = Modifier.fillMaxWidth(),
                    filled = true,
                    onClick = { onCopy(clip) },
                )
                Spacer(Modifier.height(ClipTokens.SpacingSm))
                Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                    TonalAction(
                        icon = "edit",
                        label = "Edit",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            draft = clipContent(clip)
                            editing = true
                        },
                    )
                    TonalAction(
                        icon = "push_pin",
                        label = if (clip.isPinned) "Unpin" else "Pin",
                        fill = if (clip.isPinned) 1f else 0f,
                        modifier = Modifier.weight(1f),
                    ) { onPin(clip) }
                    TonalAction(icon = "ios_share", label = "Share", modifier = Modifier.weight(1f)) { onShare(clip) }
                    TonalAction(
                        icon = "delete",
                        label = "Delete",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    ) { onDelete(clip) }
                }
            }
        }
    }
}

@Composable
private fun SheetButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: String? = null,
    filled: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(ClipTokens.RadiusButton)
    val background = when {
        filled && enabled -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val ink = when {
        filled && enabled -> MaterialTheme.colorScheme.onPrimary
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(ClipTokens.TouchTargetMin + ClipTokens.SpacingXs)
            .raised(if (filled && enabled) ClipTokens.ElevationRaised else ClipTokens.ElevationNone, shape)
            .clip(shape)
            .background(background)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = ClipTokens.SpacingMd),
    ) {
        if (icon != null) {
            Symbol(icon, tint = ink, size = ClipTokens.SpacingLg)
            Spacer(Modifier.width(ClipTokens.SpacingSm))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = ink)
    }
}

@Composable
private fun TonalAction(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    fill: Float = 0f,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(ClipTokens.RadiusButton))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(vertical = ClipTokens.SpacingMd),
    ) {
        Symbol(icon, fill = fill, tint = tint, size = ClipTokens.SpacingLg)
        Spacer(Modifier.height(ClipTokens.SpacingXs))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}

@Composable
private fun DetailStat(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = ClipTokens.SpacingXs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = ClipdeckFonts.Mono,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

private fun clipContent(clip: Clip): String =
    clip.text ?: clip.html ?: clip.uri ?: clip.preview.ifBlank { clip.title }

private fun kindGlyph(kind: String): String = when (kind) {
    "link" -> "link"
    "image" -> "image"
    "code" -> "code"
    "file" -> "attach_file"
    else -> "description"
}

private fun kindLabel(kind: String): String = when (kind) {
    "link" -> "Link"
    "image" -> "Image"
    "code" -> "Code"
    "html" -> "HTML"
    "file" -> "File"
    "intent" -> "Intent"
    else -> "Text"
}

private fun relativeTime(createdAt: Long): String {
    val minutes = ((System.currentTimeMillis() - createdAt) / 60_000).coerceAtLeast(0)
    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        minutes < 24 * 60 -> "${minutes / 60}h ago"
        else -> "${minutes / (24 * 60)}d ago"
    }
}

private fun absoluteTime(createdAt: Long): String =
    DateTimeFormatter.ofPattern("d MMM, HH:mm")
        .format(Instant.ofEpochMilli(createdAt).atZone(ZoneId.systemDefault()))

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format("%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

private val LONG_CLIP = buildString {
    repeat(60) { append("Line ${it + 1}: the hook must never block system_server.\n") }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ClipDetailSheetLongTextPreview() {
    ClipdeckTheme(darkTheme = true) {
        Box(Modifier.background(MaterialTheme.colorScheme.surface)) {
            ClipDetailSheet(
                clip = Clip(
                    id = 3,
                    kind = "text",
                    title = "Line 1: the hook must never block system_server.",
                    preview = "",
                    text = LONG_CLIP,
                    createdAt = System.currentTimeMillis(),
                    sourceLabel = "Notes",
                    charCount = LONG_CLIP.length,
                ),
                onDismiss = {},
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ClipDetailSheetLinkPreview() {
    ClipdeckTheme(darkTheme = false) {
        Box(Modifier.background(MaterialTheme.colorScheme.surface)) {
            ClipDetailSheet(
                clip = Clip(
                    id = 1,
                    kind = "link",
                    title = "https://developer.android.com/studio/releases",
                    preview = "",
                    createdAt = System.currentTimeMillis(),
                    sourceLabel = "Chrome",
                    charCount = 48,
                    isPinned = true,
                ),
                onDismiss = {},
            )
        }
    }
}
