package io.github.andyeap.nodev.ui.theme

import android.content.Context
import android.util.TypedValue
import android.view.ContextThemeWrapper
import androidx.compose.ui.graphics.toArgb
import androidx.test.core.app.ApplicationProvider
import io.github.andyeap.nodev.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Window background sebelum frame Compose pertama harus sama dengan kanvas agar cold start tidak berkedip. */
@RunWith(RobolectricTestRunner::class)
class WindowBackgroundTest {

    private fun windowBackground(): Int {
        val themed = ContextThemeWrapper(ApplicationProvider.getApplicationContext<Context>(), R.style.Theme_Nodev)
        val value = TypedValue()
        themed.theme.resolveAttribute(android.R.attr.windowBackground, value, true)
        return value.data
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `mode terang memakai kanvas Matte Stone`() {
        assertEquals(NodevLightColors.canvas.toArgb(), windowBackground())
    }

    @Test
    @Config(qualifiers = "night")
    fun `mode gelap memakai kanvas Matte Obsidian`() {
        assertEquals(NodevDarkColors.canvas.toArgb(), windowBackground())
    }
}
