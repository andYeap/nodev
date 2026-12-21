package io.github.andyeap.nodev.core

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Perilaku **Soft Toggle** dan pembacaan **Developer State** lewat [NodevController]. */
class NodevControllerTest {

    @Test
    fun `Developer State awal mencerminkan nilai Settings Global`() {
        val gateway = FakePlatformGateway()
        gateway.write(GlobalSetting.DevelopmentSettings, true)
        gateway.write(GlobalSetting.WirelessDebugging, true)

        val state = NodevController(gateway).readState()

        assertEquals(DeveloperState(developerOptions = true, usbDebugging = false, wirelessDebugging = true), state)
    }

    @Test
    fun `Soft Toggle menyalakan Developer Options lalu mematikannya`() {
        val gateway = FakePlatformGateway()
        val controller = NodevController(gateway)

        val on = controller.toggle()
        assertTrue(on is ToggleOutcome.Applied && on.state.developerOptions)
        assertTrue(gateway.read(GlobalSetting.DevelopmentSettings))

        val off = controller.toggle()
        assertTrue(off is ToggleOutcome.Applied && !off.state.developerOptions)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `Soft Toggle berhasil memicu refresh permukaan dan menghapus Persistent Error lama`() {
        val gateway = FakePlatformGateway()
        gateway.savePersistentError(PersistentError.ReadAfterWrite)

        NodevController(gateway).toggle()

        assertEquals(1, gateway.surfaceRefreshCount)
        assertNull(gateway.loadPersistentError())
    }

    @Test
    fun `tanpa Setup Grant hasilnya NeedsSetup dan nilai tidak berubah`() {
        val gateway = FakePlatformGateway(setupGranted = false)

        val outcome = NodevController(gateway).toggle()

        assertEquals(ToggleOutcome.NeedsSetup, outcome)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `read-after-write gagal menyimpan Persistent Error dan tidak menampilkan status palsu`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)

        val outcome = NodevController(gateway).toggle()

        assertEquals(
            ToggleOutcome.Failed(PersistentError.ReadAfterWrite, DeveloperState(false, false, false)),
            outcome,
        )
        assertEquals(PersistentError.ReadAfterWrite, gateway.loadPersistentError())
        assertEquals(0, gateway.surfaceRefreshCount)
    }

    @Test
    fun `kegagalan saat AAPM aktif dilaporkan sebagai Aapm`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true, advancedProtectionActive = true)

        val outcome = NodevController(gateway).toggle()

        assertTrue(outcome is ToggleOutcome.Failed && outcome.error == PersistentError.Aapm)
        assertEquals(PersistentError.Aapm, gateway.loadPersistentError())
    }
}
