package io.github.andyeap.nodev.wireless

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.WirelessPeer
import java.util.Locale

/**
 * Menerima explicit broadcast status koneksi Wireless Debugging dari alat eksternal (seperti `wconnect`).
 * Dilindungi izin `WRITE_SECURE_SETTINGS` di manifest agar aplikasi biasa tidak dapat memalsukan nama PC.
 */
class WirelessPeerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_WIRELESS_PEER_STATUS) return
        val gateway = AndroidPlatformGateway(context)
        when (intent.getStringExtra(EXTRA_STATE)?.trim()?.lowercase(Locale.ROOT)) {
            STATE_CONNECTED -> {
                if (!gateway.read(GlobalSetting.DevelopmentSettings) || !gateway.read(GlobalSetting.WirelessDebugging)) {
                    gateway.clearWirelessPeer()
                    return
                }
                val host = sanitizeHost(intent.getStringExtra(EXTRA_HOST))
                if (host.isBlank()) return
                gateway.saveWirelessPeer(WirelessPeer(host = host, lastSeenMillis = gateway.nowMillis()))
            }
            STATE_DISCONNECTED -> gateway.clearWirelessPeer()
        }
    }

    private fun sanitizeHost(raw: String?): String {
        if (raw == null) return ""
        return raw
            .filterNot { it.isISOControl() }
            .trim()
            .take(MAX_HOST_LENGTH)
            .trim()
    }

    companion object {
        const val ACTION_WIRELESS_PEER_STATUS = "io.github.andyeap.nodev.action.WIRELESS_PEER_STATUS"
        const val EXTRA_STATE = "state"
        const val EXTRA_HOST = "host"
        const val STATE_CONNECTED = "connected"
        const val STATE_DISCONNECTED = "disconnected"
        const val MAX_HOST_LENGTH = 64
    }
}
