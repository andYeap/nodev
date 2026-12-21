package io.github.andyeap.nodev.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kontrak pembacaan/penulisan Settings.Global lewat seam [PlatformGateway]. */
class PlatformGatewaySettingsTest {

    @Test
    fun `semua kanal Developer State terbaca mati pada perangkat baru`() {
        val gateway = FakePlatformGateway()

        GlobalSetting.entries.forEach { assertFalse(gateway.read(it)) }
    }

    @Test
    fun `tanpa Setup Grant penulisan ditolak dan nilai tidak berubah`() {
        val gateway = FakePlatformGateway(setupGranted = false)

        val result = gateway.write(GlobalSetting.DevelopmentSettings, true)

        assertEquals(WriteResult.NotGranted, result)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `dengan Setup Grant penulisan berhasil dan terbaca kembali`() {
        val gateway = FakePlatformGateway(setupGranted = true)

        val result = gateway.write(GlobalSetting.UsbDebugging, true)

        assertEquals(WriteResult.Written, result)
        assertTrue(gateway.read(GlobalSetting.UsbDebugging))
        assertFalse(gateway.read(GlobalSetting.WirelessDebugging))
    }

    @Test
    fun `pemblokir diam-diam membuat penulisan tampak berhasil tetapi nilai tetap`() {
        val gateway = FakePlatformGateway(setupGranted = true, silentlyBlocksWrites = true)

        val result = gateway.write(GlobalSetting.DevelopmentSettings, true)

        assertEquals(WriteResult.Written, result)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `kunci Settings Global sesuai konstanta Android`() {
        assertEquals("development_settings_enabled", GlobalSetting.DevelopmentSettings.key)
        assertEquals("adb_enabled", GlobalSetting.UsbDebugging.key)
        assertEquals("adb_wifi_enabled", GlobalSetting.WirelessDebugging.key)
    }
}
