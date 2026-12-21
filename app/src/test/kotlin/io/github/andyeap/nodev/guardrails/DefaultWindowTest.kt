package io.github.andyeap.nodev.guardrails

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Jendela uji default sebesar telepon, jadi layar Home terlihat utuh tanpa `@Config` per kelas. */
@RunWith(RobolectricTestRunner::class)
class DefaultWindowTest {

    @get:Rule val rule = createComposeRule()

    @Test
    fun `jendela default Robolectric 360 kali 800dp`() {
        var size = 0 to 0
        rule.setContent {
            val configuration = LocalConfiguration.current
            size = configuration.screenWidthDp to configuration.screenHeightDp
        }
        rule.waitForIdle()
        assertEquals(360 to 800, size)
    }
}
