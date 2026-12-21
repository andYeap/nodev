package io.github.andyeap.nodev.ui.home

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.WIRELESS_PEER_TTL_MILLIS
import io.github.andyeap.nodev.platform.WirelessNotificationState
import io.github.andyeap.nodev.platform.WirelessPeer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Resolusi status koneksi Wireless Debugging dan TTL 90 detik di [HomeStateHolder]. */
class HomeWirelessPeerStateTest {

    private fun wirelessOnGateway(now: Long = 100_000L) = FakePlatformGateway().apply {
        currentTimeMillis = now
        write(GlobalSetting.DevelopmentSettings, true)
        write(GlobalSetting.WirelessDebugging, true)
    }

    @Test
    fun `status Off saat Developer Options mati dan peer dibersihkan`() {
        val gateway = wirelessOnGateway().apply {
            write(GlobalSetting.DevelopmentSettings, false)
            saveWirelessPeer(WirelessPeer("thinkpad", 95_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Off, holder.ui.wirelessConnection)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `status Off saat adb_wifi_enabled mati dan peer dibersihkan`() {
        val gateway = wirelessOnGateway().apply {
            write(GlobalSetting.WirelessDebugging, false)
            saveWirelessPeer(WirelessPeer("thinkpad", 95_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Off, holder.ui.wirelessConnection)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `status Active saat wireless menyala tanpa peer`() {
        val holder = HomeStateHolder(wirelessOnGateway()) {}

        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)
        assertNull(holder.remainingWirelessTtlMillis())
    }

    @Test
    fun `status Connected selama selisih waktu masih dalam batas TTL 90 detik`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }
        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Connected("thinkpad"), holder.ui.wirelessConnection)
        assertEquals(WIRELESS_PEER_TTL_MILLIS, holder.remainingWirelessTtlMillis())

        gateway.currentTimeMillis = 100_000L + WIRELESS_PEER_TTL_MILLIS
        holder.refresh()

        assertEquals(WirelessConnectionState.Connected("thinkpad"), holder.ui.wirelessConnection)
        assertEquals(0L, holder.remainingWirelessTtlMillis())
    }

    @Test
    fun `peer kedaluwarsa otomatis setelah melewati TTL 90 detik dan dibersihkan`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }
        val holder = HomeStateHolder(gateway) {}

        gateway.currentTimeMillis = 100_000L + WIRELESS_PEER_TTL_MILLIS + 1L
        holder.refresh()

        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `heartbeat baru memperpanjang masa aktif peer`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }
        val holder = HomeStateHolder(gateway) {}

        gateway.currentTimeMillis = 160_000L
        gateway.saveWirelessPeer(WirelessPeer("thinkpad", 160_000L))
        gateway.currentTimeMillis = 240_000L
        holder.refresh()

        assertEquals(WirelessConnectionState.Connected("thinkpad"), holder.ui.wirelessConnection)
        assertEquals(10_000L, holder.remainingWirelessTtlMillis())
    }

    @Test
    fun `timestamp peer di masa depan akibat jam mundur dianggap basi dan dibersihkan`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            saveWirelessPeer(WirelessPeer("thinkpad", 105_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `observeWirelessPeerChanges memperbarui ui otomatis saat peer masuk atau putus`() {
        val gateway = wirelessOnGateway(now = 100_000L)
        val holder = HomeStateHolder(gateway) {}
        val stop = holder.observeWirelessPeerChanges()

        gateway.saveWirelessPeer(WirelessPeer("studio-pc", 100_000L))
        assertEquals(WirelessConnectionState.Connected("studio-pc"), holder.ui.wirelessConnection)

        gateway.clearWirelessPeer()
        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)

        stop()
        gateway.saveWirelessPeer(WirelessPeer("other-pc", 100_000L))
        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)
    }

    @Test
    fun `akses notifikasi aktif dan status Inactive langsung menghapus peer basi dan kembali ke Active`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = true
            wirelessNotificationState = WirelessNotificationState.Inactive
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `akses notifikasi aktif dengan status Unknown tidak menghapus peer wconnect valid`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = true
            wirelessNotificationState = WirelessNotificationState.Unknown
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Connected("thinkpad"), holder.ui.wirelessConnection)
        assertEquals(WirelessPeer("thinkpad", 100_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `notifikasi sistem aktif tanpa peer valid menghasilkan ConnectedGeneric`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = true
            wirelessNotificationState = WirelessNotificationState.Active
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.ConnectedGeneric, holder.ui.wirelessConnection)
    }

    @Test
    fun `mode hybrid memprioritaskan nama PC dari wconnect saat notifikasi sistem juga aktif`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = true
            wirelessNotificationState = WirelessNotificationState.Active
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Connected("thinkpad"), holder.ui.wirelessConnection)
    }

    @Test
    fun `mode hybrid turun ke ConnectedGeneric saat peer kedaluwarsa tapi notifikasi masih aktif`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = true
            wirelessNotificationState = WirelessNotificationState.Active
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }
        val holder = HomeStateHolder(gateway) {}

        gateway.currentTimeMillis = 100_000L + WIRELESS_PEER_TTL_MILLIS + 1L
        holder.refresh()

        assertEquals(WirelessConnectionState.ConnectedGeneric, holder.ui.wirelessConnection)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `tanpa akses notifikasi status Active basi diabaikan karena gateway mengembalikan Unknown`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = false
            wirelessNotificationState = WirelessNotificationState.Active
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Active, holder.ui.wirelessConnection)
    }

    @Test
    fun `tanpa akses notifikasi peer wconnect tetap tampil normal`() {
        val gateway = wirelessOnGateway(now = 100_000L).apply {
            notificationAccess = false
            wirelessNotificationState = WirelessNotificationState.Inactive
            saveWirelessPeer(WirelessPeer("thinkpad", 100_000L))
        }

        val holder = HomeStateHolder(gateway) {}

        assertEquals(WirelessConnectionState.Connected("thinkpad"), holder.ui.wirelessConnection)
    }
}
