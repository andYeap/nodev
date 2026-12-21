package io.github.andyeap.nodev.wireless

import android.Manifest
import android.app.Application
import android.app.Notification
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import android.service.notification.StatusBarNotification
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.platform.WirelessNotificationState
import io.github.andyeap.nodev.platform.WirelessPeer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WirelessDebuggingNotificationListenerTest {

    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var gateway: AndroidPlatformGateway
    private lateinit var service: TestableWirelessListener

    class TestableWirelessListener : WirelessDebuggingNotificationListener() {
        var activeNotificationsProvider: () -> Array<StatusBarNotification>? = { emptyArray() }
        override fun getActiveNotifications(): Array<StatusBarNotification>? = activeNotificationsProvider()
    }

    @Before
    fun setUp() {
        val listenerComponent = ComponentName(app, WirelessDebuggingNotificationListener::class.java).flattenToString()
        Settings.Secure.putString(app.contentResolver, "enabled_notification_listeners", listenerComponent)
        gateway = AndroidPlatformGateway(app)
        gateway.setWirelessNotificationState(WirelessNotificationState.Unknown)
        gateway.clearWirelessPeer()
        service = Robolectric.buildService(TestableWirelessListener::class.java).create().get()
    }

    private fun sbn(
        packageName: String,
        id: Int = 100,
        tag: String? = null,
        channelId: String = "DEVELOPER_IMPORTANT",
        title: String? = null,
        text: String? = null,
    ): StatusBarNotification {
        val notification = Notification.Builder(app, channelId).apply {
            if (title != null) setContentTitle(title)
            if (text != null) setContentText(text)
        }.build()
        return StatusBarNotification(
            packageName,
            packageName,
            id,
            tag,
            0,
            0,
            0,
            notification,
            UserHandle.getUserHandleForUid(Process.myUid()),
            System.currentTimeMillis(),
        )
    }

    @Test
    fun `listener terdaftar di manifest dengan permission BIND_NOTIFICATION_LISTENER_SERVICE`() {
        val component = ComponentName(app, WirelessDebuggingNotificationListener::class.java)
        val info = app.packageManager.getServiceInfo(component, 0)

        assertTrue(info.exported)
        assertEquals(Manifest.permission.BIND_NOTIFICATION_LISTENER_SERVICE, info.permission)

        val resolved = app.packageManager.queryIntentServices(
            Intent("android.service.notification.NotificationListenerService").setComponent(component),
            PackageManager.MATCH_DEFAULT_ONLY,
        )
        assertEquals(1, resolved.size)
    }

    @Test
    fun `onListenerConnected menetapkan Active bila ada notifikasi Wireless Debugging terhubung`() {
        service.activeNotificationsProvider = {
            arrayOf(sbn(packageName = "android", id = 62, title = "Wireless debugging connected"))
        }

        service.onListenerConnected()

        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())
    }

    @Test
    fun `onListenerConnected menetapkan Inactive dan menghapus peer bila tidak ada notifikasi terhubung`() {
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))
        service.activeNotificationsProvider = {
            arrayOf(sbn(packageName = "android", id = 62, title = "Wireless debugging is on"))
        }

        service.onListenerConnected()

        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `onListenerConnected menetapkan Unknown tanpa menghapus peer bila activeNotifications gagal atau null`() {
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))
        service.activeNotificationsProvider = { throw SecurityException("not bound") }

        service.onListenerConnected()
        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())

        service.activeNotificationsProvider = { null }
        service.onListenerConnected()
        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `onListenerDisconnected menetapkan Unknown tanpa menghapus peer wconnect`() {
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))
        gateway.setWirelessNotificationState(WirelessNotificationState.Active)

        service.onListenerDisconnected()

        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `notifikasi sistem Wireless Debugging EN mengaktifkan status dan pelepasannya menghapus peer`() {
        val posted = sbn(
            packageName = "android",
            id = 62,
            title = "Wireless debugging connected",
            text = "Tap to disable wireless debugging",
        )
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))
        var changes = 0
        val unregister = gateway.observeWirelessPeerChanges { changes++ }

        service.onNotificationPosted(posted)
        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())
        assertNotNull(gateway.loadWirelessPeer())
        assertTrue(changes >= 1)

        val afterPost = changes
        service.onNotificationRemoved(posted)
        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())
        assertNull(gateway.loadWirelessPeer())
        assertTrue(changes > afterPost)
        unregister()
    }

    @Test
    fun `notifikasi systemui bahasa Indonesia terdeteksi hanya saat terhubung`() {
        val idNotification = sbn(
            packageName = "com.android.systemui",
            title = "Proses debug nirkabel terhubung",
            text = "Ketuk untuk menonaktifkan",
        )
        service.onNotificationPosted(idNotification)
        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())

        service.onNotificationRemoved(idNotification)
        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())

        val shortIdNotification = sbn(
            packageName = "android",
            title = "Debug nirkabel",
            text = "Tersambung ke jaringan",
        )
        service.onNotificationPosted(shortIdNotification)
        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())
    }

    @Test
    fun `notifikasi Wireless Debugging hanya aktif atau pairing tidak memicu Active`() {
        val wirelessOn = sbn(packageName = "android", id = 1, title = "Wireless debugging is on")
        val debugAktif = sbn(packageName = "com.android.systemui", id = 2, title = "Debug nirkabel aktif")
        val pairDevice = sbn(packageName = "android", id = 3, title = "Wireless debugging", text = "Pair device with pairing code")
        val disconnected = sbn(packageName = "android", id = 4, title = "Wireless debugging disconnected")
        val channelActiveOnly = sbn(packageName = "com.android.systemui", id = 5, channelId = "adb_wifi_status", title = "Active")
        val notConnected = sbn(packageName = "android", id = 6, title = "Wireless debugging not connected")

        listOf(wirelessOn, debugAktif, pairDevice, disconnected, channelActiveOnly, notConnected).forEach {
            service.onNotificationPosted(it)
            assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        }
    }

    @Test
    fun `notifikasi sistem cocok lewat tag atau channelId adb wifi bila memuat penanda terhubung`() {
        val byTag = sbn(packageName = "android", tag = "adb_wifi", title = "Connected")
        service.onNotificationPosted(byTag)
        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())
        service.onNotificationRemoved(byTag)
        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())

        val byChannel = sbn(packageName = "com.android.systemui", channelId = "adb_wifi_status", title = "Terhubung")
        service.onNotificationPosted(byChannel)
        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())
    }

    @Test
    fun `notifikasi aplikasi pihak ketiga diabaikan meski memuat kata wireless debugging`() {
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))
        val thirdParty = sbn(
            packageName = "com.evil.chatapp",
            tag = "adb_wifi",
            channelId = "adb_wifi",
            title = "Wireless debugging connected",
            text = "Proses debug nirkabel terhubung",
        )

        service.onNotificationPosted(thirdParty)
        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())

        service.onNotificationRemoved(thirdParty)
        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `notifikasi sistem USB Debugging dan Wi-Fi biasa tidak dianggap Wireless Debugging`() {
        val usb = sbn(packageName = "android", title = "USB debugging connected", text = "Tap to turn off USB debugging")
        val wifi = sbn(packageName = "com.android.systemui", channelId = "wifi_status", title = "Connected to Wi-Fi")

        service.onNotificationPosted(usb)
        service.onNotificationPosted(wifi)

        assertEquals(WirelessNotificationState.Unknown, gateway.wirelessNotificationState())
    }

    @Test
    fun `pelepasan salah satu notifikasi saat notifikasi lain masih aktif tidak mematikan status`() {
        val first = sbn(packageName = "android", id = 1, title = "Wireless debugging connected")
        val second = sbn(packageName = "com.android.systemui", id = 2, title = "Debug nirkabel terhubung")
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))

        service.onNotificationPosted(first)
        service.onNotificationPosted(second)
        service.onNotificationRemoved(first)

        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())
        assertNotNull(gateway.loadWirelessPeer())

        service.onNotificationRemoved(second)
        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `notifikasi yang berubah dari terhubung ke hanya aktif memicu Inactive dan menghapus peer`() {
        val connected = sbn(packageName = "android", id = 62, title = "Wireless debugging connected")
        val onlyOn = sbn(packageName = "android", id = 62, title = "Wireless debugging is on")
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))

        service.onNotificationPosted(connected)
        assertEquals(WirelessNotificationState.Active, gateway.wirelessNotificationState())

        service.onNotificationPosted(onlyOn)
        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `saat sudah Inactive notifikasi non-wireless tidak menghapus peer wconnect baru`() {
        gateway.setWirelessNotificationState(WirelessNotificationState.Inactive)
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))
        val wifiOnly = sbn(packageName = "com.android.systemui", id = 10, channelId = "wifi_status", title = "Connected to Wi-Fi")

        service.onNotificationRemoved(wifiOnly)
        assertEquals(WirelessNotificationState.Inactive, gateway.wirelessNotificationState())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())
    }
}
