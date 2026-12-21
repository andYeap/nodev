package io.github.andyeap.nodev.guardrails

/** Detektor teks untuk aturan mekanis `DESIGN.md` (bagian 8 dan 10). Mengembalikan potongan yang melanggar. */
object DesignRules {

    private val blockComment = Regex("/\\*[\\s\\S]*?\\*/")
    private val lineComment = Regex("//.*")
    private val dimension = Regex("(?<![\\w.])(\\d+(?:\\.\\d+)?)\\.(?:dp|sp)\\b")

    fun withoutComments(source: String): String = source.replace(blockComment, "").replace(lineComment, "")

    /** Literal `dp`/`sp` selain nol: nilainya harus berasal dari token `NodevDimens` atau `NodevTypography`. */
    fun rawDimensions(source: String): List<String> =
        dimension.findAll(withoutComments(source))
            .filter { it.groupValues[1].toDouble() != 0.0 }
            .map { it.value }
            .toList()

    private val color = Regex("Color\\(0x[0-9A-Fa-f]+\\)")

    /** Warna hex literal: satu-satunya tempat hex adalah `NodevColors.kt`. */
    fun rawColors(source: String): List<String> = color.findAll(withoutComments(source)).map { it.value }.toList()

    private val elevation =
        Regex("\\b(?:ElevatedCard|shadowElevation|tonalElevation)\\b|androidx\\.compose\\.material3\\.(?:Elevated|Outlined)?Card\\b")

    /** Matte Surface Stepping: tanpa `ElevatedCard`, blur shadow, tonal elevation, maupun `Card` Material. */
    fun elevation(source: String): List<String> = elevation.findAll(withoutComments(source)).map { it.value }.toList()

    private val fontSize = Regex("fontSize\\s*=\\s*(\\d+(?:\\.\\d+)?\\.sp)")
    private val codeBlock = Regex("```[\\s\\S]*?```")
    private val inlineCode = Regex("`[^`\\n]*`")
    private val dash = Regex("(?<!\\d)[\\u2014\\u2013]|[\\u2014\\u2013](?!\\d)")

    /** Floor `DESIGN.md` bagian 10: tidak ada `fontSize` di bawah `11.sp`. */
    fun tinyText(source: String): List<String> =
        fontSize.findAll(withoutComments(source))
            .map { it.groupValues[1] }
            .filter { it.removeSuffix(".sp").toDouble() < 11.0 }
            .toList()

    /** Em dash dan en dash di prosa. Dikecualikan: rentang angka (`1–2`), kode inline, dan blok kode. */
    fun dashes(text: String): List<String> =
        dash.findAll(text.replace(codeBlock, "").replace(inlineCode, "")).map { it.value }.toList()
}
