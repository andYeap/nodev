package io.github.andyeap.nodev.ui.theme

import android.app.Application
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReducedMotionTest {

    @get:Rule
    val rule = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun setAnimatorScale(scale: Float) {
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        app.contentResolver.notifyChange(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), null)
    }

    @Test
    fun `animasi normal bukan reduced motion`() {
        assertFalse(isReducedMotion(app))
    }

    @Test
    fun `Remove Animations sistem terdeteksi sebagai reduced motion`() {
        setAnimatorScale(0f)

        assertTrue(isReducedMotion(app))
    }

    @Test
    fun `Remove Animations yang diubah saat app terbuka langsung berlaku`() {
        setAnimatorScale(1f)
        rule.setContent { Box { Text(if (rememberReducedMotion()) "reduced" else "normal") } }
        rule.onNodeWithText("normal").assertExists()

        setAnimatorScale(0f)
        rule.waitForIdle()

        rule.onNodeWithText("reduced").assertExists()
    }
}
