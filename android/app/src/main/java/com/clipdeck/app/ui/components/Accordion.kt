package com.clipdeck.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.raised

/** One row of an [Accordion]. [trailing] is a short meta summary that rolls when it changes. */
class AccordionItem(
    val id: String,
    val title: String,
    val trailing: String? = null,
    val leading: (@Composable () -> Unit)? = null,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * A stack of rows that read as one card. Opening a row lifts it out of the
 * stack: it gains its own rounded corners and a gap above and below, while its
 * neighbours round off where they were joined. Height, gap, corners and the
 * chevron all move on the theme's expressive spatial spring, so the rows below
 * ride the same curve. One row open at a time. docs/DESIGN.md section 7, Accordion.
 */
@Composable
fun Accordion(items: List<AccordionItem>, modifier: Modifier = Modifier) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val openIndex = items.indexOfFirst { it.id == openId }
    Column(modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val open = index == openIndex
            val previousOpen = openIndex != -1 && openIndex == index - 1
            val nextOpen = openIndex != -1 && openIndex == index + 1
            AccordionRow(
                item = item,
                open = open,
                startsGroup = open || index == 0 || previousOpen,
                endsGroup = open || index == items.lastIndex || nextOpen,
                separated = index > 0 && (open || previousOpen),
                onToggle = { openId = if (open) null else item.id },
            )
        }
    }
}

@Composable
private fun AccordionRow(
    item: AccordionItem,
    open: Boolean,
    startsGroup: Boolean,
    endsGroup: Boolean,
    separated: Boolean,
    onToggle: () -> Unit,
) {
    val spatialDp = MaterialTheme.motionScheme.defaultSpatialSpec<Dp>()
    // A spring can overshoot below zero; padding and corner sizes must not.
    val gap by animateDpAsState(if (separated) ClipTokens.SpacingMd else 0.dp, spatialDp, label = "accordion-gap")
    val top by animateDpAsState(if (startsGroup) ClipTokens.RadiusCard else 0.dp, spatialDp, label = "accordion-top")
    val bottom by animateDpAsState(if (endsGroup) ClipTokens.RadiusCard else 0.dp, spatialDp, label = "accordion-bottom")
    val chevron by animateFloatAsState(
        if (open) 180f else 0f,
        MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "accordion-chevron",
    )
    val shape = RoundedCornerShape(
        topStart = top.coerceAtLeast(0.dp),
        topEnd = top.coerceAtLeast(0.dp),
        bottomEnd = bottom.coerceAtLeast(0.dp),
        bottomStart = bottom.coerceAtLeast(0.dp),
    )
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .padding(top = gap.coerceAtLeast(0.dp))
            .fillMaxWidth()
            .raised(ClipTokens.ElevationCard, shape)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant, shape),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ClipTokens.TouchTargetMin + ClipTokens.SpacingSm)
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClickLabel = if (open) "Collapse" else "Expand",
                    onClick = onToggle,
                )
                .semantics { stateDescription = if (open) "Expanded" else "Collapsed" }
                .padding(horizontal = ClipTokens.SpacingLg),
        ) {
            item.leading?.let {
                it()
                Spacer(Modifier.width(ClipTokens.SpacingMd))
            }
            Text(
                item.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            item.trailing?.let {
                Spacer(Modifier.width(ClipTokens.SpacingSm))
                SwapText(
                    it,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(ClipTokens.SpacingSm))
            Symbol(
                "expand_more",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                size = ClipTokens.IconRow,
                modifier = Modifier.graphicsLayer { rotationZ = chevron },
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>(), expandFrom = Alignment.Top) +
                fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
            exit = shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>(), shrinkTowards = Alignment.Top) +
                fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = ClipTokens.SpacingLg, end = ClipTokens.SpacingLg, bottom = ClipTokens.SpacingLg),
                content = item.content,
            )
        }
    }
}
