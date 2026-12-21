package io.github.andyeap.nodev.guardrails

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Menjalankan [DesignRules] pada sumber sungguhan. Pelanggaran dilaporkan per file agar mudah dicari.
 * Aturan yang butuh penilaian (afordans, status jujur) ada di `CODING_STANDARDS.md`, bukan di sini.
 */
class DesignRulesRepoTest {

    private val module = File(".")
    private val root = File("..")
    private val kotlinRoot = File(module, "src/main/kotlin")

    private fun kotlinFiles(): List<File> = kotlinRoot.walkTopDown().filter { it.extension == "kt" }.toList()

    private fun File.relative(): String = canonicalFile.relativeTo(root.canonicalFile).path

    private fun report(rule: String, hits: Map<File, List<String>>) {
        val message = hits.entries.joinToString("\n") { (file, items) -> "  ${file.relative()}: ${items.joinToString()}" }
        assertTrue("$rule:\n$message", hits.isEmpty())
    }

    private fun scan(files: List<File>, detector: (String) -> List<String>): Map<File, List<String>> =
        files.associateWith { detector(it.readText()) }.filterValues { it.isNotEmpty() }

    @Test
    fun `sumber ditemukan`() {
        assertTrue("sumber Kotlin tidak ditemukan di ${kotlinRoot.canonicalPath}", kotlinFiles().size > 10)
    }

    @Test
    fun `angka dp dan sp hanya ada di token tema dan ikon vektor`() {
        val ui = kotlinFiles().filter { "/ui/" in it.invariantPath() || it.name == "NodevApp.kt" }
            .filterNot { "/ui/theme/" in it.invariantPath() || it.name == "NodevIcons.kt" }
        report("angka dp/sp mentah, pindahkan ke NodevDimens atau NodevTypography", scan(ui, DesignRules::rawDimensions))
    }

    @Test
    fun `warna hex hanya ada di NodevColors`() {
        report("hex mentah", scan(kotlinFiles().filterNot { it.name == "NodevColors.kt" }, DesignRules::rawColors))
    }

    @Test
    fun `tanpa Card Material dan elevasi`() {
        report("elevasi atau Card Material", scan(kotlinFiles(), DesignRules::elevation))
    }

    @Test
    fun `tidak ada teks di bawah 11sp`() {
        report("fontSize < 11.sp", scan(kotlinFiles(), DesignRules::tinyText))
    }

    @Test
    fun `string dan dokumen bebas em dash dan en dash`() {
        val strings = File(module, "src/main/res").walkTopDown().filter { it.name == "strings.xml" }.toList()
        val docs = root.listFiles { f -> f.extension == "md" }.orEmpty().toList() +
            File(root, "docs").walkTopDown().filter { it.extension == "md" }.toList()
        assertTrue("string dan dokumen tidak ditemukan", strings.size >= 2 && docs.size >= 5)
        report("em/en dash", scan(strings + docs, DesignRules::dashes))
    }

    private fun File.invariantPath(): String = path.replace(File.separatorChar, '/')
}
