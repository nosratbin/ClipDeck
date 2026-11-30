package com.clipdeck.app

import android.content.Context
import com.clipdeck.app.data.ClipDao
import com.clipdeck.app.data.ClipDatabase
import com.clipdeck.app.data.ClipRepository
import com.clipdeck.app.data.SettingsStore
import com.clipdeck.app.system.export.ExportManager
import com.clipdeck.app.system.notify.ClipNotifier

// Hand-rolled DI. No Hilt. docs/ARCHITECTURE.md.
class AppContainer(context: Context) {
    private val database: ClipDatabase = ClipDatabase.build(context)
    val clipDao: ClipDao = database.clipDao()
    val clipRepository: ClipRepository = ClipRepository(clipDao, context.filesDir)
    val settingsStore: SettingsStore = SettingsStore(context)
    val notifier = ClipNotifier(context)
    val exporter = ExportManager(context, clipRepository)
}
