package io.github.andyeap.nodev.guardrails

import org.junit.Assert.assertEquals
import org.junit.Test

/** Detektor aturan "Never Do" `DESIGN.md`, diuji dengan potongan kode yang jelas melanggar atau jelas aman. */
class DesignRulesDetectorsTest {

    @Test
    fun `angka dp mentah ditandai, nol dan komentar tidak`() {
        assertEquals(listOf("12.dp"), DesignRules.rawDimensions("Modifier.padding(12.dp)"))
        assertEquals(listOf("0.5.dp"), DesignRules.rawDimensions("val a = 0.5.dp"))
        assertEquals(emptyList<String>(), DesignRules.rawDimensions("val a = 0.dp"))
        assertEquals(emptyList<String>(), DesignRules.rawDimensions("// 52.dp di komentar\n/** `48.dp` */\nval b = 0.dp"))
    }

    @Test
    fun `angka sp mentah ditandai`() {
        assertEquals(listOf("15.sp"), DesignRules.rawDimensions("style.copy(fontSize = 15.sp)"))
    }

    @Test
    fun `warna hex mentah ditandai, komentar tidak`() {
        assertEquals(listOf("Color(0xFF112233)"), DesignRules.rawColors("val c = Color(0xFF112233)"))
        assertEquals(listOf("Color(0x80FFFFFF)"), DesignRules.rawColors("tint(Color(0x80FFFFFF))"))
        assertEquals(emptyList<String>(), DesignRules.rawColors("// Color(0xFF112233)\nval c = colors.canvas"))
    }

    @Test
    fun `Card Material dan elevasi ditandai`() {
        assertEquals(listOf("ElevatedCard"), DesignRules.elevation("ElevatedCard(onClick = {}) { }"))
        assertEquals(listOf("shadowElevation"), DesignRules.elevation("Surface(shadowElevation = 4.dp) { }"))
        assertEquals(listOf("tonalElevation"), DesignRules.elevation("Surface(tonalElevation = 2.dp) { }"))
        assertEquals(
            listOf("androidx.compose.material3.Card"),
            DesignRules.elevation("import androidx.compose.material3.Card\n"),
        )
    }

    @Test
    fun `Card buatan sendiri dan komentar tidak ditandai`() {
        assertEquals(emptyList<String>(), DesignRules.elevation("private fun Card(content: @Composable () -> Unit) { }"))
        assertEquals(emptyList<String>(), DesignRules.elevation("// ElevatedCard dilarang\nval a = 1"))
    }

    @Test
    fun `fontSize di bawah 11sp ditandai, lineHeight dan letterSpacing tidak`() {
        assertEquals(listOf("10.sp"), DesignRules.tinyText("TextStyle(fontSize = 10.sp)"))
        assertEquals(listOf("9.5.sp"), DesignRules.tinyText("style.copy(fontSize = 9.5.sp)"))
        assertEquals(emptyList<String>(), DesignRules.tinyText("TextStyle(fontSize = 11.sp, lineHeight = 8.sp, letterSpacing = 0.5.sp)"))
    }

    @Test
    fun `em dash dan en dash di prosa ditandai`() {
        assertEquals(listOf("\u2014"), DesignRules.dashes("ini \u2014 salah"))
        assertEquals(listOf("\u2013"), DesignRules.dashes("kata\u2013kata"))
    }

    @Test
    fun `rentang angka, kode inline, dan blok kode tidak ditandai`() {
        assertEquals(emptyList<String>(), DesignRules.dashes("rentang 1\u20132 baris"))
        assertEquals(emptyList<String>(), DesignRules.dashes("halaman `00 \u2014 UI Kit` di Figma"))
        assertEquals(emptyList<String>(), DesignRules.dashes("```\na \u2014 b\n```\nteks biasa"))
    }
}
