package io.github.andyeap.nodev.core

import io.github.andyeap.nodev.platform.DebugChannel
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.NodevPolicy
import io.github.andyeap.nodev.platform.WirelessPeer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Auto-clear **WirelessPeer** di level controller saat kanal atau Developer Options dimatikan. */
class WirelessPeerControllerTest {

    private fun gatewayWithConnectedPeer(
        developerOptions: Boolean = true,
        wirelessDebugging: Boolean = true,
        host: String = "thinkpad",
        lastSeenMillis: Long = 10_000L,
    ) = FakePlatformGateway().apply {
        currentTimeMillis = lastSeenMillis
        write(GlobalSetting.DevelopmentSettings, developerOptions)
        write(GlobalSetting.WirelessDebugging, wirelessDebugging)
        saveWirelessPeer(WirelessPeer(host, lastSeenMillis))
    }

    @Test
    fun `mematikan Wireless Debugging lewat toggleChannel menghapus peer`() {
        val gateway = gatewayWithConnectedPeer()

        val outcome = NodevController(gateway).toggleChannel(DebugChannel.Wireless)

        assertEquals(ToggleOutcome.Applied(DeveloperState(true, false, false)), outcome)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `gagal mematikan Wireless Debugging mempertahankan peer`() {
        val gateway = gatewayWithConnectedPeer().apply {
            blockedSettings = setOf(GlobalSetting.WirelessDebugging)
        }

        val outcome = NodevController(gateway).toggleChannel(DebugChannel.Wireless)

        assertEquals(ToggleOutcome.Failed::class, outcome::class)
        assertEquals(WirelessPeer("thinkpad", 10_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `Soft Toggle mematikan Developer Options dengan Debugging Sync menghapus peer`() {
        val gateway = gatewayWithConnectedPeer()

        val outcome = NodevController(gateway).toggle()

        assertEquals(ToggleOutcome.Applied(DeveloperState(false, false, false)), outcome)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `Soft Toggle mematikan Developer Options tanpa Debugging Sync tetap menghapus peer`() {
        val gateway = gatewayWithConnectedPeer().apply {
            savePolicy(NodevPolicy(debuggingSync = false, adbRestore = false))
        }

        val outcome = NodevController(gateway).toggle()

        assertEquals(ToggleOutcome.Applied(DeveloperState(false, false, true)), outcome)
        assertNull(gateway.loadWirelessPeer())
    }

    @Test
    fun `gagal mematikan Developer Options mempertahankan peer`() {
        val gateway = gatewayWithConnectedPeer().apply {
            blockedSettings = setOf(GlobalSetting.DevelopmentSettings)
        }

        val outcome = NodevController(gateway).toggle()

        assertEquals(ToggleOutcome.Failed::class, outcome::class)
        assertEquals(WirelessPeer("thinkpad", 10_000L), gateway.loadWirelessPeer())
    }

    @Test
    fun `retryChannels setelah Developer Options mati menghapus peer bila Wireless mati`() {
        val gateway = gatewayWithConnectedPeer(developerOptions = false, wirelessDebugging = false)

        val outcome = NodevController(gateway).retryChannels()

        assertEquals(ToggleOutcome.Applied(DeveloperState(false, false, false)), outcome)
        assertNull(gateway.loadWirelessPeer())
    }
}
