package io.github.andyeap.nodev.wireless

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import java.util.Locale

/**
 * Layanan opsional untuk mendeteksi keberadaan notifikasi sistem Wireless Debugging Android.
 * Hanya memeriksa paket sistem (`android`, `com.android.systemui`) dan tidak pernah membaca,
 * menyimpan, atau meneruskan isi notifikasi aplikasi pihak ketiga.
 */
class WirelessDebuggingNotificationListener : NotificationListenerService() {

    private val activeWirelessKeys = mutableSetOf<String>()
    private val gateway: AndroidPlatformGateway by lazy { AndroidPlatformGateway(this) }

    override fun onListenerConnected() {
        super.onListenerConnected()
        syncActiveNotifications()
    }

    override fun onListenerDisconnected() {
        activeWirelessKeys.clear()
        gateway.setWirelessNotificationActive(false)
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || !isSystemPackage(sbn.packageName)) return
        val key = keyOf(sbn)
        if (isWirelessDebuggingNotification(sbn)) {
            activeWirelessKeys += key
            gateway.setWirelessNotificationActive(true)
        } else if (activeWirelessKeys.remove(key) && activeWirelessKeys.isEmpty()) {
            markDisconnected()
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null || !isSystemPackage(sbn.packageName)) return
        val key = keyOf(sbn)
        val wasTracked = activeWirelessKeys.remove(key)
        if ((wasTracked || isWirelessDebuggingNotification(sbn)) && activeWirelessKeys.isEmpty()) {
            markDisconnected()
        }
    }

    private fun syncActiveNotifications() {
        val current = try {
            activeNotifications
        } catch (_: RuntimeException) {
            return
        } ?: return
        activeWirelessKeys.clear()
        for (sbn in current) {
            if (isSystemPackage(sbn.packageName) && isWirelessDebuggingNotification(sbn)) {
                activeWirelessKeys += keyOf(sbn)
            }
        }
        val active = activeWirelessKeys.isNotEmpty()
        gateway.setWirelessNotificationActive(active)
        if (!active) gateway.clearWirelessPeer()
    }

    private fun markDisconnected() {
        gateway.setWirelessNotificationActive(false)
        gateway.clearWirelessPeer()
    }

    private fun keyOf(sbn: StatusBarNotification): String =
        sbn.key ?: "${sbn.packageName}|${sbn.id}|${sbn.tag.orEmpty()}"

    internal companion object {
        private val SYSTEM_PACKAGES = setOf("android", "com.android.systemui")
        private val WIRELESS_TEXT_MARKERS = listOf(
            "wireless debugging",
            "proses debug nirkabel",
            "debug nirkabel",
            "debugging nirkabel",
            "adb over wi-fi",
            "adb over wifi",
        )

        fun isSystemPackage(packageName: String?): Boolean = packageName in SYSTEM_PACKAGES

        fun isWirelessDebuggingNotification(sbn: StatusBarNotification): Boolean {
            if (!isSystemPackage(sbn.packageName)) return false
            val notification = sbn.notification ?: return false
            val tag = sbn.tag?.lowercase(Locale.ROOT).orEmpty()
            val channelId = notification.channelId?.lowercase(Locale.ROOT).orEmpty()
            if (matchesTagOrChannel(tag) || matchesTagOrChannel(channelId)) return true

            val extras = notification.extras ?: return false
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.lowercase(Locale.ROOT).orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.lowercase(Locale.ROOT).orEmpty()
            return WIRELESS_TEXT_MARKERS.any { marker -> title.contains(marker) || text.contains(marker) }
        }

        private fun matchesTagOrChannel(value: String): Boolean {
            if (value.isBlank()) return false
            val hasAdbAndWireless = value.contains("adb") &&
                (value.contains("wifi") || value.contains("wi-fi") || value.contains("wireless"))
            val hasWirelessDebug = value.contains("wireless_debug") || value.contains("wireless debug")
            return hasAdbAndWireless || hasWirelessDebug
        }
    }
}
