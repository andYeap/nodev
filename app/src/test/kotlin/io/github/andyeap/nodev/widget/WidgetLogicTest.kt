package io.github.andyeap.nodev.widget

import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetLogicTest {

    @Test
    fun `model widget mencerminkan Developer State`() {
        val gateway = FakePlatformGateway()
        val logic = WidgetLogic(gateway)
        assertEquals(WidgetModel(WidgetVisual.Off, adbOn = false), logic.model())

        gateway.write(GlobalSetting.DevelopmentSettings, true)
        gateway.write(GlobalSetting.UsbDebugging, true)
        assertEquals(WidgetModel(WidgetVisual.On, adbOn = true), logic.model())

        assertEquals(WidgetModel(WidgetVisual.Setup, adbOn = false), WidgetLogic(FakePlatformGateway(setupGranted = false)).model())
    }

    @Test
    fun `ketukan pada tampilan stale membaca state aktual lalu membaliknya`() {
        val gateway = FakePlatformGateway()
        val logic = WidgetLogic(gateway)
        val staleModel = logic.model() // widget masih menampilkan OFF
        assertEquals(WidgetVisual.Off, staleModel.visual)

        gateway.write(GlobalSetting.DevelopmentSettings, true) // berubah dari luar

        val feedback = logic.onTap()

        assertEquals(TapFeedback.Toggled(on = false), feedback)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `ketukan dari OFF menyalakan dan memberi umpan balik ON`() {
        val gateway = FakePlatformGateway()

        val feedback = WidgetLogic(gateway).onTap()

        assertEquals(TapFeedback.Toggled(on = true), feedback)
        assertTrue(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `tanpa Setup Grant ketukan meminta Setup dan tidak menulis`() {
        val gateway = FakePlatformGateway(setupGranted = false)

        val feedback = WidgetLogic(gateway).onTap()

        assertEquals(TapFeedback.NeedsSetup, feedback)
        assertFalse(gateway.read(GlobalSetting.DevelopmentSettings))
    }

    @Test
    fun `kegagalan tulis dari widget disimpan sebagai Persistent Error`() {
        val gateway = FakePlatformGateway(silentlyBlocksWrites = true)

        val feedback = WidgetLogic(gateway).onTap()

        assertEquals(TapFeedback.Failed, feedback)
        assertEquals(PersistentError.ReadAfterWrite, gateway.loadPersistentError())
    }
}
