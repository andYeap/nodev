package io.github.andyeap.nodev.wireless

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.platform.AndroidPlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.WirelessPeer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WirelessPeerReceiverTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        setWirelessFlags(developerOptions = true, wirelessDebugging = true)
    }

    private fun setWirelessFlags(developerOptions: Boolean, wirelessDebugging: Boolean) {
        Settings.Global.putInt(app.contentResolver, GlobalSetting.DevelopmentSettings.key, if (developerOptions) 1 else 0)
        Settings.Global.putInt(app.contentResolver, GlobalSetting.WirelessDebugging.key, if (wirelessDebugging) 1 else 0)
    }

    private fun statusIntent(
        action: String = WirelessPeerReceiver.ACTION_WIRELESS_PEER_STATUS,
        state: String? = null,
        host: String? = null,
    ) = Intent(action).apply {
        setComponent(ComponentName(app, WirelessPeerReceiver::class.java))
        if (state != null) putExtra(WirelessPeerReceiver.EXTRA_STATE, state)
        if (host != null) putExtra(WirelessPeerReceiver.EXTRA_HOST, host)
    }

    @Test
    fun `receiver diekspor dan dilindungi izin WRITE_SECURE_SETTINGS`() {
        val info = app.packageManager.getReceiverInfo(ComponentName(app, WirelessPeerReceiver::class.java), 0)

        assertTrue(info.exported)
        assertEquals(Manifest.permission.WRITE_SECURE_SETTINGS, info.permission)
    }

    @Test
    fun `broadcast connected valid menyimpan host yang di-trim dan memicu observer`() {
        val gateway = AndroidPlatformGateway(app)
        var changes = 0
        val unregister = gateway.observeWirelessPeerChanges { changes++ }

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "  work-laptop  "))

        val peer = gateway.loadWirelessPeer()
        assertNotNull(peer)
        assertEquals("work-laptop", peer?.host)
        assertTrue((peer?.lastSeenMillis ?: 0L) > 0L)
        assertTrue(changes >= 1)
        unregister()
    }

    @Test
    fun `broadcast connected ditolak dan menghapus peer bila Developer Options atau Wireless Debugging mati`() {
        val gateway = AndroidPlatformGateway(app)

        gateway.saveWirelessPeer(WirelessPeer("existing-pc", 50_000L))
        setWirelessFlags(developerOptions = false, wirelessDebugging = true)
        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "work-laptop"))
        assertNull(gateway.loadWirelessPeer())

        gateway.saveWirelessPeer(WirelessPeer("existing-pc", 50_000L))
        setWirelessFlags(developerOptions = true, wirelessDebugging = false)
        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "work-laptop"))
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `broadcast connected membersihkan karakter kontrol dan membatasi panjang host maksimal 64`() {
        val gateway = AndroidPlatformGateway(app)

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "  work\n\r\tlaptop\u0000  "))
        assertEquals("worklaptop", gateway.loadWirelessPeer()?.host)

        val longHost = "a".repeat(80)
        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = longHost))
        assertEquals("a".repeat(WirelessPeerReceiver.MAX_HOST_LENGTH), gateway.loadWirelessPeer()?.host)

        val trailingSpaceAfterTruncate = "a".repeat(63) + "   " + "b".repeat(10)
        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = trailingSpaceAfterTruncate))
        assertEquals("a".repeat(63), gateway.loadWirelessPeer()?.host)
    }

    @Test
    fun `broadcast connected dengan host kosong atau hanya karakter kontrol diabaikan tanpa menghapus peer lama`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.saveWirelessPeer(WirelessPeer("existing-pc", 50_000L))

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "   "))
        assertEquals(WirelessPeer("existing-pc", 50_000L), gateway.loadWirelessPeer())

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "\n\r\t\u0000"))
        assertEquals(WirelessPeer("existing-pc", 50_000L), gateway.loadWirelessPeer())

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = null))
        assertEquals(WirelessPeer("existing-pc", 50_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `broadcast disconnected menghapus peer dan memicu observer`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.saveWirelessPeer(WirelessPeer("work-laptop", 50_000L))
        var changes = 0
        val unregister = gateway.observeWirelessPeerChanges { changes++ }

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "disconnected"))

        assertNull(gateway.loadWirelessPeer())
        assertTrue(changes >= 1)
        unregister()
    }

    @Test
    fun `broadcast dengan action atau state tidak dikenal diabaikan`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.saveWirelessPeer(WirelessPeer("existing-pc", 50_000L))

        WirelessPeerReceiver().onReceive(app, statusIntent(action = "io.github.andyeap.nodev.action.OTHER", state = "disconnected"))
        assertEquals(WirelessPeer("existing-pc", 50_000L), gateway.loadWirelessPeer())

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "unknown", host = "other"))
        assertEquals(WirelessPeer("existing-pc", 50_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `heartbeat memperbarui timestamp dengan host yang sama`() {
        val gateway = AndroidPlatformGateway(app)
        gateway.saveWirelessPeer(WirelessPeer("work-laptop", 1_000L))

        WirelessPeerReceiver().onReceive(app, statusIntent(state = "connected", host = "work-laptop"))

        val updated = gateway.loadWirelessPeer()
        assertEquals("work-laptop", updated?.host)
        assertTrue((updated?.lastSeenMillis ?: 0L) > 1_000L)
    }
}
