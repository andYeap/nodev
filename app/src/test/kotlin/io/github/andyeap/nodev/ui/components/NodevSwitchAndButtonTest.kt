package io.github.andyeap.nodev.ui.components

import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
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

@RunWith(RobolectricTestRunner::class)
class NodevSwitchAndButtonTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `switch mengekspos Role Switch dan state toggle`() {
        rule.setContent {
            NodevTheme { NodevSwitch(checked = true, onCheckedChange = {}, modifier = androidx.compose.ui.Modifier.testTag("sw")) }
        }

        rule.onNodeWithTag("sw")
            .assert(androidx.compose.ui.test.SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assert(androidx.compose.ui.test.SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
    }

    @Test
    fun `mengetuk switch memanggil callback dengan nilai kebalikan`() {
        var received: Boolean? = null
        rule.setContent {
            NodevTheme { NodevSwitch(checked = false, onCheckedChange = { received = it }, modifier = androidx.compose.ui.Modifier.testTag("sw")) }
        }

        rule.onNodeWithTag("sw").performClick()

        assertEquals(true, received)
    }

    @Test
    fun `switch selebar 52dp dan target sentuh minimal 48dp`() {
        rule.setContent {
            NodevTheme { NodevSwitch(checked = false, onCheckedChange = {}, modifier = androidx.compose.ui.Modifier.testTag("sw")) }
        }

        rule.onNodeWithTag("sw").assertWidthIsEqualTo(52.dp).assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun `tombol Primary Secondary dan Compact memenuhi tinggi dan Role Button`() {
        rule.setContent {
            NodevTheme {
                androidx.compose.foundation.layout.Column {
                    NodevButton("Salin", {}, style = NodevButtonStyle.Primary, modifier = androidx.compose.ui.Modifier.testTag("p"))
                    NodevButton("Batal", {}, style = NodevButtonStyle.Secondary, modifier = androidx.compose.ui.Modifier.testTag("s"))
                    NodevButton("Coba Lagi", {}, style = NodevButtonStyle.Compact, modifier = androidx.compose.ui.Modifier.testTag("c"))
                }
            }
        }

        rule.onNodeWithTag("p").assertHeightIsAtLeast(52.dp)
        rule.onNodeWithTag("s").assertHeightIsAtLeast(52.dp)
        rule.onNodeWithTag("c").assertHeightIsAtLeast(48.dp)
        rule.onNodeWithText("Salin").assert(androidx.compose.ui.test.SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }

    @Test
    fun `tombol memanggil onClick dan tidak merespons saat nonaktif`() {
        var clicks = 0
        rule.setContent {
            NodevTheme {
                androidx.compose.foundation.layout.Column {
                    NodevButton("Aktif", { clicks++ })
                    NodevButton("Mati", { clicks += 100 }, enabled = false)
                }
            }
        }

        rule.onNodeWithText("Aktif").performClick()
        rule.onNodeWithText("Mati").assertIsNotEnabled().performClick()

        assertEquals(1, clicks)
        rule.onNodeWithText("Aktif").assertIsEnabled()
    }
}
