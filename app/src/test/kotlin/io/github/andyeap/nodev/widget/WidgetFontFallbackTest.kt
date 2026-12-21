package io.github.andyeap.nodev.widget

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/** `DESIGN.md` bagian 5: launcher yang tidak memuat font kustom tetap jatuh ke monospace, bukan sans-serif. */
class WidgetFontFallbackTest {

    @Test
    fun `setiap TextView widget dengan fontFamily kustom punya fallback monospace`() {
        val layouts = File("src/main/res/layout").listFiles { f -> f.name.startsWith("widget_") }.orEmpty()
        assertTrue("layout widget tidak ditemukan", layouts.isNotEmpty())
        layouts.forEach { file ->
            val textViews = Regex("<TextView[^>]*>").findAll(file.readText()).map { it.value }.toList()
            assertTrue("${file.name} tidak punya TextView", textViews.isNotEmpty())
            textViews.filter { "android:fontFamily=\"@font/" in it }.forEach { tag ->
                assertTrue("${file.name}: $tag", "android:typeface=\"monospace\"" in tag)
            }
        }
    }
}
