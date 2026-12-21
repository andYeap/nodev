package io.github.andyeap.nodev.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class NodevDialTileBannerTest {

    @get:Rule
    val rule = createComposeRule()

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    @Test
    fun `dial 220dp menampilkan status dan menjadi tombol`() {
        var clicks = 0
        rule.setContent {
            NodevTheme { NodevPowerDial(DialState.On, onClick = { clicks++ }, modifier = Modifier.testTag("dial")) }
        }

        rule.onNodeWithTag("dial")
            .assertWidthIsEqualTo(220.dp).assertHeightIsEqualTo(220.dp)
            .assert(hasRole(Role.Button))
            .performClick()

        rule.onNodeWithText("ON").assertIsDisplayed()
        assertEquals(1, clicks)
    }

    @Test
    fun `dial menampilkan label OFF dan SETUP`() {
        var state by androidx.compose.runtime.mutableStateOf(DialState.Off)
        rule.setContent { NodevTheme { NodevPowerDial(state, onClick = {}) } }

        rule.onNodeWithText("OFF").assertIsDisplayed()
        state = DialState.Setup
        rule.onNodeWithText("SETUP").assertIsDisplayed()
    }

    @Test
    fun `dial mengekspos state description untuk TalkBack`() {
        rule.setContent { NodevTheme { NodevPowerDial(DialState.On, onClick = {}, modifier = Modifier.testTag("dial")) } }

        rule.onNodeWithTag("dial")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Active"))
    }

    @Test
    fun `ubin kanal minimal 132dp bersemantik Switch dan menggabungkan teks`() {
        var received: Boolean? = null
        rule.setContent {
            NodevTheme {
                NodevChannelWidgetTile(
                    title = "USB DEBUG", status = "ON", active = false,
                    onActiveChange = { received = it }, modifier = Modifier.testTag("tile"),
                )
            }
        }

        rule.onNodeWithTag("tile")
            .assertHeightIsAtLeast(132.dp)
            .assert(hasRole(Role.Switch))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off))
            .performClick()

        assertEquals(true, received)
        rule.onNodeWithText("USB DEBUG", substring = true).assertIsDisplayed()
    }

    @Test
    fun `error banner tidak hilang sendiri dan aksi minimal 48dp`() {
        var retries = 0
        var dismissals = 0
        rule.setContent {
            NodevTheme {
                NodevErrorBanner("Perubahan diblokir", onRetry = { retries++ }, onDismiss = { dismissals++ })
            }
        }

        rule.mainClock.advanceTimeBy(60_000)

        rule.onNodeWithText("Perubahan diblokir").assertIsDisplayed()
        rule.onNodeWithText("Try again").assertHeightIsAtLeast(48.dp).performClick()
        rule.onNodeWithText("Dismiss").assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, retries)
        assertEquals(1, dismissals)
    }

    @Test
    @Config(qualifiers = "in")
    fun `aksi error banner berbahasa Indonesia`() {
        rule.setContent { NodevTheme { NodevErrorBanner("x", onRetry = {}, onDismiss = {}) } }

        rule.onNodeWithText("Coba lagi").assertIsDisplayed()
        rule.onNodeWithText("Tutup").assertIsDisplayed()
    }

    @Test
    fun `info banner menampilkan judul dan isi tips OEM`() {
        rule.setContent { NodevTheme { NodevInfoBanner(title = "Realme UI", message = "Matikan permission monitoring") } }

        rule.onNodeWithText("Realme UI").assertIsDisplayed()
        rule.onNodeWithText("Matikan permission monitoring").assertIsDisplayed()
    }
}
