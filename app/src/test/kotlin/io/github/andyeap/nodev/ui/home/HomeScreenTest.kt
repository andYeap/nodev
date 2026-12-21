package io.github.andyeap.nodev.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class HomeScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `Home menampilkan brand dial dan dua ubin kanal`() {
        rule.setContent {
            NodevTheme {
                HomeScreen(HomeUiState(DialState.On, usbDebugging = true, wirelessDebugging = false, error = null), {}, {}, {}, {})
            }
        }

        rule.onNodeWithText("NODEV").assertIsDisplayed()
        rule.onNodeWithContentDescription("Developer Options").assertIsDisplayed()
        rule.onNodeWithText("USB DEBUG", substring = true).assertIsDisplayed()
        rule.onNodeWithText("WIRELESS", substring = true).assertIsDisplayed()
    }

    @Test
    fun `ketuk dial memanggil onToggle`() {
        var toggles = 0
        rule.setContent {
            NodevTheme { HomeScreen(HomeUiState(DialState.Off, false, false, null), { toggles++ }, {}, {}, {}) }
        }

        rule.onNodeWithContentDescription("Developer Options").performClick()

        assertEquals(1, toggles)
    }

    @Test
    fun `error persisten tampil dengan aksi Coba lagi dan Tutup`() {
        var dismissed = 0
        rule.setContent {
            NodevTheme {
                HomeScreen(HomeUiState(DialState.Off, false, false, PersistentError.Aapm), {}, {}, { dismissed++ }, {})
            }
        }

        rule.onNodeWithText("Try again").assertIsDisplayed()
        rule.onNodeWithText("Dismiss").performClick()
        assertEquals(1, dismissed)
    }

    @Test
    fun `kegagalan kanal menampilkan pesan kanal dan Coba lagi memakai aksi retry bukan toggle`() {
        var toggles = 0
        var retries = 0
        rule.setContent {
            NodevTheme {
                HomeScreen(
                    HomeUiState(DialState.On, false, false, PersistentError.ChannelsReadAfterWrite),
                    { toggles++ }, { retries++ }, {}, {},
                )
            }
        }

        rule.onNodeWithText("Developer Options changed, but USB or Wireless Debugging did not follow. Try again to finish.")
            .assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()

        assertEquals(0, toggles)
        assertEquals(1, retries)
    }
}
