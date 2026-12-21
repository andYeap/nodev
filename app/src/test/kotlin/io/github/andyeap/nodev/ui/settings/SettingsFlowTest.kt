package io.github.andyeap.nodev.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.NodevPolicy
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private var openedDeveloperOptions = 0

    private fun app(gateway: FakePlatformGateway) {
        val holder = HomeStateHolder(gateway) {}
        rule.setContent {
            NodevTheme {
                NodevApp(holder, onCopyCommand = {}, onOpenDeveloperOptions = { openedDeveloperOptions++ })
            }
        }
    }

    @Test
    fun `tombol gear di Home membuka Pengaturan dan Kembali menutupnya`() {
        app(FakePlatformGateway())

        rule.onNodeWithContentDescription("Settings").performClick()
        rule.onNodeWithText("Debugging Sync").assertIsDisplayed()

        rule.onNodeWithContentDescription("Back").performClick()
        rule.onNodeWithText("NODEV").assertIsDisplayed()
    }

    @Test
    fun `Pengaturan menampilkan kebijakan aktual dan menyimpan perubahannya`() {
        val gateway = FakePlatformGateway()
        app(gateway)
        rule.onNodeWithContentDescription("Settings").performClick()

        rule.onNodeWithText("Debugging Sync").performClick()
        rule.onNodeWithText("ADB Restore").performClick()

        assertEquals(NodevPolicy(debuggingSync = false, adbRestore = true), gateway.loadPolicy())
    }

    @Test
    fun `Pengaturan menampilkan status Setup Grant dan kartu Full Reset`() {
        app(FakePlatformGateway())
        rule.onNodeWithContentDescription("Settings").performClick()

        rule.onNodeWithText("Setup Grant", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Granted", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Full Reset", substring = true).assertExists()
        rule.onNodeWithText("Open Developer Options").performScrollTo().performClick()

        assertEquals(1, openedDeveloperOptions)
    }
}
