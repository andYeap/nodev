package io.github.andyeap.nodev.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pairing penuh `Doto` + `JetBrains Mono` tanpa Sans-Serif dan floor ukuran teks. */
class NodevTypographyTest {

    private val t = NodevTypography

    private val displayStyles: Map<String, TextStyle> = mapOf(
        "dialStatus" to t.dialStatus,
        "brand" to t.brand,
    )

    private val monoStyles: Map<String, TextStyle> = mapOf(
        "body" to t.body,
        "eyebrow" to t.eyebrow,
        "readout" to t.readout,
        "button" to t.button,
        "title" to t.title,
    )

    @Test
    fun `display dan judul pendek memakai Doto`() {
        displayStyles.forEach { (name, style) ->
            assertEquals("$name harus Doto", NodevFonts.Doto, style.fontFamily)
        }
    }

    @Test
    fun `body label dan readout memakai JetBrains Mono dengan tnum`() {
        monoStyles.forEach { (name, style) ->
            assertEquals("$name harus JetBrains Mono", NodevFonts.Mono, style.fontFamily)
            assertEquals("$name harus tnum", "tnum", style.fontFeatureSettings)
        }
    }

    @Test
    fun `tidak ada Sans-Serif atau font default`() {
        (displayStyles + monoStyles).forEach { (name, style) ->
            assertNotEquals("$name Sans-Serif", FontFamily.SansSerif, style.fontFamily)
            assertNotEquals("$name Default", FontFamily.Default, style.fontFamily)
        }
    }

    @Test
    fun `floor ukuran teks 11sp dan readout body minimal 12sp`() {
        (displayStyles + monoStyles).forEach { (name, style) ->
            assertTrue("$name ${style.fontSize} < 11.sp", style.fontSize >= 11.sp)
        }
        assertTrue(t.body.fontSize >= 13.sp)
        assertTrue(t.readout.fontSize >= 12.sp)
        assertEquals(11.sp, t.eyebrow.fontSize)
    }

    @Test
    fun `ukuran display sesuai skala DESIGN`() {
        assertEquals(36.sp, t.dialStatus.fontSize)
        assertEquals(22.sp, t.brand.fontSize)
        assertEquals(15.sp, t.title.fontSize)
    }

    @Test
    fun `Doto hanya untuk teks display 22sp ke atas karena dot-matrix kecil terlalu tipis`() {
        // Diukur pada ukuran ubin: tinta glyph Doto 600 di 15sp 0,175 vs JetBrains Mono SemiBold 0,371.
        (displayStyles + monoStyles).filterValues { it.fontFamily == NodevFonts.Doto }.forEach { (name, style) ->
            assertTrue("$name Doto di ${style.fontSize}", style.fontSize >= 22.sp)
        }
    }
}
