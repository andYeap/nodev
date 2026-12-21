package io.github.andyeap.nodev.core

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting.DevelopmentSettings
import io.github.andyeap.nodev.platform.GlobalSetting.UsbDebugging
import io.github.andyeap.nodev.platform.GlobalSetting.WirelessDebugging
import io.github.andyeap.nodev.platform.NodevPolicy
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
            ToggleOutcome.Failed(io.github.andyeap.nodev.platform.PersistentError.ReadAfterWrite, DeveloperState(false, true, false)),
            outcome,
        )
        assertEquals(io.github.andyeap.nodev.platform.PersistentError.ReadAfterWrite, g.loadPersistentError())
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

    private object AdbSnapshotProbe {
        fun usb(g: FakePlatformGateway): Boolean? = g.loadAdbSnapshot()?.usbDebugging
    }
}
