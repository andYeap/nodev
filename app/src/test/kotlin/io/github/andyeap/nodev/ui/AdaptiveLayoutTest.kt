package io.github.andyeap.nodev.ui

import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.NodevApp
import io.github.andyeap.nodev.platform.FakePlatformGateway
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Padding horizontal 16.dp di bawah 600.dp dan 24.dp mulai 600.dp; konten maksimal 600.dp. */
@RunWith(RobolectricTestRunner::class)
class AdaptiveLayoutTest {

    @get:Rule
    val rule = createComposeRule()

    private fun openSettings() {
        val holder = HomeStateHolder(FakePlatformGateway()) {}
        rule.setContent { NodevTheme { NodevApp(holder, onCopyCommand = {}) } }
        rule.onNodeWithContentDescription("Settings").performClick()
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun `phone portrait memakai padding 16dp`() {
        openSettings()

        rule.onNodeWithText("Debugging Sync").assertWidthIsEqualTo(360.dp - 32.dp)
    }

    @Test
    @Config(qualifiers = "w599dp-h640dp")
    fun `599dp masih memakai padding 16dp`() {
        openSettings()

        rule.onNodeWithText("Debugging Sync").assertWidthIsEqualTo(599.dp - 32.dp)
    }

    @Test
    @Config(qualifiers = "w700dp-h480dp")
    fun `layar lebar memakai padding 24dp dan konten maksimal 600dp`() {
        openSettings()

        rule.onNodeWithText("Debugging Sync").assertWidthIsEqualTo(600.dp - 48.dp)
    }
}
