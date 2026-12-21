package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.settings.SettingsSwitchRow
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Setiap kontrol interaktif menampilkan cincin fokus saat menerima fokus keyboard/D-pad (`DESIGN.md`, R-32). */
@RunWith(RobolectricTestRunner::class)
class FocusRingTest {

    @get:Rule
    val rule = createComposeRule()

    private fun assertRingAppearsOnFocus(control: @androidx.compose.runtime.Composable (Modifier) -> Unit) {
        rule.setContent { NodevTheme { Box { control(Modifier.testTag("control")) } } }
        rule.onNodeWithTag("control").assert(SemanticsMatcher.expectValue(FocusRingShown, false))
        rule.onNodeWithTag("control").performSemanticsAction(SemanticsActions.RequestFocus)
        rule.waitForIdle()
        rule.onNodeWithTag("control").assert(SemanticsMatcher.expectValue(FocusRingShown, true))
    }

    @Test
    fun `NodevButton menampilkan cincin fokus`() =
        assertRingAppearsOnFocus { NodevButton("Go", onClick = {}, modifier = it) }

    @Test
    fun `NodevIconButton menampilkan cincin fokus`() =
        assertRingAppearsOnFocus { NodevIconButton(NodevIcons.Settings, "Settings", onClick = {}, modifier = it) }

    @Test
    fun `NodevPowerDial menampilkan cincin fokus`() =
        assertRingAppearsOnFocus { NodevPowerDial(DialState.On, onClick = {}, modifier = it, size = 120.dp) }

    @Test
    fun `NodevSwitch menampilkan cincin fokus`() =
        assertRingAppearsOnFocus { NodevSwitch(checked = false, onCheckedChange = {}, modifier = it) }

    @Test
    fun `baris sakelar Pengaturan menampilkan cincin fokus`() = assertRingAppearsOnFocus {
        SettingsSwitchRow(R.string.debugging_sync_title, R.string.debugging_sync_body, checked = false, onChange = {}, modifier = it)
    }
}
