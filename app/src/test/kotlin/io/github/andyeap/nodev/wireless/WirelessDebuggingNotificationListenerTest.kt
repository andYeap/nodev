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
import io.github.andyeap.nodev.platform.WirelessPeer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    private lateinit var service: WirelessDebuggingNotificationListener

    @Before
    fun setUp() {
        val listenerComponent = ComponentName(app, WirelessDebuggingNotificationListener::class.java).flattenToString()
        Settings.Secure.putString(app.contentResolver, "enabled_notification_listeners", listenerComponent)
        gateway = AndroidPlatformGateway(app)
        gateway.setWirelessNotificationActive(false)
        gateway.clearWirelessPeer()
        service = Robolectric.buildService(WirelessDebuggingNotificationListener::class.java).create().get()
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
        assertTrue(gateway.isWirelessNotificationActive())
        assertNotNull(gateway.loadWirelessPeer())
        assertTrue(changes >= 1)

        val afterPost = changes
        service.onNotificationRemoved(posted)
        assertFalse(gateway.isWirelessNotificationActive())
        assertNull(gateway.loadWirelessPeer())
        assertTrue(changes > afterPost)
        unregister()
    }

    @Test
    fun `notifikasi systemui bahasa Indonesia terdeteksi`() {
        val idNotification = sbn(
            packageName = "com.android.systemui",
            title = "Proses debug nirkabel terhubung",
            text = "Ketuk untuk menonaktifkan",
        )
        service.onNotificationPosted(idNotification)
        assertTrue(gateway.isWirelessNotificationActive())

        service.onNotificationRemoved(idNotification)
        assertFalse(gateway.isWirelessNotificationActive())

        val shortIdNotification = sbn(
            packageName = "android",
            title = "Debug nirkabel",
            text = "Tersambung ke jaringan",
        )
        service.onNotificationPosted(shortIdNotification)
        assertTrue(gateway.isWirelessNotificationActive())
    }

    @Test
    fun `notifikasi sistem cocok lewat tag atau channelId adb wifi`() {
        val byTag = sbn(packageName = "android", tag = "adb_wifi", title = "Connected")
        service.onNotificationPosted(byTag)
        assertTrue(gateway.isWirelessNotificationActive())
        service.onNotificationRemoved(byTag)
        assertFalse(gateway.isWirelessNotificationActive())

        val byChannel = sbn(packageName = "com.android.systemui", channelId = "adb_wifi_status", title = "Active")
        service.onNotificationPosted(byChannel)
        assertTrue(gateway.isWirelessNotificationActive())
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
        assertFalse(gateway.isWirelessNotificationActive())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())

        service.onNotificationRemoved(thirdParty)
        assertFalse(gateway.isWirelessNotificationActive())
        assertEquals(WirelessPeer("thinkpad", 50_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `notifikasi sistem USB Debugging dan Wi-Fi biasa tidak dianggap Wireless Debugging`() {
        val usb = sbn(packageName = "android", title = "USB debugging connected", text = "Tap to turn off USB debugging")
        val wifi = sbn(packageName = "com.android.systemui", channelId = "wifi_status", title = "Connected to Wi-Fi")

        service.onNotificationPosted(usb)
        service.onNotificationPosted(wifi)

        assertFalse(gateway.isWirelessNotificationActive())
    }

    @Test
    fun `pelepasan salah satu notifikasi saat notifikasi lain masih aktif tidak mematikan status`() {
        val first = sbn(packageName = "android", id = 1, title = "Wireless debugging connected")
        val second = sbn(packageName = "com.android.systemui", id = 2, title = "Debug nirkabel aktif")
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 50_000L))

        service.onNotificationPosted(first)
        service.onNotificationPosted(second)
        service.onNotificationRemoved(first)

        assertTrue(gateway.isWirelessNotificationActive())
        assertNotNull(gateway.loadWirelessPeer())

        service.onNotificationRemoved(second)
        assertFalse(gateway.isWirelessNotificationActive())
        assertNull(gateway.loadWirelessPeer())
    }
}
