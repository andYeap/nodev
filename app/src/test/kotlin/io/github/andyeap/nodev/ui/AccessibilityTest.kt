package io.github.andyeap.nodev.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    private fun launch(gateway: FakePlatformGateway, fontScale: Float = 1f) {
        val holder = HomeStateHolder(gateway) {}
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                NodevTheme { NodevApp(holder, onCopyCommand = {}) }
            }
        }
    }

    @Test
    fun `tombol ikon Pengaturan dan Kembali minimal 48dp`() {
        launch(FakePlatformGateway())

        rule.onNodeWithContentDescription("Settings").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
        rule.onNodeWithContentDescription("Back").assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun `baris switch Pengaturan minimal 48dp`() {
        launch(FakePlatformGateway())
        rule.onNodeWithContentDescription("Settings").performClick()

        rule.onNodeWithText("Debugging Sync").assertHeightIsAtLeast(48.dp)
        rule.onNodeWithText("ADB Restore").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun `font scaling 200 persen semua layar tetap bisa dijangkau lewat scroll`() {
        launch(FakePlatformGateway(), fontScale = 2f)
        rule.onNodeWithContentDescription("Developer Options").performScrollTo().assertHeightIsAtLeast(200.dp)
        rule.onNodeWithContentDescription("Settings").performClick()

        rule.onNodeWithText("Open Developer Options").performScrollTo().assertHeightIsAtLeast(52.dp)
    }

    @Test
    fun `font scaling 200 persen layar Setup menjangkau aksi dan tips`() {
        launch(FakePlatformGateway(setupGranted = false), fontScale = 2f)

        rule.onNodeWithText("Copy command").performScrollTo().assertHeightIsAtLeast(52.dp)
        rule.onNodeWithText("Check permission").performScrollTo().assertHeightIsAtLeast(52.dp)
        rule.onNodeWithText("ADB SETUP").performScrollTo().assertHeightIsAtLeast(0.dp)
    }
}
