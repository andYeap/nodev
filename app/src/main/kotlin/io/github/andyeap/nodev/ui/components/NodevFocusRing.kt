package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Dipakai tes untuk memastikan cincin fokus tampil; tidak dibaca layanan aksesibilitas. */
internal val FocusRingShown = SemanticsPropertyKey<Boolean>("FocusRingShown")
private var SemanticsPropertyReceiver.focusRingShown by FocusRingShown

private val RING_WIDTH = 2.dp
private val RING_GAP = 3.dp

/**
 * Cincin fokus keyboard/D-pad: garis `2.dp` berwarna `inkPrimary` di luar tepi kontrol, `3.dp` dari tepi.
 * Di luar tepi agar tetap terlihat pada dial ON yang berisi gelap. Pasang sebelum `clip`/`background`
 * dan beri [source] yang sama dengan `clickable`/`toggleable`.
 */
@Composable
fun Modifier.nodevFocusRing(source: InteractionSource, shape: Shape): Modifier {
    val focused by source.collectIsFocusedAsState()
    val color = NodevTheme.colors.inkPrimary
    return this
        .semantics { focusRingShown = focused }
        .drawWithContent {
            drawContent()
            if (focused) {
                val gap = RING_GAP.toPx()
                val outline = shape.createOutline(
                    Size(size.width + 2 * gap, size.height + 2 * gap),
                    layoutDirection,
                    this,
                )
                translate(-gap, -gap) { drawOutline(outline, color, style = Stroke(RING_WIDTH.toPx())) }
            }
        }
}
