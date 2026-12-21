package io.github.andyeap.nodev.core

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting.DevelopmentSettings
import io.github.andyeap.nodev.platform.GlobalSetting.UsbDebugging
import io.github.andyeap.nodev.platform.GlobalSetting.WirelessDebugging
import io.github.andyeap.nodev.platform.AdbSnapshot
import io.github.andyeap.nodev.platform.NodevPolicy
import io.github.andyeap.nodev.platform.PersistentError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kombinasi kebijakan **Debugging Sync** dan **ADB Restore** pada **Soft Toggle**. */
class NodevControllerPolicyTest {

    private fun gateway(
        policy: NodevPolicy,
        usb: Boolean = true,
        wireless: Boolean = true,
        blocked: Boolean = false,
    ) = FakePlatformGateway().also {
        it.write(DevelopmentSettings, true)
        it.write(UsbDebugging, usb)
        it.write(WirelessDebugging, wireless)
        it.savePolicy(policy)
        if (blocked) it.silentlyBlocksWrites = true
    }

    @Test
    fun `Debugging Sync aktif mematikan USB dan Wireless saat OFF`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = false))

        NodevController(g).toggle()

        assertFalse(g.read(DevelopmentSettings))
        assertFalse(g.read(UsbDebugging))
        assertFalse(g.read(WirelessDebugging))
    }

    @Test
    fun `Debugging Sync nonaktif membiarkan USB dan Wireless`() {
        val g = gateway(NodevPolicy(debuggingSync = false, adbRestore = false))

        NodevController(g).toggle()

        assertFalse(g.read(DevelopmentSettings))
        assertTrue(g.read(UsbDebugging))
        assertTrue(g.read(WirelessDebugging))
    }

    @Test
    fun `ADB Restore memulihkan USB tetapi tidak pernah Wireless saat ON kembali`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true))
        val controller = NodevController(g)

        controller.toggle()
        assertEquals(AdbSnapshotProbe.usb(g), true)
        controller.toggle()

        assertTrue(g.read(DevelopmentSettings))
        assertTrue(g.read(UsbDebugging))
        assertFalse(g.read(WirelessDebugging))
        assertNull(g.loadAdbSnapshot())
    }

    @Test
    fun `ADB Restore tidak menyalakan USB yang sebelumnya mati`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true), usb = false)
        val controller = NodevController(g)

        controller.toggle()
        controller.toggle()

        assertTrue(g.read(DevelopmentSettings))
        assertFalse(g.read(UsbDebugging))
    }

    @Test
    fun `tanpa ADB Restore USB tetap mati setelah ON kembali`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = false))
        val controller = NodevController(g)

        controller.toggle()
        controller.toggle()

        assertFalse(g.read(UsbDebugging))
        assertNull(g.loadAdbSnapshot())
    }

    @Test
    fun `OFF yang gagal tidak menyimpan snapshot`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true), blocked = true)

        NodevController(g).toggle()

        assertNull(g.loadAdbSnapshot())
        assertTrue(g.read(UsbDebugging))
    }

    @Test
    fun `kanal debugging yang gagal dimatikan dilaporkan sebagai Persistent Error`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = false))
        g.blockedSettings = setOf(UsbDebugging)

        val outcome = NodevController(g).toggle()

        assertEquals(
            ToggleOutcome.Failed(PersistentError.ChannelsReadAfterWrite, DeveloperState(false, true, false)),
            outcome,
        )
        assertEquals(PersistentError.ChannelsReadAfterWrite, g.loadPersistentError())
    }

    @Test
    fun `Sync nonaktif dengan ADB Restore aktif membiarkan USB dan Wireless setelah OFF lalu ON`() {
        val g = gateway(NodevPolicy(debuggingSync = false, adbRestore = true))
        val controller = NodevController(g)

        controller.toggle()
        controller.toggle()

        assertTrue(g.read(DevelopmentSettings))
        assertTrue(g.read(UsbDebugging))
        assertTrue(g.read(WirelessDebugging))
    }

    @Test
    fun `ADB Restore tidak menimpa USB Debugging yang dinyalakan pengguna setelah OFF`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true), usb = false)
        val controller = NodevController(g)

        controller.toggle()
        g.write(UsbDebugging, true) // pengguna menyalakan sendiri saat Developer Options mati
        controller.toggle()

        assertTrue(g.read(UsbDebugging))
    }

    @Test
    fun `kegagalan kanal saat OFF memanggil refresh surface sekali dan menyimpan snapshot`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true))
        g.blockedSettings = setOf(UsbDebugging)

        NodevController(g).toggle()

        assertEquals(1, g.surfaceRefreshCount)
        assertEquals(AdbSnapshot(usbDebugging = true), g.loadAdbSnapshot())
    }

    @Test
    fun `retryChannels menyelesaikan kanal tanpa membalik Developer Options setelah OFF gagal sebagian`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true))
        g.blockedSettings = setOf(UsbDebugging)
        val controller = NodevController(g)
        controller.toggle()
        g.blockedSettings = emptySet()

        val outcome = controller.retryChannels()

        assertEquals(ToggleOutcome.Applied(DeveloperState(false, false, false)), outcome)
        assertFalse(g.read(DevelopmentSettings))
        assertNull(g.loadPersistentError())
        assertEquals(AdbSnapshot(usbDebugging = true), g.loadAdbSnapshot())
    }

    @Test
    fun `restore USB yang gagal mempertahankan snapshot dan retryChannels memulihkannya`() {
        val g = gateway(NodevPolicy(debuggingSync = true, adbRestore = true))
        val controller = NodevController(g)
        controller.toggle() // OFF: snapshot USB=true, kanal mati
        g.blockedSettings = setOf(UsbDebugging)

        val failed = controller.toggle() // ON: restore USB gagal

        assertEquals(ToggleOutcome.Failed(PersistentError.ChannelsReadAfterWrite, DeveloperState(true, false, false)), failed)
        assertEquals(AdbSnapshot(usbDebugging = true), g.loadAdbSnapshot())

        g.blockedSettings = emptySet()
        val retried = controller.retryChannels()

        assertEquals(ToggleOutcome.Applied(DeveloperState(true, true, false)), retried)
        assertNull(g.loadAdbSnapshot())
        assertNull(g.loadPersistentError())
    }

    @Test
    fun `kegagalan kanal dengan Advanced Protection aktif disimpan sebagai ChannelsAapm`() {
        val g = FakePlatformGateway(advancedProtectionActive = true).also {
            it.write(DevelopmentSettings, true)
            it.write(UsbDebugging, true)
            it.savePolicy(NodevPolicy(debuggingSync = true, adbRestore = false))
            it.blockedSettings = setOf(UsbDebugging)
        }

        val outcome = NodevController(g).toggle()

        assertEquals(PersistentError.ChannelsAapm, (outcome as ToggleOutcome.Failed).error)
        assertEquals(PersistentError.ChannelsAapm, g.loadPersistentError())
    }

    @Test
    fun `retryChannels tanpa Setup Grant meminta Setup`() {
        val g = FakePlatformGateway(setupGranted = false)

        assertEquals(ToggleOutcome.NeedsSetup, NodevController(g).retryChannels())
    }

    private object AdbSnapshotProbe {
        fun usb(g: FakePlatformGateway): Boolean? = g.loadAdbSnapshot()?.usbDebugging
    }
}
