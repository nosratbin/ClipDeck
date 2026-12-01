package com.clipdeck.app

import android.Manifest
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.clipdeck.app.data.Clip
import com.clipdeck.app.ingest.LocalCapture
import com.clipdeck.app.ui.history.HistoryScreen
import com.clipdeck.app.ui.history.HistoryViewModel
import com.clipdeck.app.ui.icons.AnimatedEqualizerSymbol
import com.clipdeck.app.ui.icons.AnimatedSymbol
import com.clipdeck.app.ui.insights.InsightsScreen
import com.clipdeck.app.ui.insights.InsightsUiState
import com.clipdeck.app.ui.pinned.PinnedScreen
import com.clipdeck.app.ui.pinned.PinnedViewModel
import com.clipdeck.app.ui.quicksheet.QuickSheet
import com.clipdeck.app.ui.quicksheet.QuickSheetUiState
import com.clipdeck.app.ui.settings.SettingsScreen
import com.clipdeck.app.ui.settings.SettingsViewModel
import com.clipdeck.app.ui.settings.ThemeMode
import com.clipdeck.app.ui.theme.ClipTokens
import com.clipdeck.app.ui.theme.ClipdeckTheme
import com.clipdeck.app.ui.theme.accentContentColor
import com.clipdeck.app.ui.theme.raised
import com.clipdeck.app.util.ClipActions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        setContent { ClipdeckRoot() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) captureClipboard()
    }

    /**
     * Non-root capture: only a focused app may read the clipboard, so save it whenever
     * Clipdeck (app, QS tile, bubble) gains focus. Rooted phones already got it from the hook.
     */
    private fun captureClipboard() {
        val container = (application as ClipdeckApplication).container
        val clipboard = getSystemService(ClipboardManager::class.java) ?: return
        // The description is free to read; the content read triggers Android's paste toast.
        val stamp = clipboard.primaryClipDescription?.timestamp ?: return
        if (stamp <= container.settingsStore.lastLocalClipAt) return
        lifecycleScope.launch {
            // Give the hook a moment to deliver a fresh copy first.
            val wait = HOOK_GRACE_MS - (System.currentTimeMillis() - stamp)
            if (wait > 0) delay(wait)
            if (container.clipRepository.newestCreatedAt() >= stamp) {
                container.settingsStore.lastLocalClipAt = stamp
                return@launch
            }
            if (!hasWindowFocus()) return@launch
            val clip = runCatching { clipboard.primaryClip }.getOrNull() ?: return@launch
            container.settingsStore.lastLocalClipAt = stamp
            withContext(Dispatchers.IO) {
                runCatching {
                    LocalCapture.save(applicationContext, container.clipRepository, clip, sourcePackage = null, explicit = false)
                }
            }
        }
    }

    companion object {
        private const val HOOK_GRACE_MS = 1500L

        const val EXTRA_QUICK = "com.clipdeck.app.extra.QUICK"

        /** Debug builds only: seeds one 1200-line clip for long-content QA. */
        const val EXTRA_SEED_LONG = "com.clipdeck.app.extra.SEED_LONG"
    }
}

private enum class Tab(val label: String, val symbol: String?) {
    HISTORY("History", "schedule"),
    INSIGHTS("Insights", null),
    PINNED("Pinned", "push_pin"),
    SETTINGS("Settings", "settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClipdeckRoot() {
    val app = LocalContext.current.applicationContext as ClipdeckApplication
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val historyViewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.factory(app.container.clipRepository, app.container.clipDao.observePinnedCount(), app.container.clipDao.observeClips()),
    )
    val pinnedViewModel: PinnedViewModel = viewModel(factory = PinnedViewModel.factory(app.container.clipDao))
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(app.container.settingsStore, app.container.clipRepository, app),
    )

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val count = app.container.exporter.import(uri)
            Toast.makeText(context, "Imported $count clips", Toast.LENGTH_SHORT).show()
        }
    }
    var onboardingStep by remember { mutableStateOf(0) }
    var selectedTab by remember { mutableStateOf(Tab.HISTORY) }
    val activity = context as ComponentActivity
    var quickOpen by remember { mutableStateOf(activity.intent.getBooleanExtra(MainActivity.EXTRA_QUICK, false)) }
    LaunchedEffect(Unit) { activity.intent.removeExtra(MainActivity.EXTRA_QUICK) }
    // The bubble reuses the running activity (SINGLE_TOP): reopen the sheet from each new intent.
    DisposableEffect(activity) {
        val listener = androidx.core.util.Consumer<Intent> { intent ->
            if (intent.getBooleanExtra(MainActivity.EXTRA_QUICK, false)) quickOpen = true
        }
        activity.addOnNewIntentListener(listener)
        onDispose { activity.removeOnNewIntentListener(listener) }
    }
    LaunchedEffect(Unit) {
        val debuggable = (activity.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (debuggable && activity.intent.getBooleanExtra(MainActivity.EXTRA_SEED_LONG, false)) {
            activity.intent.removeExtra(MainActivity.EXTRA_SEED_LONG)
            val body = buildString {
                repeat(1200) { line ->
                    append("Line ${line + 1}: the hook must never block system_server. Payload 0123456789 abcdefghij.\n")
                }
            }
            app.container.clipRepository.ingest(
                kind = "text",
                title = body.lineSequence().first().take(120),
                preview = body.lineSequence().drop(1).first().take(120),
                fullText = body,
                sourcePackage = null,
                sourceLabel = "Seed",
            )
        }
    }
    val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()
    val searchResults by historyViewModel.searchResults.collectAsStateWithLifecycle()
    val pinnedState by pinnedViewModel.uiState.collectAsStateWithLifecycle()
    val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()

    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    fun pin(clip: Clip) {
        scope.launch { app.container.clipRepository.setPinned(clip.id, !clip.isPinned) }
    }

    suspend fun remove(clip: Clip): Boolean = try {
        app.container.clipRepository.delete(clip.id)
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    fun toggleBubble(enabled: Boolean) {
        if (enabled && !Settings.canDrawOverlays(context)) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }
            return
        }
        val intent = Intent(context, com.clipdeck.app.system.bubble.BubbleService::class.java).apply {
            action = if (enabled) null else com.clipdeck.app.system.bubble.BubbleService.ACTION_STOP
        }
        val started = runCatching {
            if (enabled) context.startForegroundService(intent) else context.startService(intent)
            true
        }.getOrDefault(false)
        if (started || !enabled) settingsViewModel.setBubbleEnabled(enabled)
        else Toast.makeText(context, "Bubble could not start", Toast.LENGTH_SHORT).show()
    }

    ClipdeckTheme(darkTheme = darkTheme) {
        if (!settings.onboardingDone) {
            com.clipdeck.app.ui.onboarding.OnboardingScreen(
                state = com.clipdeck.app.ui.onboarding.OnboardingUiState(onboardingStep),
                onNext = {
                    if (onboardingStep < 2) onboardingStep += 1 else settingsViewModel.finishOnboarding()
                },
                onRequestNotifications = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
                    }
                },
            )
            return@ClipdeckTheme
        }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = ClipTokens.SpacingLg, vertical = ClipTokens.SpacingSm),
                ) {
                    Surface(
                        shape = RoundedCornerShape(ClipTokens.RadiusSheet),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(ClipTokens.BottomBarHeight)
                            .raised(ClipTokens.ElevationBar, RoundedCornerShape(ClipTokens.RadiusSheet)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Tab.entries.forEach { tab ->
                                val active = selectedTab == tab
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        // No ripple box: the icon FILL + colour change is the feedback (DESIGN.md §8).
                                        .selectable(
                                            selected = active,
                                            interactionSource = null,
                                            indication = null,
                                            role = Role.Tab,
                                            onClick = { selectedTab = tab },
                                        ),
                                ) {
                                    val iconTint = accentContentColor()
                                    val inactiveIconTint = MaterialTheme.colorScheme.onSurfaceVariant
                                    val symbol = tab.symbol
                                    if (symbol == null) {
                                        AnimatedEqualizerSymbol(
                                            active = active,
                                            size = ClipTokens.SpacingXl,
                                            activeTint = iconTint,
                                            inactiveTint = inactiveIconTint,
                                        )
                                    } else {
                                        AnimatedSymbol(
                                            name = symbol,
                                            active = active,
                                            size = ClipTokens.SpacingXl,
                                            activeTint = iconTint,
                                            inactiveTint = inactiveIconTint,
                                        )
                                    }
                                    Text(
                                        tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) accentContentColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            val contentModifier = Modifier.padding(innerPadding)
            when (selectedTab) {
                Tab.HISTORY -> HistoryScreen(
                    state = historyState,
                    searchResults = searchResults,
                    modifier = contentModifier,
                    onQueryChange = historyViewModel::setQuery,
                    onCopy = { clip, quiet -> ClipActions.copy(context, clip, quiet = quiet) },
                    onShare = { ClipActions.share(context, it) },
                    onPin = ::pin,
                    onDelete = ::remove,
                    onEdit = { clip, text -> app.container.clipRepository.updateText(clip.id, text) },
                )
                Tab.INSIGHTS -> InsightsScreen(
                    state = InsightsUiState(
                        clips = historyState.clips,
                        pinnedCount = historyState.pinnedCount,
                    ),
                    modifier = contentModifier,
                )
                Tab.PINNED -> PinnedScreen(
                    state = pinnedState,
                    modifier = contentModifier,
                    onCopy = { ClipActions.copy(context, it) },
                    onUnpin = ::pin,
                    onBrowse = { selectedTab = Tab.HISTORY },
                )
                Tab.SETTINGS -> SettingsScreen(
                    state = settings.copy(
                        clipCount = historyState.clips.size,
                        storageBytes = historyState.clips.sumOf { it.approxBytes },
                    ),
                    modifier = contentModifier,
                    onThemeChange = settingsViewModel::setThemeMode,
                    onCaptureChange = settingsViewModel::setCaptureEnabled,
                    onRetentionChange = settingsViewModel::setRetention,
                    onRetentionValue = settingsViewModel::setRetentionValue,
                    onExcludedChange = settingsViewModel::setExcludedPackages,
                    onBubbleToggle = ::toggleBubble,
                    onExport = {
                        scope.launch {
                            val file = app.container.exporter.export(historyState.clips)
                            Toast.makeText(context, "Exported ${file.name}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onImport = { importLauncher.launch(arrayOf("application/zip", "*/*")) },
                )
            }
        }
        if (quickOpen) {
            ModalBottomSheet(
                sheetState = rememberModalBottomSheetState(),
                onDismissRequest = { quickOpen = false },
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                QuickSheet(
                    state = QuickSheetUiState(historyState.clips),
                    onCopy = { clip ->
                        quickOpen = false
                        // Opened from the bubble over another app: hand focus back, then paste there.
                        if (ClipActions.copy(context, clip, quiet = true)) {
                            activity.moveTaskToBack(true)
                            ClipActions.pasteIntoPreviousApp(context)
                        }
                    },
                )
            }
        }
    }
}
