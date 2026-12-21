package io.github.andyeap.nodev.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.andyeap.nodev.platform.DebugChannel
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Ubin USB dan Wireless di Home adalah kontrol sungguhan selama Developer Options menyala. */
class HomeChannelHolderTest {

    private var haptics = 0

    private fun holder(gateway: FakePlatformGateway) = HomeStateHolder(gateway) { haptics++ }

    private fun developerOptionsOn() = FakePlatformGateway().also { it.write(GlobalSetting.DevelopmentSettings, true) }

    @Test
    fun `ketuk ubin USB menyalakan USB dengan haptik tanpa mengubah Developer Options`() {
        val holder = holder(developerOptionsOn())

        holder.onChannelClick(DebugChannel.Usb)

        assertTrue(holder.ui.usbDebugging)
        assertEquals(DialState.On, holder.ui.dial)
        assertEquals(1, haptics)
    }

    @Test
    fun `kegagalan kanal menampilkan error khusus kanal tanpa haptik`() {
        val gateway = developerOptionsOn().also { it.blockedSettings = setOf(GlobalSetting.WirelessDebugging) }
        val holder = holder(gateway)

        holder.onChannelClick(DebugChannel.Wireless)

        assertEquals(PersistentError.WirelessReadAfterWrite, holder.ui.error)
        assertFalse(holder.ui.wirelessDebugging)
        assertEquals(0, haptics)
    }

    @Test
    fun `Coba lagi pada error kanal mengulang kanal itu dan tidak membalik Developer Options`() {
        val gateway = developerOptionsOn().also { it.blockedSettings = setOf(GlobalSetting.UsbDebugging) }
        val holder = holder(gateway)
        holder.onChannelClick(DebugChannel.Usb)
        gateway.blockedSettings = emptySet()

        holder.onRetryClick()

        assertTrue(holder.ui.usbDebugging)
        assertEquals(DialState.On, holder.ui.dial)
        assertNull(holder.ui.error)
        assertEquals(1, haptics)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HomeChannelScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun home(ui: HomeUiState, onChannelToggle: (DebugChannel) -> Unit = {}) {
        rule.setContent { NodevTheme { HomeScreen(ui, {}, {}, {}, {}, onChannelToggle) } }
    }

    @Test
    fun `ubin kanal aktif saat Developer Options menyala dan mengirim kanalnya`() {
        val toggled = mutableListOf<DebugChannel>()
        home(HomeUiState(DialState.On, usbDebugging = false, wirelessDebugging = false, error = null)) { toggled += it }

        rule.onNodeWithText("USB DEBUG").assertIsEnabled().performClick()
        rule.onNodeWithText("WIRELESS").assertIsEnabled().performClick()

        assertEquals(listOf(DebugChannel.Usb, DebugChannel.Wireless), toggled)
    }

    @Test
    fun `ubin kanal nonaktif saat Developer Options mati`() {
        home(HomeUiState(DialState.Off, usbDebugging = false, wirelessDebugging = false, error = null))

        rule.onNodeWithText("USB DEBUG").assertIsNotEnabled()
        rule.onNodeWithText("WIRELESS").assertIsNotEnabled()
    }

    @Test
    fun `error kanal menyebut USB atau Wireless`() {
        home(HomeUiState(DialState.On, false, false, PersistentError.UsbReadAfterWrite))
        rule.onNodeWithText("Android did not change USB Debugging. It kept its old value.").assertIsDisplayed()
    }

    @Test
    fun `error Wireless menyebut Wireless Debugging`() {
        home(HomeUiState(DialState.On, false, false, PersistentError.WirelessReadAfterWrite))
        rule.onNodeWithText("Android did not change Wireless Debugging. It kept its old value.").assertIsDisplayed()
    }

    @Test
    fun `error AAPM menyebut langkah berikutnya`() {
        home(HomeUiState(DialState.Off, false, false, PersistentError.Aapm))
        rule.onNodeWithText(
            "Advanced Protection Mode blocked this change. Turn it off in your device's security settings, then try again.",
        ).assertIsDisplayed()
    }

    @Test
    fun `error AAPM per kanal memakai pesan AAPM yang sama`() {
        home(HomeUiState(DialState.On, false, false, PersistentError.UsbAapm))
        rule.onNodeWithText("Advanced Protection Mode blocked this change.", substring = true).assertIsDisplayed()
    }
}
