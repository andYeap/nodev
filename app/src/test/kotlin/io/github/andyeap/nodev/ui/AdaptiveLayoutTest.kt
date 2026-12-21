package io.github.andyeap.nodev.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertWidthIsEqualTo
import io.github.andyeap.nodev.ui.components.NodevScreen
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

    @Test
    @Config(qualifiers = "w600dp-h480dp")
    fun `breakpoint dihitung dari lebar window sebelum inset`() {
        rule.setContent {
            NodevTheme {
                NodevScreen(insets = WindowInsets(left = 16.dp, right = 16.dp)) {
                    Box(Modifier.fillMaxWidth().height(10.dp).testTag("content"))
                }
            }
        }

        // window 600dp: inset 16+16, lalu padding 24+24
        rule.onNodeWithTag("content").assertWidthIsEqualTo(600.dp - 32.dp - 48.dp)
    }
}
