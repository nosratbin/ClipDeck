package com.clipdeck.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// No hardcoded spacing in Compose. 8-point grid. docs/DESIGN.md.
object ClipTokens {
    val SpacingXs: Dp = 4.dp
    val SpacingSm: Dp = 8.dp
    val SpacingMd: Dp = 12.dp
    val SpacingLg: Dp = 16.dp
    val SpacingXl: Dp = 24.dp
    val SpacingXxl: Dp = 32.dp

    val RowMinHeight: Dp = 64.dp
    val RowHorizontalPadding: Dp = 16.dp
    val RowVerticalGap: Dp = 8.dp
    val TouchTargetMin: Dp = 48.dp

    val RadiusChip: Dp = 8.dp
    val RadiusRow: Dp = 12.dp
    val RadiusButton: Dp = 16.dp
    val RadiusCard: Dp = 20.dp
    val RadiusSheet: Dp = 28.dp
    val RadiusFull: Dp = 9999.dp

    val ElevationNone: Dp = 0.dp
    val ElevationRow: Dp = 1.dp
    val ElevationCard: Dp = 2.dp
    val ElevationRaised: Dp = 6.dp
    val ElevationBar: Dp = 10.dp

    val ChartHeight: Dp = 64.dp
    val ChartBarWidth: Dp = 20.dp
    val BottomBarHeight: Dp = 64.dp
    val QuickRowHeight: Dp = 56.dp
    val SheetPreviewMaxHeight: Dp = 200.dp
    val MarkWatermarkSize: Dp = 56.dp
    val StatusDot: Dp = 6.dp
    val IconRow: Dp = 20.dp
    val FocusRing: Dp = 2.dp

    // Motion. docs/DESIGN.md section 6.
    const val PressScale = 0.97f
    const val PressDurationMs = 160
    const val SwipeThreshold = 0.4f // fraction of row width
    const val SwipeFlingDpPerMs = 0.11f
    const val SwipeOverdrag = 0.3f // resistance past the threshold
}
