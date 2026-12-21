package io.github.andyeap.nodev.ui.home

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class HomeWirelessPeerUiTest {

    @get:Rule
    val rule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun render(ui: HomeUiState, fontScale: Float = 1f) {
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                NodevTheme {
                    HomeScreen(
                        ui = ui,
                        onToggle = {},
                        onRetry = {},
                        onDismissError = {},
                        onOpenSettings = {},
                    )
                }
            }
        }
    }

    @Test
    fun `ubin WIRELESS menampilkan Off saat mati dengan stateDescription lengkap`() {
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = false,
                wirelessDebugging = false,
                error = null,
                wirelessConnection = WirelessConnectionState.Off,
            ),
        )

        val wirelessTitle = context.getString(R.string.channel_wireless)
        val offText = context.getString(R.string.tile_state_off)
        rule.onNodeWithText(wirelessTitle)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, offText))
        rule.onNodeWithText(offText, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `ubin WIRELESS menampilkan On saat aktif tanpa peer`() {
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = false,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.Active,
            ),
        )

        val wirelessTitle = context.getString(R.string.channel_wireless)
        val onText = context.getString(R.string.tile_state_on)
        rule.onNodeWithText(wirelessTitle)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, onText))
        rule.onNodeWithText(onText, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `ubin WIRELESS menampilkan nama PC dan stateDescription TalkBack saat terhubung`() {
        val host = "work-laptop"
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = true,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.Connected(host),
            ),
        )

        val wirelessTitle = context.getString(R.string.channel_wireless)
        val expectedState = context.getString(R.string.wireless_state_connected, host)
        rule.onNodeWithText(wirelessTitle)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expectedState))
        rule.onNodeWithText(host, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `hostname panjang tetap 1 baris dengan ellipsis dan tinggi ubin sama dengan USB DEBUG`() {
        val longHost = "very-long-workstation-hostname-for-wireless-adb-testing"
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = true,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.Connected(longHost),
            ),
        )

        val usbBounds = rule.onNodeWithText(context.getString(R.string.channel_usb)).getBoundsInRoot()
        val wirelessBounds = rule.onNodeWithText(context.getString(R.string.channel_wireless)).getBoundsInRoot()
        assertEquals(usbBounds.height.value, wirelessBounds.height.value, 1f)

        val layoutResults = mutableListOf<TextLayoutResult>()
        val ok = rule.onNodeWithText(longHost, useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult]
            .action?.invoke(layoutResults) ?: false
        assertTrue("GetTextLayoutResult harus berhasil", ok)
        assertEquals(1, layoutResults.first().lineCount)
        assertEquals(TextOverflow.Ellipsis, layoutResults.first().layoutInput.overflow)
        assertTrue("hostname panjang harus overflow di layar phone", layoutResults.first().hasVisualOverflow)
    }

    @Test
    fun `tinggi ubin WIRELESS tetap sama dengan USB DEBUG pada font scale 200 persen`() {
        val longHost = "very-long-workstation-hostname-for-wireless-adb-testing"
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = false,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.Connected(longHost),
            ),
            fontScale = 2f,
        )

        val usbBounds = rule.onNodeWithText(context.getString(R.string.channel_usb)).getBoundsInRoot()
        val wirelessBounds = rule.onNodeWithText(context.getString(R.string.channel_wireless)).getBoundsInRoot()
        assertEquals(usbBounds.height.value, wirelessBounds.height.value, 1f)

        val layoutResults = mutableListOf<TextLayoutResult>()
        rule.onNodeWithText(longHost, useUnmergedTree = true)
            .fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult]
            .action?.invoke(layoutResults)
        assertEquals(1, layoutResults.first().lineCount)
    }

    @Test
    @Config(qualifiers = "in")
    fun `label koneksi WIRELESS berbahasa Indonesia lengkap`() {
        val host = "laptop-kantor"
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = false,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.Connected(host),
            ),
        )

        val wirelessTitle = context.getString(R.string.channel_wireless)
        val expectedState = context.getString(R.string.wireless_state_connected, host)
        assertTrue("resource ID harus berbahasa Indonesia", expectedState.contains(host))
        rule.onNodeWithText(wirelessTitle)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, expectedState))
    }

    @Test
    fun `ubin WIRELESS menampilkan Connected saat ConnectedGeneric`() {
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = false,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.ConnectedGeneric,
            ),
        )

        val wirelessTitle = context.getString(R.string.channel_wireless)
        val connectedText = context.getString(R.string.wireless_state_connected_generic)
        rule.onNodeWithText(wirelessTitle)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, connectedText))
        rule.onNodeWithText(connectedText, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "in-w360dp-h800dp")
    fun `ubin WIRELESS menampilkan Terhubung saat ConnectedGeneric berbahasa Indonesia`() {
        render(
            HomeUiState(
                dial = DialState.On,
                usbDebugging = false,
                wirelessDebugging = true,
                error = null,
                wirelessConnection = WirelessConnectionState.ConnectedGeneric,
            ),
        )

        val wirelessTitle = context.getString(R.string.channel_wireless)
        val connectedText = context.getString(R.string.wireless_state_connected_generic)
        assertEquals("Terhubung", connectedText)
        rule.onNodeWithText(wirelessTitle)
            .assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, connectedText))
        rule.onNodeWithText(connectedText, useUnmergedTree = true).assertIsDisplayed()
    }
}
