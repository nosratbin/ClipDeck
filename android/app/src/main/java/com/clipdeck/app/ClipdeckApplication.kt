package com.clipdeck.app

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ClipdeckApplication : Application() {
    // Lazy, not set in onCreate: when a copy cold-starts the process, IngestProvider.call
    // can arrive on a binder thread before Application.onCreate has run.
    val container: AppContainer by lazy { AppContainer(this) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch { container.clipRepository.applyRetention(container.settingsStore.asRetention()) }
    }
}
