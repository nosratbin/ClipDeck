package com.clipdeck.app.ui.history

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.ClipImage
import com.clipdeck.app.ui.components.IconPill
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.components.SwapIcon
import com.clipdeck.app.ui.components.SwapText
import com.clipdeck.app.ui.components.pressScale
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.raised
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    onCopy: (Clip) -> Boolean = { true },
    onPin: (Clip) -> Unit = {},
    onShare: (Clip) -> Unit = {},
    onDelete: suspend (Clip) -> Boolean = { true },
    onSaveEdit: suspend (Clip, String) -> Boolean = { _, _ -> true },
) {
    var editing by remember(clip.id) { mutableStateOf(false) }
    var draft by remember(clip.id) { mutableStateOf("") }
    var copyState by remember(clip.id) { mutableStateOf(ButtonState.Idle) }
    var saveState by remember(clip.id) { mutableStateOf(ButtonState.Idle) }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var deleteState by remember(clip.id) { mutableStateOf(ButtonState.Idle) }
    // Delete takes two taps: the first arms it ("Confirm"), and it disarms on its own after 3 s.
    var deleteArmed by remember(clip.id) { mutableStateOf(false) }
    LaunchedEffect(deleteArmed) {
        if (deleteArmed) {
            delay(3000)
            deleteArmed = false
        }
    }
    LaunchedEffect(deleteState) {
        if (deleteState == ButtonState.Error) {
            delay(1200)
            deleteState = ButtonState.Idle
        }
    }
    // "Copied" / "Copy failed" holds for 1.2 s, then rolls back. docs/DESIGN.md section 6.
    LaunchedEffect(copyState) {
        if (copyState != ButtonState.Idle) {
            delay(1200)
            copyState = ButtonState.Idle
        }
    }
    // A fresh scroll position per clip, so a long clip never opens mid-content.
    val bodyScroll = remember(clip.id) { ScrollState(0) }
    val useNunito = clip.kind == "link" || clip.kind == "code"
    val content = clipContent(clip)
    // Only long clips, images (or the editor) need the full-height scroll region,
    // so the action bar stays on screen under a tall screenshot.
    val longBody = clip.imagePath != null || content.length > 600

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
                    SwapText(
                        if (editing) "EDITING · ${kindLabel(clip.kind).uppercase()}" else kindLabel(clip.kind).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${relativeTime(clip.createdAt)} · ${clip.sourceLabel ?: clip.sourcePackage ?: "unknown app"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Nunito,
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
                            fontFamily = if (useNunito) ClipdeckFonts.Nunito else null,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        "${draft.length} chars",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Nunito,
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
                        fontFamily = if (useNunito) ClipdeckFonts.Nunito else null,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    val image = clip.imagePath
                    if (image != null) {
                        Spacer(Modifier.height(ClipTokens.SpacingLg))
                        ClipImage(
                            image,
                            contentDescription = clip.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(ClipTokens.RadiusCard))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                        )
                    } else if (content != clip.title) {
                        Spacer(Modifier.height(ClipTokens.SpacingLg))
                        SectionCard {
                            SelectionContainer {
                                Text(
                                    content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = if (useNunito) ClipdeckFonts.Nunito else null,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(ClipTokens.SpacingSm))
                    SectionCard {
                        if (image == null) {
                            DetailStat("Characters", clip.displayChars.toString())
                            if (clip.sizeBytes > 0) DetailDivider()
                        }
                        if (clip.sizeBytes > 0) DetailStat("Size", formatBytes(clip.sizeBytes))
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
                        enabled = saveState != ButtonState.Loading,
                        onClick = { editing = false },
                    )
                    SheetButton(
                        label = "Save",
                        state = saveState,
                        loadingText = "Saving",
                        successText = "Saved",
                        modifier = Modifier.weight(1f),
                        filled = true,
                        // Stays live while it reports a result: the saved text equals the draft by then.
                        enabled = saveState != ButtonState.Idle || (draft.isNotBlank() && draft != clipContent(clip)),
                        onClick = {
                            scope.launch {
                                // The spinner only shows if the write is slow; a fast save goes straight to "Saved".
                                val slow = launch {
                                    delay(150)
                                    saveState = ButtonState.Loading
                                }
                                val saved = onSaveEdit(clip, draft)
                                slow.cancel()
                                saveState = if (saved) ButtonState.Success else ButtonState.Error
                                haptics.performHapticFeedback(if (saved) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                                if (saved) {
                                    delay(900)
                                    editing = false
                                    saveState = ButtonState.Idle
                                }
                            }
                        },
                    )
                }
            } else {
                SheetButton(
                    label = "Copy to clipboard",
                    icon = "content_copy",
                    state = copyState,
                    successText = "Copied",
                    errorText = "Copy failed",
                    modifier = Modifier.fillMaxWidth(),
                    filled = true,
                    onClick = {
                        val ok = onCopy(clip)
                        haptics.performHapticFeedback(if (ok) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
                        copyState = if (ok) ButtonState.Success else ButtonState.Error
                    },
                )
                Spacer(Modifier.height(ClipTokens.SpacingSm))
                Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                    // An image has no text to edit.
                    if (clip.imagePath == null) {
                        TonalAction(
                            icon = "edit",
                            label = "Edit",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                draft = clipContent(clip)
                                editing = true
                            },
                        )
                    }
                    TonalAction(
                        icon = "push_pin",
                        label = if (clip.isPinned) "Unpin" else "Pin",
                        fill = if (clip.isPinned) 1f else 0f,
                        modifier = Modifier.weight(1f),
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onPin(clip)
                    }
                    TonalAction(icon = "ios_share", label = "Share", modifier = Modifier.weight(1f)) { onShare(clip) }
                    TonalAction(
                        icon = when {
                            deleteState == ButtonState.Success -> "check"
                            deleteState == ButtonState.Error -> "close"
                            deleteArmed -> "delete_forever"
                            else -> "delete"
                        },
                        label = when {
                            deleteState == ButtonState.Loading -> "Deleting"
                            deleteState == ButtonState.Success -> "Deleted"
                            deleteState == ButtonState.Error -> "Failed"
                            deleteArmed -> "Confirm"
                            else -> "Delete"
                        },
                        fill = if (deleteArmed) 1f else 0f,
                        loading = deleteState == ButtonState.Loading,
                        enabled = deleteState == ButtonState.Idle,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    ) {
                        if (!deleteArmed) {
                            deleteArmed = true
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        } else {
                            deleteArmed = false
                            scope.launch {
                                val slow = launch {
                                    delay(150)
                                    deleteState = ButtonState.Loading
                                }
                                val deleted = onDelete(clip)
                                slow.cancel()
                                deleteState = if (deleted) ButtonState.Success else ButtonState.Error
                                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                                if (deleted) {
                                    delay(700)
                                    onDismiss()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class ButtonState { Idle, Loading, Success, Error }

private const val PROGRESS = "progress"

/**
 * Sheet action that reports its result in place: a leading slot swaps between
 * the idle icon, a spinner, a check and a cross, and the label rolls letter by
 * letter. Error turns tonal with error ink, like Delete. Loading disables it.
 */
@Composable
private fun SheetButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: String? = null,
    filled: Boolean,
    enabled: Boolean = true,
    state: ButtonState = ButtonState.Idle,
    loadingText: String = "Working",
    successText: String = "Done",
    errorText: String = "Try again",
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(ClipTokens.RadiusButton)
    val interaction = remember { MutableInteractionSource() }
    val interactive = enabled && state != ButtonState.Loading
    val accentFill = filled && (enabled || state != ButtonState.Idle) && state != ButtonState.Error
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val background by animateColorAsState(
        if (accentFill) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "button-fill",
    )
    val ink by animateColorAsState(
        when {
            state == ButtonState.Error -> MaterialTheme.colorScheme.error
            accentFill -> MaterialTheme.colorScheme.onPrimary
            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
            else -> MaterialTheme.colorScheme.onSurface
        },
        MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "button-ink",
    )
    val text = when (state) {
        ButtonState.Idle -> label
        ButtonState.Loading -> loadingText
        ButtonState.Success -> successText
        ButtonState.Error -> errorText
    }
    val glyph = when (state) {
        ButtonState.Idle -> icon
        ButtonState.Loading -> PROGRESS
        ButtonState.Success -> "check"
        ButtonState.Error -> "close"
    }
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(ClipTokens.TouchTargetMin + ClipTokens.SpacingXs)
            .pressScale(interaction)
            .raised(if (accentFill) ClipTokens.ElevationRaised else ClipTokens.ElevationNone, shape)
            .clip(shape)
            .background(background)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = interactive, onClick = onClick)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = ClipTokens.SpacingMd),
    ) {
        // The slot grows from and collapses to zero width, so the row never jumps.
        AnimatedContent(
            targetState = glyph,
            transitionSpec = {
                (fadeIn(effects) + scaleIn(initialScale = 0.7f)) togetherWith
                    (fadeOut(effects) + scaleOut(targetScale = 0.7f)) using
                    SizeTransform(clip = false)
            },
            contentAlignment = Alignment.CenterStart,
            label = "button-glyph",
        ) { current ->
            if (current != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (current == PROGRESS) {
                        CircularProgressIndicator(color = ink, strokeWidth = ClipTokens.FocusRing, modifier = Modifier.size(ClipTokens.SpacingLg))
                    } else {
                        Symbol(current, tint = ink, size = ClipTokens.SpacingLg)
                    }
                    Spacer(Modifier.width(ClipTokens.SpacingSm))
                }
            }
        }
        SwapText(text, style = MaterialTheme.typography.labelLarge, color = ink)
    }
}

@Composable
private fun TonalAction(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    fill: Float = 0f,
    loading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .pressScale(interaction)
            .clip(RoundedCornerShape(ClipTokens.RadiusButton))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, onClick = onClick)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(vertical = ClipTokens.SpacingMd),
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { (fadeIn(effects) + scaleIn(initialScale = 0.7f)) togetherWith (fadeOut(effects) + scaleOut(targetScale = 0.7f)) },
            contentAlignment = Alignment.Center,
            label = "tonal-glyph",
        ) { busy ->
            if (busy) {
                CircularProgressIndicator(color = tint, strokeWidth = ClipTokens.FocusRing, modifier = Modifier.size(ClipTokens.SpacingLg))
            } else {
                SwapIcon(icon, fill = fill, tint = tint, size = ClipTokens.SpacingLg)
            }
        }
        Spacer(Modifier.height(ClipTokens.SpacingXs))
        SwapText(label, style = MaterialTheme.typography.labelSmall, color = tint)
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
            fontFamily = ClipdeckFonts.Nunito,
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

internal fun relativeTime(createdAt: Long): String {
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
