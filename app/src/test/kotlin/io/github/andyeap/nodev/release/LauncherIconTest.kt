package io.github.andyeap.nodev.release

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Ikon launcher adaptif: terdaftar di manifest, lengkap tiga lapis, dan glyph muat di zona aman `66dp` dari kanvas `108dp`. */
class LauncherIconTest {

    private val res = File("src/main/res")
    private val manifest = File("src/main/AndroidManifest.xml").readText()

    @Test
    fun `manifest memakai ikon adaptif untuk ikon dan ikon bulat`() {
        assertTrue("android:icon", "android:icon=\"@mipmap/ic_launcher\"" in manifest)
        assertTrue("android:roundIcon", "android:roundIcon=\"@mipmap/ic_launcher\"" in manifest)
    }

    @Test
    fun `ikon adaptif punya background, foreground, dan monochrome yang berkas drawable-nya ada`() {
        val xml = File(res, "mipmap-anydpi/ic_launcher.xml").readText()
        listOf("background", "foreground", "monochrome").forEach { layer ->
            val name = Regex("<$layer android:drawable=\"@drawable/([a-z_]+)\"").find(xml)?.groupValues?.get(1)
            assertNotNull("lapis $layer tidak terdaftar", name)
            assertTrue("drawable $name tidak ada", File(res, "drawable/$name.xml").exists())
        }
    }

    @Test
    fun `glyph foreground dan monochrome terpusat dan muat di zona aman`() {
        listOf("ic_launcher_foreground", "ic_launcher_monochrome").forEach { name ->
            val xml = File(res, "drawable/$name.xml").readText()
            fun attr(key: String) = Regex("android:$key=\"([0-9.]+)").find(xml)!!.groupValues[1].toDouble()
            val scale = attr("scaleX")
            assertEquals("$name: kanvas", 108.0, attr("viewportWidth"), 0.0)
            assertEquals("$name: pusat X", 54.0, attr("translateX") + 4.5 * scale, 0.01)
            assertEquals("$name: pusat Y", 54.0, attr("translateY") + 4.5 * scale, 0.01)
            assertTrue("$name: glyph keluar dari zona aman 66dp", 4.5 * scale <= 33.0)
        }
    }
}
