package io.github.andyeap.nodev.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Ikon vektor murni (tanpa emoji). Warna isi hitam, dan diwarnai lewat `ColorFilter`/`tint`. */
object NodevIcons {

    private val powerGrid = listOf(
        "....#....",
        "..#.#.#..",
        ".#..#..#.",
        "#...#...#",
        "#.......#",
        "#.......#",
        ".#.....#.",
        "..#...#..",
        "...###...",
    )

    /** Ikon Power dot-matrix `9×9`, solid tanpa stroke. */
    val PowerDotMatrix: ImageVector by lazy {
        ImageVector.Builder("PowerDotMatrix", 32.dp, 32.dp, 9f, 9f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                powerGrid.forEachIndexed { row, line ->
                    line.forEachIndexed { col, ch -> if (ch == '#') dot(col + 0.5f, row + 0.5f, 0.42f) }
                }
            }
        }.build()
    }

    /** Segitiga peringatan, stroke seragam `2` bulat. */
    val Warning: ImageVector by lazy {
        strokeIcon("Warning") {
            moveTo(12f, 4f); lineTo(21f, 20f); lineTo(3f, 20f); close()
            moveTo(12f, 10f); lineTo(12f, 14f)
            moveTo(12f, 17f); lineTo(12.01f, 17f)
        }
    }

    /** Lingkaran info. */
    val Info: ImageVector by lazy {
        strokeIcon("Info") {
            moveTo(3f, 12f); arcToRelative(9f, 9f, 0f, true, true, 18f, 0f); arcToRelative(9f, 9f, 0f, true, true, -18f, 0f)
            moveTo(12f, 11f); lineTo(12f, 16f)
            moveTo(12f, 8f); lineTo(12.01f, 8f)
        }
    }

    /** Gear sederhana (lingkaran pusat dan delapan gigi). */
    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(9f, 12f); arcToRelative(3f, 3f, 0f, true, true, 6f, 0f); arcToRelative(3f, 3f, 0f, true, true, -6f, 0f)
            moveTo(12f, 3f); lineTo(12f, 6f)
            moveTo(12f, 18f); lineTo(12f, 21f)
            moveTo(3f, 12f); lineTo(6f, 12f)
            moveTo(18f, 12f); lineTo(21f, 12f)
            moveTo(5.6f, 5.6f); lineTo(7.8f, 7.8f)
            moveTo(16.2f, 16.2f); lineTo(18.4f, 18.4f)
            moveTo(5.6f, 18.4f); lineTo(7.8f, 16.2f)
            moveTo(16.2f, 7.8f); lineTo(18.4f, 5.6f)
        }
    }

    /** Panah kembali. */
    val Back: ImageVector by lazy {
        strokeIcon("Back") {
            moveTo(19f, 12f); lineTo(5f, 12f)
            moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
        }
    }

    private fun PathBuilder.dot(cx: Float, cy: Float, r: Float) {
        moveTo(cx - r, cy)
        arcToRelative(r, r, 0f, true, true, 2 * r, 0f)
        arcToRelative(r, r, 0f, true, true, -2 * r, 0f)
        close()
    }

    private fun strokeIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, pathBuilder = block,
            )
        }.build()
}
