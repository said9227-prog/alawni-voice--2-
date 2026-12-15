package com.alawni.voice.services

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.MainActivity
import com.example.R

/**
 * Quick Settings tile letting the user toggle the eco floating voice launcher from anywhere
 * in one tap to conserve battery & RAM when not needed.
 */
class AlawniFloatingTileService : TileService() {

  override fun onStartListening() {
    super.onStartListening()
    syncTileState()
  }

  @SuppressLint("StartActivityAndCollapseDeprecated")
  override fun onClick() {
    super.onClick()
    if (FloatingVoiceCommandService.isRunningFlow.value) {
      FloatingVoiceCommandService.stop(this)
      updateTile(active = false)
      return
    }

    if (FloatingVoiceCommandService.hasRequiredPermissions(this)) {
      FloatingVoiceCommandService.start(this)
      updateTile(active = true)
    } else {
      val intent = Intent(this, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val pendingIntent = PendingIntent.getActivity(
          this,
          42,
          intent,
          PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        startActivityAndCollapse(pendingIntent)
      } else {
        @Suppress("DEPRECATION")
        startActivityAndCollapse(intent)
      }
    }
  }

  private fun syncTileState() {
    updateTile(active = FloatingVoiceCommandService.isRunningFlow.value)
  }

  private fun updateTile(active: Boolean) {
    val tile = qsTile ?: return
    tile.label = getString(R.string.floating_tile_label)
    tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      tile.subtitle = if (active) "وضع التوفير نشط" else "متوقف"
    }
    tile.updateTile()
  }
}
