package io.github.andyeap.nodev.ui.setup

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SetupFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private fun app(gateway: FakePlatformGateway, copied: MutableList<String> = mutableListOf()) {
        val holder = HomeStateHolder(gateway) {}
        rule.setContent { NodevTheme { NodevApp(holder, onCopyCommand = { copied += it }) } }
    }

    @Test
    fun `tanpa Setup Grant aplikasi langsung menampilkan layar Setup`() {
        app(FakePlatformGateway(setupGranted = false, manufacturer = "realme"))

        rule.onNodeWithText(GRANT_COMMAND).assertIsDisplayed()
        rule.onNodeWithText("Copy command").assertIsDisplayed()
        rule.onNodeWithText("Check permission").assertIsDisplayed()
        rule.onNodeWithText("Disable permission monitoring", substring = true).assertExists()
    }

    @Test
    fun `Salin perintah menyalin perintah grant yang tepat`() {
        val copied = mutableListOf<String>()
        app(FakePlatformGateway(setupGranted = false), copied)

        rule.onNodeWithText("Copy command").performClick()

        assertEquals(listOf(GRANT_COMMAND), copied)
    }

    @Test
    fun `Cek izin tetap di Setup selama izin belum ada`() {
        app(FakePlatformGateway(setupGranted = false))

        rule.onNodeWithText("Check permission").performClick()

        rule.onNodeWithText(GRANT_COMMAND).assertIsDisplayed()
    }

    @Test
    fun `Cek izin pindah ke Home setelah izin diberikan dari PC`() {
        val gateway = FakePlatformGateway(setupGranted = false)
        app(gateway)

        gateway.setupGranted = true
        rule.onNodeWithText("Check permission").performClick()

        rule.onNodeWithContentDescription("Developer Options").assertIsDisplayed()
        rule.onNodeWithText("NODEV").assertIsDisplayed()
    }

    @Test
    fun `dengan Setup Grant aplikasi langsung menampilkan Home`() {
        app(FakePlatformGateway(setupGranted = true))

        rule.onNodeWithText("NODEV").assertIsDisplayed()
    }
}
