package io.github.andyeap.nodev.core

import io.github.andyeap.nodev.platform.AdbSnapshot
import io.github.andyeap.nodev.platform.DebugChannel
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting.DevelopmentSettings
import io.github.andyeap.nodev.platform.GlobalSetting.UsbDebugging
import io.github.andyeap.nodev.platform.GlobalSetting.WirelessDebugging
import io.github.andyeap.nodev.platform.PersistentError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mengubah satu kanal debugging (USB atau Wireless) dari Home tanpa menyentuh Developer Options. */
class NodevControllerChannelTest {

    private fun gateway(developerOptions: Boolean = true, aapm: Boolean = false) =
        FakePlatformGateway(advancedProtectionActive = aapm).also { it.write(DevelopmentSettings, developerOptions) }

    @Test
    fun `menyalakan USB Debugging terverifikasi dan tidak menyentuh Developer Options atau Wireless`() {
        val g = gateway()

        val outcome = NodevController(g).toggleChannel(DebugChannel.Usb)

        assertEquals(ToggleOutcome.Applied(DeveloperState(developerOptions = true, usbDebugging = true, wirelessDebugging = false)), outcome)
        assertTrue(g.read(UsbDebugging))
        assertFalse(g.read(WirelessDebugging))
        assertTrue(g.read(DevelopmentSettings))
    }

    @Test
    fun `mengetuk kanal yang aktif mematikannya`() {
        val g = gateway().also { it.write(WirelessDebugging, true) }

        NodevController(g).toggleChannel(DebugChannel.Wireless)

        assertFalse(g.read(WirelessDebugging))
    }

    @Test
    fun `berhasil meminta widget dan tile memperbarui diri dan menghapus error lama`() {
        val g = gateway().also { it.savePersistentError(PersistentError.UsbReadAfterWrite) }

        NodevController(g).toggleChannel(DebugChannel.Usb)

        assertEquals(1, g.surfaceRefreshCount)
        assertNull(g.loadPersistentError())
    }

    @Test
    fun `tidak mengubah snapshot ADB Restore`() {
        val g = gateway().also { it.saveAdbSnapshot(AdbSnapshot(usbDebugging = true)) }

        NodevController(g).toggleChannel(DebugChannel.Usb)

        assertEquals(AdbSnapshot(usbDebugging = true), g.loadAdbSnapshot())
    }

    @Test
    fun `saat Developer Options mati kanal tidak ditulis`() {
        val g = gateway(developerOptions = false)

        val outcome = NodevController(g).toggleChannel(DebugChannel.Usb)

        assertEquals(ToggleOutcome.DeveloperOptionsOff, outcome)
        assertFalse(g.read(UsbDebugging))
    }

    @Test
    fun `tanpa Setup Grant hasilnya NeedsSetup`() {
        val g = gateway().also { it.setupGranted = false }

        assertEquals(ToggleOutcome.NeedsSetup, NodevController(g).toggleChannel(DebugChannel.Usb))
    }

    @Test
    fun `penulisan USB yang diabaikan sistem menjadi Persistent Error khusus USB dan nilai tetap`() {
        val g = gateway().also { it.blockedSettings = setOf(UsbDebugging) }

        val outcome = NodevController(g).toggleChannel(DebugChannel.Usb)

        assertEquals(ToggleOutcome.Failed(PersistentError.UsbReadAfterWrite, DeveloperState(true, false, false)), outcome)
        assertEquals(PersistentError.UsbReadAfterWrite, g.loadPersistentError())
    }

    @Test
    fun `kegagalan Wireless memakai error Wireless`() {
        val g = gateway().also { it.blockedSettings = setOf(WirelessDebugging) }

        val outcome = NodevController(g).toggleChannel(DebugChannel.Wireless) as ToggleOutcome.Failed

        assertEquals(PersistentError.WirelessReadAfterWrite, outcome.error)
    }

    @Test
    fun `saat AAPM aktif kegagalan kanal dilaporkan sebagai AAPM per kanal`() {
        val usb = gateway(aapm = true).also { it.blockedSettings = setOf(UsbDebugging) }
        val wireless = gateway(aapm = true).also { it.blockedSettings = setOf(WirelessDebugging) }

        assertEquals(PersistentError.UsbAapm, (NodevController(usb).toggleChannel(DebugChannel.Usb) as ToggleOutcome.Failed).error)
        assertEquals(
            PersistentError.WirelessAapm,
            (NodevController(wireless).toggleChannel(DebugChannel.Wireless) as ToggleOutcome.Failed).error,
        )
    }

    @Test
    fun `error kanal membawa kanalnya agar Coba lagi tidak membalik Developer Options`() {
        assertEquals(DebugChannel.Usb, PersistentError.UsbReadAfterWrite.channel)
        assertEquals(DebugChannel.Usb, PersistentError.UsbAapm.channel)
        assertEquals(DebugChannel.Wireless, PersistentError.WirelessReadAfterWrite.channel)
        assertEquals(DebugChannel.Wireless, PersistentError.WirelessAapm.channel)
        assertNull(PersistentError.ReadAfterWrite.channel)
        assertNull(PersistentError.ChannelsAapm.channel)
    }
}
