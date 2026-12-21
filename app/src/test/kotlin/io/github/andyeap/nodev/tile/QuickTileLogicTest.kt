package io.github.andyeap.nodev.tile

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickTileLogicTest {

    private fun on(gateway: FakePlatformGateway, usb: Boolean = false, wireless: Boolean = false) {
        gateway.write(GlobalSetting.DevelopmentSettings, true)
        gateway.write(GlobalSetting.UsbDebugging, usb)
        gateway.write(GlobalSetting.WirelessDebugging, wireless)
    }

    @Test
    fun `status tile mencerminkan Developer State`() {
        val off = FakePlatformGateway()
        val onOnly = FakePlatformGateway().also { on(it) }
        val onAdb = FakePlatformGateway().also { on(it, usb = true) }
        val onWifi = FakePlatformGateway().also { on(it, wireless = true) }
        val noGrant = FakePlatformGateway(setupGranted = false)

        assertEquals(TileStatus.Off, QuickTileLogic(off).status())
        assertEquals(TileStatus.On, QuickTileLogic(onOnly).status())
        assertEquals(TileStatus.OnWithAdb, QuickTileLogic(onAdb).status())
        assertEquals(TileStatus.OnWithAdb, QuickTileLogic(onWifi).status())
        assertEquals(TileStatus.NeedsSetup, QuickTileLogic(noGrant).status())
    }

    @Test
    fun `terbuka kunci ketukan langsung menjalankan Soft Toggle`() {
        val gateway = FakePlatformGateway()

        QuickTileLogic(gateway).onClick(locked = false, unlockAndRun = { error("tidak boleh dipakai") }, openSetup = {})

        assertTrue(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `terkunci arah ON selalu lewat unlockAndRun`() {
        val gateway = FakePlatformGateway()
        var pending: (() -> Unit)? = null

        QuickTileLogic(gateway).onClick(locked = true, unlockAndRun = { pending = it }, openSetup = {})

        assertFalse("belum boleh berubah sebelum perangkat dibuka", gateway.read(GlobalSetting.DevelopmentSettings))
        pending!!.invoke()
        assertTrue(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `terkunci arah OFF juga selalu lewat unlockAndRun`() {
        val gateway = FakePlatformGateway().also { on(it) }
        var pending: (() -> Unit)? = null

        QuickTileLogic(gateway).onClick(locked = true, unlockAndRun = { pending = it }, openSetup = {})

        assertTrue(gateway.read(GlobalSetting.DevelopmentSettings))
        pending!!.invoke()
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `tanpa Setup Grant ketukan membuka Setup dan tidak menulis`() {
        val gateway = FakePlatformGateway(setupGranted = false)
        var setupOpened = 0

        QuickTileLogic(gateway).onClick(locked = false, unlockAndRun = { it() }, openSetup = { setupOpened++ })

        assertEquals(1, setupOpened)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `kegagalan toggle dari tile disimpan sebagai Persistent Error`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)

        QuickTileLogic(gateway).onClick(locked = false, unlockAndRun = { it() }, openSetup = {})

        assertEquals(PersistentError.ReadAfterWrite, gateway.loadPersistentError())
    }
}
