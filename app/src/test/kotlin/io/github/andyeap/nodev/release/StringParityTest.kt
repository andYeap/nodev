package io.github.andyeap.nodev.release

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seluruh string tersedia di Inggris (default) dan Indonesia. */
class StringParityTest {

    private fun names(path: String): Set<String> =
        Regex("""<string name="([^"]+)"""").findAll(File(path).readText()).map { it.groupValues[1] }.toSet()

    @Test
    fun `values dan values-in memiliki kunci string yang sama`() {
        val en = names("src/main/res/values/strings.xml")
        val id = names("src/main/res/values-in/strings.xml")

        assertTrue(en.isNotEmpty())
        assertEquals("hilang di values-in", emptySet<String>(), en - id)
        assertEquals("hilang di values", emptySet<String>(), id - en)
    }

    @Test
    fun `tidak ada teks UI hardcoded di kode Compose`() {
        val offenders = File("src/main/kotlin").walkTopDown().filter { it.extension == "kt" }.flatMap { file ->
            file.readLines().withIndex().filter { (_, line) ->
                Regex("""\bText\(\s*(text\s*=\s*)?"""").containsMatchIn(line) ||
                    Regex("""contentDescription\s*=\s*"[^"]""").containsMatchIn(line)
            }.map { "${file.name}:${it.index + 1}" }
        }.toList()

        assertEquals(emptyList<String>(), offenders)
    }
}
