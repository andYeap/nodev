package io.github.andyeap.nodev.platform

import android.app.Application
import android.content.ComponentName
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.wireless.WirelessDebuggingNotificationListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class AndroidPlatformGatewayTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `tanpa izin penulisan ditolak dan Settings Global tidak berubah`() {
        val gateway = AndroidPlatformGateway(app)

        assertFalse(gateway.hasSetupGrant())
        assertEquals(WriteResult.NotGranted, gateway.write(GlobalSetting.DevelopmentSettings, true))
        assertEquals(0, Settings.Global.getInt(app.contentResolver, "development_settings_enabled", 0))
    }

    @Test
    fun `dengan izin penulisan masuk ke Settings Global dan terbaca kembali`() {
        shadowOf(app).grantPermissions("android.permission.WRITE_SECURE_SETTINGS")
        val gateway = AndroidPlatformGateway(app)

        assertTrue(gateway.hasSetupGrant())
        assertEquals(WriteResult.Written, gateway.write(GlobalSetting.UsbDebugging, true))
        assertEquals(1, Settings.Global.getInt(app.contentResolver, "adb_enabled", 0))
        assertTrue(gateway.read(GlobalSetting.UsbDebugging))
    }

    @Test
    fun `kebijakan snapshot dan error bertahan lewat instance baru`() {
        AndroidPlatformGateway(app).apply {
            savePolicy(NodevPolicy(debuggingSync = false, adbRestore = true))
            saveAdbSnapshot(AdbSnapshot(usbDebugging = true))
            savePersistentError(PersistentError.Aapm)
        }

        val fresh = AndroidPlatformGateway(app)
        assertEquals(NodevPolicy(false, true), fresh.loadPolicy())
        assertEquals(AdbSnapshot(true), fresh.loadAdbSnapshot())
        assertEquals(PersistentError.Aapm, fresh.loadPersistentError())

        fresh.clearAdbSnapshot()
        fresh.clearPersistentError()
        assertNull(AndroidPlatformGateway(app).loadAdbSnapshot())
        assertNull(AndroidPlatformGateway(app).loadPersistentError())
    }

    @Test
    fun `kebijakan default saat belum pernah disimpan`() {
        assertEquals(NodevPolicy(debuggingSync = true, adbRestore = false), AndroidPlatformGateway(app).loadPolicy())
    }

    @Test
    fun `wireless peer bertahan lewat instance baru dan di-trim saat disimpan`() {
        AndroidPlatformGateway(app).saveWirelessPeer(WirelessPeer("  devbox  ", 123_456L))

        val fresh = AndroidPlatformGateway(app)
        assertEquals(WirelessPeer("devbox", 123_456L), fresh.loadWirelessPeer())

        fresh.clearWirelessPeer()
        assertNull(AndroidPlatformGateway(app).loadWirelessPeer())
    }

    @Test
    fun `wireless peer kosong atau timestamp tidak valid diabaikan`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.saveWirelessPeer(WirelessPeer("   ", 1000L))
        assertNull(gateway.loadWirelessPeer())

        gateway.saveWirelessPeer(WirelessPeer("devbox", 0L))
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `observeWirelessPeerChanges memanggil listener saat peer berubah dan berhenti setelah dilepas`() {
        val gateway = AndroidPlatformGateway(app)
        var calls = 0
        val unregister = gateway.observeWirelessPeerChanges { calls++ }

        gateway.saveWirelessPeer(WirelessPeer("devbox", 5_000L))
        val afterSave = calls
        assertTrue("listener harus terpanggil saat save, actual=$afterSave", afterSave >= 1)

        gateway.savePolicy(NodevPolicy(debuggingSync = false, adbRestore = false))
        assertEquals("perubahan policy tidak boleh memicu listener wireless peer", afterSave, calls)

        gateway.clearWirelessPeer()
        val afterClear = calls
        assertTrue("listener harus terpanggil saat clear, actual=$afterClear", afterClear > afterSave)

        unregister()
        gateway.saveWirelessPeer(WirelessPeer("other", 9_000L))
        assertEquals("listener tidak boleh terpanggil setelah dilepas", afterClear, calls)
    }

    @Test
    fun `hasNotificationAccess memeriksa komponen listener nodev secara tepat`() {
        val gateway = AndroidPlatformGateway(app)
        assertFalse(gateway.hasNotificationAccess())

        Settings.Secure.putString(
            app.contentResolver,
            "enabled_notification_listeners",
            "com.example.other/com.example.other.Listener",
        )
        assertFalse(gateway.hasNotificationAccess())

        val ours = ComponentName(app, WirelessDebuggingNotificationListener::class.java).flattenToString()
        Settings.Secure.putString(
            app.contentResolver,
            "enabled_notification_listeners",
            "com.example.other/com.example.other.Listener:$ours",
        )
        assertTrue(gateway.hasNotificationAccess())
    }

    @Test
    fun `status notifikasi wireless bertahan lintas instance hanya saat akses aktif dan memicu observer`() {
        val ours = ComponentName(app, WirelessDebuggingNotificationListener::class.java).flattenToString()
        Settings.Secure.putString(app.contentResolver, "enabled_notification_listeners", ours)
        val gateway = AndroidPlatformGateway(app)
        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        var calls = 0
        val unregister = gateway.observeWirelessPeerChanges { calls++ }

        gateway.setWirelessNotificationState(WirelessNotificationState.Active)
        assertEquals(WirelessNotificationState.Active, AndroidPlatformGateway(app).wirelessNotificationState())
        assertTrue("listener harus terpanggil saat status notifikasi aktif", calls >= 1)

        val afterOn = calls
        gateway.setWirelessNotificationState(WirelessNotificationState.Inactive)
        assertEquals(WirelessNotificationState.Inactive, AndroidPlatformGateway(app).wirelessNotificationState())
        assertTrue("listener harus terpanggil saat status notifikasi nonaktif", calls > afterOn)

        gateway.setWirelessNotificationState(WirelessNotificationState.Active)
        Settings.Secure.putString(app.contentResolver, "enabled_notification_listeners", "")
        assertEquals(
            "akses dicabut harus membuat status notifikasi Unknown",
            WirelessNotificationState.Unknown,
            AndroidPlatformGateway(app).wirelessNotificationState(),
        )
        unregister()
    }
}
