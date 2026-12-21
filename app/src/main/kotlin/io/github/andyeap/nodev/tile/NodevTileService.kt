package io.github.andyeap.nodev.tile

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import io.github.andyeap.nodev.MainActivity
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.widget.NodevWidgetProvider

/** Quick Settings Tile: membaca **Developer State** saat dilihat dan menjalankan **Soft Toggle** saat diketuk. */
class NodevTileService : TileService() {

    private val logic by lazy { QuickTileLogic(AndroidPlatformGateway(this)) }

    override fun onStartListening() {
        render()
        NodevWidgetProvider.updateAll(this)
    }

    override fun onClick() {
        logic.onClick(
            locked = isLocked,
            unlockAndRun = { action -> unlockAndRun { action() } },
            openSetup = ::openApp,
        )
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        val status = logic.status()
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_power)
        tile.state = when (status) {
            TileStatus.Off, TileStatus.NeedsSetup -> Tile.STATE_INACTIVE
            TileStatus.On, TileStatus.OnWithAdb -> Tile.STATE_ACTIVE
        }
        tile.subtitle = getString(
            when (status) {
                TileStatus.OnWithAdb -> R.string.tile_subtitle_on_adb
                TileStatus.On -> R.string.tile_subtitle_on
                TileStatus.Off -> R.string.tile_subtitle_off
                TileStatus.NeedsSetup -> R.string.tile_subtitle_setup
            },
        )
        tile.updateTile()
    }

    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(
                PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT),
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
