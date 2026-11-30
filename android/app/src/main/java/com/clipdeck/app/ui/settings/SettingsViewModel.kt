package com.clipdeck.app.ui.settings

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.clipdeck.app.data.ClipRepository
import com.clipdeck.app.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.launch

data class StatusRow(val label: String, val detail: String, val level: Level)
enum class Level { OK, WARN, BAD }

class SettingsViewModel(
    private val store: SettingsStore,
    private val repository: ClipRepository,
    private val context: Context,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        SettingsUiState(
            themeMode = runCatching { ThemeMode.valueOf(store.themeMode) }.getOrDefault(ThemeMode.SYSTEM),
            retentionPreset = store.retention,
            retentionDays = store.retentionDays,
            retentionCount = store.retentionCount,
            excludedPackages = store.excludedPackages,
            bubbleEnabled = store.bubbleEnabled,
            onboardingDone = store.onboardingDone,
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = _uiState.value.copy(status = detectStatus())
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        store.themeMode = mode.name
        _uiState.value = _uiState.value.copy(themeMode = mode)
    }

    fun setCaptureEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(captureEnabled = enabled)
    }

    fun setRetention(preset: SettingsStore.RetentionPreset) {
        store.retention = preset
        _uiState.value = _uiState.value.copy(retentionPreset = preset)
        viewModelScope.launch { repository.applyRetention(store.asRetention()) }
    }

    fun setRetentionValue(value: Int) {
        if (_uiState.value.retentionPreset == SettingsStore.RetentionPreset.MAX_AGE) store.retentionDays = value else store.retentionCount = value
        _uiState.value = _uiState.value.copy(retentionDays = store.retentionDays, retentionCount = store.retentionCount)
        viewModelScope.launch { repository.applyRetention(store.asRetention()) }
    }

    fun setExcludedPackages(packages: Set<String>) {
        store.excludedPackages = packages
        _uiState.value = _uiState.value.copy(excludedPackages = packages)
    }

    fun setBubbleEnabled(enabled: Boolean) {
        store.bubbleEnabled = enabled
        _uiState.value = _uiState.value.copy(bubbleEnabled = enabled)
    }

    fun finishOnboarding() {
        store.onboardingDone = true
        _uiState.value = _uiState.value.copy(onboardingDone = true)
    }

    private fun detectStatus(): List<StatusRow> {
        // Vector injects modules once, at system_server start. A build installed
        // after this boot is not in the running hook, so capture stays silent
        // until a restart - report that instead of a misleading all-green.
        val bootAt = System.currentTimeMillis() - SystemClock.elapsedRealtime()
        val installedAt = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        }.getOrDefault(0L)
        val hookLoaded = installedAt <= bootAt
        val hookRow = StatusRow(
            "Hook",
            if (hookLoaded) "loaded this boot" else "restart to load build",
            if (hookLoaded) Level.OK else Level.WARN,
        )

        val rootOk = shellOk("true")
        if (!rootOk) {
            // su can exist yet not be granted to this app; that hides Vector's
            // config from us, not the capture hook in system_server.
            return listOf(
                StatusRow("Root", "not granted to app", Level.WARN),
                StatusRow("Zygisk", "grant root to check", Level.WARN),
                StatusRow("Vector", "grant root to check", Level.WARN),
                StatusRow("Module + scope", "grant root to check", Level.WARN),
                hookRow,
            )
        }
        val vector = shellOk("test -d /data/adb/modules/zygisk_vector")
        val zygisk = vector || shellOk("test -d /data/adb/modules/zygisksu")
        val modules = shellOutput("/data/adb/lspd/cli --json modules ls").orEmpty()
        val moduleEnabled = modules.contains("com.clipdeck.app") && modules.contains("enabled")
        val scope = shellOutput("/data/adb/lspd/cli --json scope ls com.clipdeck.app").orEmpty()
        val systemScope = scope.contains("\"android\"") && scope.contains("1000")
        return listOf(
            StatusRow("Root", "available", Level.OK),
            StatusRow("Zygisk", if (zygisk) "enabled" else "missing", if (zygisk) Level.OK else Level.WARN),
            StatusRow("Vector", if (vector) "installed" else "missing", if (vector) Level.OK else Level.BAD),
            StatusRow("Module + scope", if (moduleEnabled && systemScope) "system" else "enable module + scope android/1000", if (moduleEnabled && systemScope) Level.OK else Level.WARN),
            hookRow,
        )
    }

    private fun shellOk(command: String): Boolean = runCatching {
        Runtime.getRuntime().exec(arrayOf("su", "-c", command)).waitFor() == 0
    }.getOrDefault(false)

    private fun shellOutput(command: String): String? = runCatching {
        Runtime.getRuntime().exec(arrayOf("su", "-c", command)).inputStream.bufferedReader().use { it.readText() }
    }.getOrNull()

    companion object {
        fun factory(store: SettingsStore, repository: ClipRepository, context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer { SettingsViewModel(store, repository, context.applicationContext) }
        }
    }
}
