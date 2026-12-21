package io.github.andyeap.nodev.ui.theme

import android.app.Application
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReducedMotionTest {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `animasi normal bukan reduced motion`() {
        assertFalse(isReducedMotion(app))
    }

    @Test
    fun `Remove Animations sistem terdeteksi sebagai reduced motion`() {
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)

        assertTrue(isReducedMotion(app))
    }
}
