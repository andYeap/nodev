package io.github.andyeap.nodev.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Token warna `NodevTheme` v2.2 terhadap DESIGN.md (kontras WCAG AA dan hex kanonikal). */
class NodevColorsTest {

    private val palettes = mapOf("Light" to NodevLightColors, "Dark" to NodevDarkColors)

    @Test
    fun `hex kanonikal Matte Stone dan Matte Obsidian sesuai DESIGN`() {
        assertEquals(Color(0xFFEFEFF2), NodevLightColors.canvas)
        assertEquals(Color(0xFFFFFFFF), NodevLightColors.surface)
        assertEquals(Color(0xFF141518), NodevLightColors.activeSurface)
        assertEquals(Color(0xFF0D0E11), NodevDarkColors.canvas)
        assertEquals(Color(0xFF181A1F), NodevDarkColors.surface)
        assertEquals(Color(0xFFF3F4F6), NodevDarkColors.activeSurface)
        assertEquals(Color(0xFFD71921), NodevLightColors.signalSurface)
        assertEquals(Color(0xFFD71921), NodevDarkColors.signalSurface)
    }

    @Test
    fun `kanvas tidak memakai putih atau hitam murni`() {
        assertNotEquals(Color(0xFFFFFFFF), NodevLightColors.canvas)
        assertNotEquals(Color(0xFF000000), NodevDarkColors.canvas)
    }

    @Test
    fun `semua pasangan teks lulus WCAG AA 4,5 banding 1`() {
        palettes.forEach { (name, c) ->
            val textPairs = mapOf(
                "inkPrimary/canvas" to (c.inkPrimary to c.canvas),
                "inkPrimary/surface" to (c.inkPrimary to c.surface),
                "inkSecondary/canvas" to (c.inkSecondary to c.canvas),
                "inkSecondary/surface" to (c.inkSecondary to c.surface),
                "inkMuted/surfaceSubtle" to (c.inkMuted to c.surfaceSubtle),
                "onActive/activeSurface" to (c.onActive to c.activeSurface),
                "onSignal/signalSurface" to (c.onSignal to c.signalSurface),
                "accentSignal/surface" to (c.accentSignal to c.surface),
                "warning/warningSurface" to (c.warning to c.warningSurface),
                "error/errorSurface" to (c.error to c.errorSurface),
                "info/infoSurface" to (c.info to c.infoSurface),
                "warning/canvas" to (c.warning to c.canvas),
            )
            textPairs.forEach { (pair, colors) ->
                val ratio = contrast(colors.first, colors.second)
                assertTrue("$name $pair = $ratio < 4.5", ratio >= 4.5)
            }
        }
    }

    @Test
    fun `titik sinyal di atas permukaan aktif lulus 3 banding 1 untuk LED`() {
        palettes.forEach { (name, c) ->
            val ratio = contrast(c.signalOnActive, c.activeSurface)
            assertTrue("$name signalOnActive = $ratio < 3.0", ratio >= 3.0)
        }
    }

    private fun contrast(a: Color, b: Color): Double {
        val (hi, lo) = listOf(luminance(a), luminance(b)).sortedDescending()
        return (hi + 0.05) / (lo + 0.05)
    }

    private fun luminance(c: Color): Double {
        fun channel(v: Float): Double {
            val s = v.toDouble()
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }

    @Test
    fun `cincin dial OFF dan garis switch OFF lulus 3 banding 1 terhadap permukaan`() {
        val alpha = NodevDimens().ringOffAlpha
        palettes.forEach { (name, c) ->
            val ring = c.inkMuted.copy(alpha = alpha).compositeOver(c.surface)
            assertTrue("$name cincin ${contrast(ring, c.surface)}", contrast(ring, c.surface) >= 3.0)
            assertTrue("$name garis switch ${contrast(c.inkMuted, c.surface)}", contrast(c.inkMuted, c.surface) >= 3.0)
        }
    }
}
