package io.github.andyeap.nodev.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kontrak status perangkat, penyimpanan kebijakan, dan pemicu refresh lewat [PlatformGateway]. */
class PlatformGatewayStateTest {

    @Test
    fun `Setup Grant konsisten dengan hasil penulisan`() {
        val granted = FakePlatformGateway(setupGranted = true)
        val missing = FakePlatformGateway(setupGranted = false)

        assertTrue(granted.hasSetupGrant())
        assertFalse(missing.hasSetupGrant())
    }

    @Test
    fun `AAPM dan produsen perangkat dilaporkan apa adanya`() {
        val gateway = FakePlatformGateway(advancedProtectionActive = true, manufacturer = "realme")

        assertTrue(gateway.isAdvancedProtectionActive())
        assertEquals("realme", gateway.manufacturer())
    }

    @Test
    fun `kebijakan default Debugging Sync nyala dan ADB Restore mati`() {
        val policy = FakePlatformGateway().loadPolicy()

        assertEquals(NodevPolicy(debuggingSync = true, adbRestore = false), policy)
    }

    @Test
    fun `kebijakan yang disimpan terbaca kembali`() {
        val gateway = FakePlatformGateway()

        gateway.savePolicy(NodevPolicy(debuggingSync = false, adbRestore = true))

        assertEquals(NodevPolicy(debuggingSync = false, adbRestore = true), gateway.loadPolicy())
    }

    @Test
    fun `snapshot ADB Restore bisa disimpan lalu dihapus`() {
        val gateway = FakePlatformGateway()
        assertNull(gateway.loadAdbSnapshot())

        gateway.saveAdbSnapshot(AdbSnapshot(usbDebugging = true))
        assertEquals(AdbSnapshot(usbDebugging = true), gateway.loadAdbSnapshot())

        gateway.clearAdbSnapshot()
        assertNull(gateway.loadAdbSnapshot())
    }

    @Test
    fun `Persistent Error bertahan sampai dihapus eksplisit`() {
        val gateway = FakePlatformGateway()
        assertNull(gateway.loadPersistentError())

        gateway.savePersistentError(PersistentError.Aapm)
        assertEquals(PersistentError.Aapm, gateway.loadPersistentError())
        assertEquals(PersistentError.Aapm, gateway.loadPersistentError())

        gateway.clearPersistentError()
        assertNull(gateway.loadPersistentError())
    }

    @Test
    fun `permintaan refresh Widget dan QS Tile tercatat`() {
        val gateway = FakePlatformGateway()
        assertEquals(0, gateway.surfaceRefreshCount)

        gateway.requestSurfaceRefresh()
        gateway.requestSurfaceRefresh()

        assertEquals(2, gateway.surfaceRefreshCount)
    }
}
