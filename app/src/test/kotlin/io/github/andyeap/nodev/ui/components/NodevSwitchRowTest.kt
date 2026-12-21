package io.github.andyeap.nodev.ui.components

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NodevSwitchRowTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `baris sakelar memenuhi target sentuh 48dp`() {
        rule.setContent { NodevTheme { NodevSwitchRow("Debugging Sync", "Matikan bersama", checked = false, onChange = {}) } }

        rule.onNodeWithText("Debugging Sync").assertHeightIsAtLeast(48.dp)
    }
}
