package io.github.andyeap.nodev.ui.components

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import io.github.andyeap.nodev.ui.theme.NodevTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Dial ON/OFF adalah toggle (`Role.Switch`); pada Setup ia tombol pengecek izin (`Role.Button`). */
@RunWith(RobolectricTestRunner::class)
class NodevDialSemanticsTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `dial ON dibaca sebagai switch`() {
        rule.setContent { NodevTheme { NodevPowerDial(state = DialState.On, onClick = {}) } }

        rule.onNodeWithContentDescription("Developer Options")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
    }

    @Test
    fun `dial OFF dibaca sebagai switch`() {
        rule.setContent { NodevTheme { NodevPowerDial(state = DialState.Off, onClick = {}) } }

        rule.onNodeWithContentDescription("Developer Options")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
    }

    @Test
    fun `dial Setup dibaca sebagai tombol dengan nama aksinya`() {
        rule.setContent { NodevTheme { NodevPowerDial(state = DialState.Setup, onClick = {}) } }

        rule.onNodeWithContentDescription("Check permission")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
    }
}
