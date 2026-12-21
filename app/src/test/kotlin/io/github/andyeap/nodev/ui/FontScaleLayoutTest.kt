package io.github.andyeap.nodev.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Font 200% (`DESIGN.md` bagian 9): teks dial tetap di dalam lingkaran dan aksi tidak terpotong. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class FontScaleLayoutTest {

    @get:Rule
    val rule = createComposeRule()

    private fun launch(gateway: FakePlatformGateway, fontScale: Float) {
        val holder = HomeStateHolder(gateway) {}
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                NodevTheme { NodevApp(holder, onCopyCommand = {}) }
            }
        }
    }

    @Test
    fun `status dial tetap di dalam lingkaran pada font 200 persen`() {
        launch(FakePlatformGateway(setupGranted = false), fontScale = 2f)

        val dial = rule.onNodeWithContentDescription("Check permission").getBoundsInRoot()
        val status = rule.onNodeWithText("SETUP", useUnmergedTree = true).getBoundsInRoot()

        assertTrue("teks ${status.width} vs dial ${dial.width}", status.width <= dial.width * 0.8f)
    }

    @Test
    fun `aksi banner error tidak menyusut atau terpotong pada font 200 persen`() {
        val gateway = FakePlatformGateway().also { it.savePersistentError(PersistentError.Aapm) }
        launch(gateway, fontScale = 2f)

        listOf("Try again", "Dismiss").forEach { label ->
            val bounds = rule.onNodeWithText(label).getBoundsInRoot()
            assertTrue("$label tinggi ${bounds.height}", bounds.height <= 100.dp)
            assertTrue("$label kanan ${bounds.right}", bounds.right <= 360.dp - 16.dp)
        }
    }

    @Test
    fun `aksi Setup tidak menyusut pada font 200 persen`() {
        launch(FakePlatformGateway(setupGranted = false), fontScale = 2f)

        listOf("Copy command", "Check permission").forEach { label ->
            val bounds = rule.onNodeWithText(label).getBoundsInRoot()
            assertTrue("$label tinggi ${bounds.height}", bounds.height <= 100.dp)
        }
    }
}
