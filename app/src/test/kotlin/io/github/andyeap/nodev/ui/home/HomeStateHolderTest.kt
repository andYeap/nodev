package io.github.andyeap.nodev.ui.home

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.components.DialState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeStateHolderTest {

    private var haptics = 0

    private fun holder(gateway: FakePlatformGateway) = HomeStateHolder(gateway) { haptics++ }

    @Test
    fun `awal membaca Developer State aktual`() {
        val gateway = FakePlatformGateway()
        gateway.write(GlobalSetting.DevelopmentSettings, true)
        gateway.write(GlobalSetting.UsbDebugging, true)

        val ui = holder(gateway).ui

        assertEquals(DialState.On, ui.dial)
        assertTrue(ui.usbDebugging)
        assertFalse(ui.wirelessDebugging)
    }

    @Test
    fun `ketuk dial menyalakan dan mematikan dengan haptik saat berhasil`() {
        val holder = holder(FakePlatformGateway())

        holder.onDialClick()
        assertEquals(DialState.On, holder.ui.dial)
        holder.onDialClick()
        assertEquals(DialState.Off, holder.ui.dial)

        assertEquals(2, haptics)
    }

    @Test
    fun `tanpa Setup Grant dial menampilkan SETUP tanpa haptik`() {
        val holder = holder(FakePlatformGateway(setupGranted = false))
        assertEquals(DialState.Setup, holder.ui.dial)

        holder.onDialClick()

        assertEquals(DialState.Setup, holder.ui.dial)
        assertEquals(0, haptics)
    }

    @Test
    fun `read-after-write gagal tidak menampilkan status palsu dan memunculkan error`() {
        val holder = holder(FakePlatformGateway(silentlyBlocksWrites = true))

        holder.onDialClick()

        assertEquals(DialState.Off, holder.ui.dial)
        assertEquals(PersistentError.ReadAfterWrite, holder.ui.error)
        assertEquals(0, haptics)
    }

    @Test
    fun `error bertahan setelah dibuat ulang dan hilang saat ditutup`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)
        holder(gateway).onDialClick()

        val reopened = holder(gateway)
        assertEquals(PersistentError.ReadAfterWrite, reopened.ui.error)

        reopened.onDismissError()
        assertNull(reopened.ui.error)
    }

    @Test
    fun `Coba lagi setelah kegagalan kanal tidak membalik Developer Options`() {
        val gateway = FakePlatformGateway().also {
            it.write(GlobalSetting.DevelopmentSettings, true)
            it.write(GlobalSetting.UsbDebugging, true)
            it.blockedSettings = setOf(GlobalSetting.UsbDebugging)
        }
        val holder = holder(gateway)
        holder.onDialClick() // OFF: Developer Options mati, USB gagal dimatikan
        assertEquals(PersistentError.ChannelsReadAfterWrite, holder.ui.error)
        gateway.blockedSettings = emptySet()

        holder.onRetryClick()

        assertEquals(DialState.Off, holder.ui.dial)
        assertEquals(false, holder.ui.usbDebugging)
        assertNull(holder.ui.error)
    }

    @Test
    fun `Coba lagi setelah kegagalan inti menjalankan toggle lagi`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)
        val holder = holder(gateway)
        holder.onDialClick()
        assertEquals(PersistentError.ReadAfterWrite, holder.ui.error)
        gateway.silentlyBlocksWrites = false

        holder.onRetryClick()

        assertEquals(DialState.On, holder.ui.dial)
        assertNull(holder.ui.error)
    }
}
