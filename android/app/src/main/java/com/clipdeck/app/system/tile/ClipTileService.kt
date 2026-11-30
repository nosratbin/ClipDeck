package com.clipdeck.app.system.tile

import android.annotation.SuppressLint
import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.clipdeck.app.ClipdeckApplication
import com.clipdeck.app.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ClipTileService : TileService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    private fun updateTile() {
        val app = application as? ClipdeckApplication ?: return
        scope.launch {
            val count = runCatching { app.container.clipRepository.count() }.getOrDefault(0)
            withContext(Dispatchers.Main) {
                qsTile?.apply {
                    label = "Clipdeck"
                    subtitle = "$count clips"
                    state = Tile.STATE_ACTIVE
                    updateTile()
                }
            }
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        @Suppress("DEPRECATION")
        startActivityAndCollapse(intent)
    }
}
