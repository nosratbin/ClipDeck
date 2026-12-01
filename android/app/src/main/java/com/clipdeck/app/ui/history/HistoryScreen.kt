package com.clipdeck.app.ui.history

import android.os.SystemClock
import androidx.compose.animation.core.animate
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ui.components.ActionPill
import com.clipdeck.app.ui.components.ChoiceChip
import com.clipdeck.app.ui.components.ClipImage
import com.clipdeck.app.ui.components.Mark
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.components.SectionLabel
import com.clipdeck.app.ui.components.SwapText
import com.clipdeck.app.ui.components.pressScale
import com.clipdeck.app.ui.icons.AnimatedSymbol
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.insights.dayLabel
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.accentContentColor
import com.clipdeck.app.ui.theme.raised
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    // quiet = the caller shows its own "Copied" state (the detail sheet button), so skip the toast.
    onCopy: (clip: Clip, quiet: Boolean) -> Boolean = { _, _ -> true },
    onShare: (Clip) -> Unit = {},
    onPin: (Clip) -> Unit = {},
    onDelete: suspend (Clip) -> Boolean = { true },
    onEdit: suspend (Clip, String) -> Boolean = { _, _ -> true },
) {
    var query by remember { mutableStateOf("") }
    var activeChip by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Clip?>(null) }
    var searchFocused by remember { mutableStateOf(false) }
    val searching = query.isNotBlank()
    val all = if (searching) searchResults else state.clips
    val filtered = all.filter { clip -> CHIPS[activeChip].kind == null || clip.kind == CHIPS[activeChip].kind }
    val groups = filtered.groupBy { dayLabel(it.createdAt) }

    // Multi-select: long-press a row to start, tap rows to toggle. Ids of clips that vanish drop out.
    var picked by remember { mutableStateOf(emptySet<Long>()) }
    val liveIds = state.clips.mapTo(HashSet()) { it.id }
    val selection = picked intersect liveIds
    val selecting = selection.isNotEmpty()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var deleteArmed by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    LaunchedEffect(deleteArmed) {
        if (deleteArmed) {
            delay(3000)
            deleteArmed = false
        }
    }
    LaunchedEffect(selection) { deleteArmed = false }
    BackHandler(enabled = selecting) { picked = emptySet() }
    fun toggle(clip: Clip) {
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        picked = if (clip.id in selection) selection - clip.id else selection + clip.id
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = ClipTokens.SpacingLg, end = ClipTokens.SpacingLg, bottom = ClipTokens.SpacingXxl),
            verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (selecting) item(key = "selection-bar") {
                val visibleIds = filtered.map { it.id }
                val allPicked = visibleIds.isNotEmpty() && selection.containsAll(visibleIds)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ClipTokens.SpacingSm)
                        .heightIn(min = ClipTokens.SpacingXxl + ClipTokens.SpacingSm),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(ClipTokens.TouchTargetMin)
                            .clip(CircleShape)
                            .clickable(onClickLabel = "Clear selection") { picked = emptySet() },
                    ) {
                        Symbol("close", tint = MaterialTheme.colorScheme.onSurface, size = ClipTokens.IconRow)
                    }
                    SwapText(
                        "${selection.size} selected",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    ActionPill(label = if (allPicked) "None" else "All") {
                        picked = if (allPicked) selection - visibleIds.toSet() else selection + visibleIds
                    }
                    // Two taps, like the detail sheet: the first arms it, and it disarms after 3 s.
                    ActionPill(
                        label = when {
                            deleting -> "Deleting"
                            deleteArmed -> "Confirm"
                            selection.size == state.clips.size -> "Delete all"
                            else -> "Delete"
                        },
                        ink = MaterialTheme.colorScheme.error,
                    ) {
                        if (deleting) return@ActionPill
                        if (!deleteArmed) {
                            deleteArmed = true
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        } else {
                            deleteArmed = false
                            deleting = true
                            val doomed = state.clips.filter { it.id in selection }
                            scope.launch {
                                val failed = doomed.count { !onDelete(it) }
                                deleting = false
                                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                                picked = if (failed == 0) emptySet() else picked
                            }
                        }
                    }
                }
            } else item(key = "title") {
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
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        SwapText(
                            "${state.clips.size} clips · ${state.pinnedCount} pinned",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                val searchShape = CircleShape
                TextField(
                    value = query,
                    onValueChange = { query = it; onQueryChange(it) },
                    placeholder = { Text("Search ${state.clips.size} clips") },
                    leadingIcon = { Symbol("search", tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.IconRow) },
                    singleLine = true,
                    shape = searchShape,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = ClipTokens.SpacingMd)
                        .onFocusChanged { searchFocused = it.isFocused }
                        .border(
                            if (searchFocused) ClipTokens.FocusRing else Dp.Hairline,
                            if (searchFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            searchShape,
                        ),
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

            if (searching) {
                item { SectionLabel(text = "Results", trailing = "${filtered.size} found") }
            }

            groups.forEach { (label, clips) ->
                item(key = "group-$label") {
                    SectionLabel(
                        text = label,
                        trailing = clips.size.toString(),
                        modifier = Modifier.animateItem().padding(top = ClipTokens.SpacingSm, bottom = ClipTokens.SpacingXs),
                    )
                }
                items(clips, key = { it.id }) { clip ->
                    ClipRow(
                        clip,
                        modifier = Modifier.animateItem(),
                        selecting = selecting,
                        checked = clip.id in selection,
                        onClick = { if (selecting) toggle(clip) else selected = clip },
                        onLongClick = { toggle(clip) },
                        onCopy = { onCopy(it, false) },
                        onPin = { onPin(it) },
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    SectionCard(modifier = Modifier.padding(top = ClipTokens.SpacingSm)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(vertical = ClipTokens.SpacingXl),
                        ) {
                            Mark(size = ClipTokens.MarkWatermarkSize, modifier = Modifier.alpha(0.12f))
                            Spacer(Modifier.height(ClipTokens.SpacingMd))
                            Text(
                                when {
                                    state.isLoading -> "Loading clips"
                                    searching -> "No clips match \"$query\""
                                    activeChip != 0 -> "No ${CHIPS[activeChip].label.lowercase()} clips yet"
                                    else -> "Nothing captured yet"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            if (!state.isLoading && !searching && activeChip == 0) {
                                Spacer(Modifier.height(ClipTokens.SpacingXs))
                                Text(
                                    "Copy anything, in any app. It lands here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            if (searching || activeChip != 0) {
                                Spacer(Modifier.height(ClipTokens.SpacingLg))
                                ActionPill(label = if (searching) "Clear search" else "Show all") {
                                    if (searching) { query = ""; onQueryChange("") } else activeChip = 0
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Follow the live row, so Pin/Unpin and Copied swap in place inside the open sheet.
    selected?.let { picked -> state.clips.find { it.id == picked.id } ?: picked }?.let { clip ->
        ClipDetailSheet(
            clip = clip,
            onDismiss = { selected = null },
            onCopy = { onCopy(it, true) },
            onPin = { onPin(it) },
            onShare = onShare,
            onDelete = onDelete,
            onSaveEdit = onEdit,
        )
    }
}

/**
 * Swipe right copies, swipe left pins / unpins. The card tracks the finger,
 * arms at 40 % of its width (or a quick flick), ticks once on arming, then
 * springs home. docs/DESIGN.md sections 6 and 7.
 */
@Composable
private fun ClipRow(
    clip: Clip,
    modifier: Modifier = Modifier,
    selecting: Boolean = false,
    checked: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onCopy: (Clip) -> Unit,
    onPin: (Clip) -> Unit,
) {
    // The gesture block outlives recompositions; read the latest clip, not the first one.
    val currentClip by rememberUpdatedState(clip)
    val currentCopy by rememberUpdatedState(onCopy)
    val currentPin by rememberUpdatedState(onPin)

    var dragX by remember { mutableFloatStateOf(0f) }
    var armed by remember { mutableStateOf(false) }
    val direction by remember { derivedStateOf { sign(dragX) } }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val settleSpec = remember { MotionScheme.standard().fastSpatialSpec<Float>() } // list rows: standard, no bounce

    val interaction = remember { MutableInteractionSource() }

    val shape = RoundedCornerShape(ClipTokens.RadiusRow)
    val pinLabel = if (clip.isPinned) "Unpin" else "Pin"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                if (selecting) {
                    stateDescription = if (checked) "Selected" else "Not selected"
                } else {
                    customActions = listOf(
                        CustomAccessibilityAction("Copy") { currentCopy(currentClip); true },
                        CustomAccessibilityAction(pinLabel) { currentPin(currentClip); true },
                    )
                }
            }
            // No swiping while selecting: a stray drag must not copy or pin.
            .pointerInput(selecting) {
                if (selecting) return@pointerInput
                var settle: Job? = null
                var startedAt = 0L
                fun release(commit: Boolean) {
                    if (commit) {
                        if (dragX > 0) currentCopy(currentClip) else currentPin(currentClip)
                    }
                    armed = false
                    val from = dragX
                    settle = scope.launch { animate(from, 0f, animationSpec = settleSpec) { value, _ -> dragX = value } }
                }
                detectHorizontalDragGestures(
                    onDragStart = {
                        settle?.cancel()
                        startedAt = SystemClock.uptimeMillis()
                    },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        val threshold = size.width * ClipTokens.SwipeThreshold
                        dragX += if (abs(dragX) >= threshold && sign(amount) == sign(dragX)) amount * ClipTokens.SwipeOverdrag else amount
                        val nowArmed = abs(dragX) >= threshold
                        if (nowArmed && !armed) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        armed = nowArmed
                    },
                    onDragEnd = {
                        // Average speed over the gesture, in dp/ms, like the web spec this number comes from.
                        val elapsed = (SystemClock.uptimeMillis() - startedAt).coerceAtLeast(1L)
                        val speed = abs(dragX) / density / elapsed
                        val flung = speed > ClipTokens.SwipeFlingDpPerMs && abs(dragX) >= ClipTokens.SpacingXxl.toPx()
                        release(commit = armed || flung)
                    },
                    onDragCancel = { release(commit = false) },
                )
            },
    ) {
        if (direction != 0f) {
            SwipeReveal(
                copy = direction > 0f,
                pinLabel = pinLabel,
                armed = armed,
                shape = shape,
                modifier = Modifier.matchParentSize(),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ClipTokens.RowMinHeight)
                .graphicsLayer { translationX = dragX }
                .pressScale(interaction)
                .raised(ClipTokens.ElevationRow, shape)
                .clip(shape)
                .background(if (checked) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow)
                .border(
                    if (checked) ClipTokens.FocusRing else Dp.Hairline,
                    if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape,
                )
                .combinedClickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onLongClickLabel = if (selecting) null else "Select",
                    onLongClick = onLongClick,
                    onClick = onClick,
                )
                .padding(horizontal = ClipTokens.SpacingLg, vertical = ClipTokens.SpacingMd),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(ClipTokens.SpacingXxl + ClipTokens.SpacingXs)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(ClipTokens.RadiusChip)),
            ) {
                val thumb = clip.thumbPath
                if (selecting) {
                    Symbol(
                        if (checked) "check_circle" else "radio_button_unchecked",
                        fill = if (checked) 1f else 0f,
                        tint = if (checked) accentContentColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                        size = ClipTokens.IconRow,
                    )
                } else if (thumb != null) {
                    ClipImage(
                        thumb,
                        contentDescription = null,
                        maxPx = 256,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().clip(RoundedCornerShape(ClipTokens.RadiusChip)),
                    )
                } else {
                    Symbol(glyphFor(clip.kind), tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.IconRow)
                }
            }
            Spacer(Modifier.width(ClipTokens.SpacingMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    clip.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = if (clip.kind == "link" || clip.kind == "code") ClipdeckFonts.Nunito else ClipdeckFonts.Sans,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (clip.preview.isNotBlank() && clip.preview != clip.title) {
                    Text(clip.preview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(ClipTokens.SpacingXs))
                Text(
                    listOfNotNull(
                        clip.sourceLabel ?: clip.sourcePackage,
                        relativeTime(clip.createdAt),
                        if (clip.kind == "image") null else "${clip.displayChars} chars",
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = ClipdeckFonts.Nunito,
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
}

/** The bed under a swiped row: tonal until armed, then the glyph fills and takes the accent. */
@Composable
private fun SwipeReveal(
    copy: Boolean,
    pinLabel: String,
    armed: Boolean,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
) {
    val ink = if (armed) accentContentColor() else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (copy) Arrangement.Start else Arrangement.End,
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = ClipTokens.SpacingXl),
    ) {
        if (!copy) {
            Text(pinLabel, style = MaterialTheme.typography.labelLarge, color = ink)
            Spacer(Modifier.width(ClipTokens.SpacingSm))
        }
        AnimatedSymbol(
            name = if (copy) "content_copy" else "push_pin",
            active = armed,
            size = ClipTokens.IconRow,
            activeTint = accentContentColor(),
            inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (copy) {
            Spacer(Modifier.width(ClipTokens.SpacingSm))
            Text("Copy", style = MaterialTheme.typography.labelLarge, color = ink)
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
