package com.clipdeck.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.clipdeck.app.data.SettingsStore
import com.clipdeck.app.ui.components.Accordion
import com.clipdeck.app.ui.components.AccordionItem
import com.clipdeck.app.ui.components.ActionPill
import com.clipdeck.app.ui.components.ChoiceChip
import com.clipdeck.app.ui.components.Mark
import com.clipdeck.app.ui.components.SectionCard
import com.clipdeck.app.ui.components.SectionLabel
import com.clipdeck.app.ui.components.StatTile
import com.clipdeck.app.ui.components.SwapText
import com.clipdeck.app.ui.icons.Symbol
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckFonts
import com.clipdeck.app.ui.theme.ClipdeckTheme

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val captureEnabled: Boolean = true,
    val status: List<StatusRow> = emptyList(),
    val retentionPreset: SettingsStore.RetentionPreset = SettingsStore.RetentionPreset.FOREVER,
    val retentionDays: Int = 30,
    val retentionCount: Int = 1000,
    val excludedPackages: Set<String> = emptySet(),
    val bubbleEnabled: Boolean = false,
    val onboardingDone: Boolean = true,
    val clipCount: Int = 0,
    val storageBytes: Long = 0,
)

enum class ThemeMode { SYSTEM, DARK, LIGHT }

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    modifier: Modifier = Modifier,
    onThemeChange: (ThemeMode) -> Unit = {},
    onCaptureChange: (Boolean) -> Unit = {},
    onRetentionChange: (SettingsStore.RetentionPreset) -> Unit = {},
    onRetentionValue: (Int) -> Unit = {},
    onExcludedChange: (Set<String>) -> Unit = {},
    onBubbleToggle: (Boolean) -> Unit = {},
    onExport: () -> Unit = {},
    onImport: () -> Unit = {},
) {
    var exclusionInput by remember { mutableStateOf("") }
    val blockers = state.status.count { it.level == Level.BAD }
    val warnings = state.status.count { it.level == Level.WARN }
    val passing = state.status.count { it.level == Level.OK }
    val (statusLabel, statusColor) = when {
        state.status.isEmpty() -> "Checking" to MaterialTheme.colorScheme.onSurfaceVariant
        blockers > 0 -> "Setup needed" to MaterialTheme.colorScheme.error
        warnings > 0 -> "Needs attention" to MaterialTheme.colorScheme.tertiary
        else -> "Capture online" to MaterialTheme.colorScheme.primary
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = ClipTokens.SpacingLg, end = ClipTokens.SpacingLg, bottom = ClipTokens.SpacingXxl),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = ClipTokens.SpacingSm),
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
                        "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "capture · retention · backup",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = ClipdeckFonts.Nunito,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SectionLabel("Capture status", modifier = Modifier.padding(top = ClipTokens.SpacingSm))
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.size(ClipTokens.SpacingSm).background(statusColor, CircleShape))
                    Spacer(Modifier.width(ClipTokens.SpacingSm))
                    SwapText(
                        statusLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    SwapText(
                        "$passing/${state.status.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = ClipTokens.SpacingMd))
                Column(verticalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm)) {
                    state.status.forEach { row ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.size(ClipTokens.StatusDot).background(levelColor(row.level), CircleShape))
                            Spacer(Modifier.width(ClipTokens.SpacingSm))
                            Text(row.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            SwapText(
                                row.detail,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = ClipdeckFonts.Nunito),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    value = state.clipCount.toString(),
                    label = "clips stored",
                    caption = "local only",
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    value = formatBytes(state.storageBytes),
                    label = "on device",
                    caption = "database + files",
                    modifier = Modifier.weight(1f),
                )
            }

            // Switches stay one tap away; everything set-and-forget folds into the accordion.
            SectionLabel("Behaviour", modifier = Modifier.padding(top = ClipTokens.SpacingSm))
            SectionCard {
                SettingToggle(
                    title = "Capture",
                    detail = if (state.captureEnabled) "every app · event driven" else "paused · nothing is saved",
                    checked = state.captureEnabled,
                    onCheckedChange = onCaptureChange,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = ClipTokens.SpacingMd))
                SettingToggle(
                    title = "Floating bubble",
                    detail = if (state.bubbleEnabled) "right edge · 48 dp" else "off",
                    checked = state.bubbleEnabled,
                    onCheckedChange = onBubbleToggle,
                )
            }

            SectionLabel("Preferences", modifier = Modifier.padding(top = ClipTokens.SpacingSm))
            Accordion(
                items = listOf(
                    AccordionItem(
                        id = "theme",
                        title = "Theme",
                        trailing = state.themeMode.name.lowercase(),
                        leading = { PrefIcon("contrast") },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingXs)) {
                            ThemeMode.entries.forEach { mode ->
                                ChoiceChip(
                                    label = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                    selected = state.themeMode == mode,
                                ) { onThemeChange(mode) }
                            }
                        }
                    },
                    AccordionItem(
                        id = "retention",
                        title = "Retention",
                        trailing = when (state.retentionPreset) {
                            SettingsStore.RetentionPreset.FOREVER -> "forever"
                            SettingsStore.RetentionPreset.MAX_AGE -> "${state.retentionDays} days"
                            SettingsStore.RetentionPreset.MAX_COUNT -> "${state.retentionCount} clips"
                        },
                        leading = { PrefIcon("auto_delete") },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingXs)) {
                            SettingsStore.RetentionPreset.entries.forEach { preset ->
                                ChoiceChip(
                                    label = preset.name.replace('_', ' ').lowercase(),
                                    selected = state.retentionPreset == preset,
                                ) { onRetentionChange(preset) }
                            }
                        }
                        when (state.retentionPreset) {
                            SettingsStore.RetentionPreset.MAX_AGE -> NumberField("Days", state.retentionDays) { onRetentionValue((it.toIntOrNull() ?: 30).coerceAtLeast(1)) }
                            SettingsStore.RetentionPreset.MAX_COUNT -> NumberField("Clips", state.retentionCount) { onRetentionValue((it.toIntOrNull() ?: 1000).coerceAtLeast(0)) }
                            else -> Unit
                        }
                        Text(
                            "Pinned clips are never pruned.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = ClipTokens.SpacingSm),
                        )
                    },
                    AccordionItem(
                        id = "excluded",
                        title = "Excluded apps",
                        trailing = when (state.excludedPackages.size) {
                            0 -> "none"
                            1 -> "1 app"
                            else -> "${state.excludedPackages.size} apps"
                        },
                        leading = { PrefIcon("block") },
                    ) {
                        TextField(
                            value = exclusionInput,
                            onValueChange = { exclusionInput = it },
                            placeholder = { Text("com.package.name") },
                            singleLine = true,
                            shape = CircleShape,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(ClipTokens.SpacingSm))
                        ActionPill(
                            label = "Add package",
                            onClick = {
                                if (exclusionInput.isNotBlank()) onExcludedChange(state.excludedPackages + exclusionInput.trim())
                                exclusionInput = ""
                            },
                        )
                        state.excludedPackages.forEach { pkg ->
                            Row(modifier = Modifier.fillMaxWidth().padding(top = ClipTokens.SpacingSm)) {
                                Text(
                                    pkg,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = ClipdeckFonts.Nunito,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "Remove",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.clickable { onExcludedChange(state.excludedPackages - pkg) },
                                )
                            }
                        }
                    },
                    AccordionItem(
                        id = "backup",
                        title = "Backup",
                        trailing = "zip",
                        leading = { PrefIcon("archive") },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(ClipTokens.SpacingSm)) {
                            ActionPill(label = "Export", onClick = onExport)
                            ActionPill(label = "Import", onClick = onImport)
                        }
                        Spacer(Modifier.height(ClipTokens.SpacingSm))
                        Text(
                            "zip · clips + images · no network",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ClipdeckFonts.Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                ),
            )
        }
    }
}

@Composable
private fun PrefIcon(name: String) {
    Symbol(name, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = ClipTokens.IconRow)
}

@Composable
private fun levelColor(level: Level): Color = when (level) {
    Level.OK -> MaterialTheme.colorScheme.primary
    Level.WARN -> MaterialTheme.colorScheme.tertiary
    Level.BAD -> MaterialTheme.colorScheme.error
}

@Composable
private fun SettingToggle(
    title: String,
    detail: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            SwapText(
                detail,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = ClipdeckFonts.Nunito),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun NumberField(label: String, value: Int, onChange: (String) -> Unit) {
    var text by remember(value) { mutableStateOf(value.toString()) }
    TextField(
        value = text,
        onValueChange = { text = it; onChange(it) },
        label = { Text(label) },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth().padding(top = ClipTokens.SpacingSm),
    )
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L -> String.format("%.1f KB", bytes / 1024.0)
    else -> "$bytes B"
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun SettingsScreenPreview() {
    ClipdeckTheme(darkTheme = true) {
        SettingsScreen(
            SettingsUiState(
                status = listOf(
                    StatusRow("Root", "available", Level.OK),
                    StatusRow("Zygisk", "enabled", Level.OK),
                    StatusRow("Vector", "installed", Level.OK),
                    StatusRow("Module + scope", "system", Level.OK),
                    StatusRow("Hook", "loaded this boot", Level.OK),
                ),
                clipCount = 128,
                storageBytes = 2_400_000,
            ),
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun SettingsScreenLightPreview() {
    ClipdeckTheme(darkTheme = false) {
        SettingsScreen(
            SettingsUiState(
                status = listOf(
                    StatusRow("Root", "not available", Level.BAD),
                    StatusRow("Zygisk", "unknown", Level.WARN),
                    StatusRow("Vector", "unknown", Level.WARN),
                    StatusRow("Module + scope", "unknown", Level.WARN),
                    StatusRow("Hook", "unknown", Level.WARN),
                ),
                clipCount = 12,
                storageBytes = 48_000,
            ),
        )
    }
}
