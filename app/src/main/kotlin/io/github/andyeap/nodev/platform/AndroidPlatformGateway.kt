package io.github.andyeap.nodev.platform

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.security.advancedprotection.AdvancedProtectionManager
import android.service.quicksettings.TileService
import io.github.andyeap.nodev.tile.NodevTileService
import io.github.andyeap.nodev.widget.NodevWidgetProvider

/** Implementasi [PlatformGateway] di atas public Android SDK API. */
class AndroidPlatformGateway(context: Context) : PlatformGateway {

    private val context = context.applicationContext
    private val prefs = this.context.getSharedPreferences("nodev", Context.MODE_PRIVATE)

    override fun read(setting: GlobalSetting): Boolean =
        Settings.Global.getInt(context.contentResolver, setting.key, 0) == 1

    override fun write(setting: GlobalSetting, enabled: Boolean): WriteResult {
        if (!hasSetupGrant()) return WriteResult.NotGranted
        return try {
            Settings.Global.putInt(context.contentResolver, setting.key, if (enabled) 1 else 0)
            WriteResult.Written
        } catch (_: SecurityException) {
            WriteResult.NotGranted
        }
    }

    override fun hasSetupGrant(): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    override fun isAdvancedProtectionActive(): Boolean {
        if (Build.VERSION.SDK_INT < 36) return false
        return try {
            context.getSystemService(AdvancedProtectionManager::class.java)?.isAdvancedProtectionEnabled == true
        } catch (_: SecurityException) {
            false
        }
    }

    override fun manufacturer(): String = Build.MANUFACTURER

    override fun loadPolicy(): NodevPolicy = NodevPolicy(
        debuggingSync = prefs.getBoolean(KEY_DEBUGGING_SYNC, true),
        adbRestore = prefs.getBoolean(KEY_ADB_RESTORE, false),
    )

    override fun savePolicy(policy: NodevPolicy) {
        prefs.edit().putBoolean(KEY_DEBUGGING_SYNC, policy.debuggingSync).putBoolean(KEY_ADB_RESTORE, policy.adbRestore).apply()
    }

    override fun loadAdbSnapshot(): AdbSnapshot? =
        if (prefs.contains(KEY_SNAPSHOT_USB)) AdbSnapshot(prefs.getBoolean(KEY_SNAPSHOT_USB, false)) else null

    override fun saveAdbSnapshot(snapshot: AdbSnapshot) {
        prefs.edit().putBoolean(KEY_SNAPSHOT_USB, snapshot.usbDebugging).apply()
    }

    override fun clearAdbSnapshot() {
        prefs.edit().remove(KEY_SNAPSHOT_USB).apply()
    }

    override fun loadPersistentError(): PersistentError? =
        prefs.getString(KEY_ERROR, null)?.let { name -> PersistentError.entries.firstOrNull { it.name == name } }

    override fun savePersistentError(error: PersistentError) {
        prefs.edit().putString(KEY_ERROR, error.name).apply()
    }

    override fun clearPersistentError() {
        prefs.edit().remove(KEY_ERROR).apply()
    }

    /** Memperbarui Home Screen Widget dan meminta QS Tile membaca ulang state. */
    override fun requestSurfaceRefresh() {
        NodevWidgetProvider.updateAll(context)
        try {
            TileService.requestListeningState(context, ComponentName(context, NodevTileService::class.java))
        } catch (_: RuntimeException) {
            // Tile belum ditambahkan pengguna atau layanan sistem tidak tersedia; tidak kritis.
        }
    }

    private companion object {
        const val KEY_DEBUGGING_SYNC = "debugging_sync"
        const val KEY_ADB_RESTORE = "adb_restore"
        const val KEY_SNAPSHOT_USB = "snapshot_usb"
        const val KEY_ERROR = "persistent_error"
    }
}
