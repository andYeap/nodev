package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Dipakai tes untuk memastikan cincin fokus tampil; tidak dibaca layanan aksesibilitas. */
internal val FocusRingShown = SemanticsPropertyKey<Boolean>("FocusRingShown")
private var SemanticsPropertyReceiver.focusRingShown by FocusRingShown

/**
 * Cincin fokus keyboard/D-pad: garis `focusRingWidth` berwarna `inkPrimary`, `focusRingGap` di luar tepi
 * (`DESIGN.md` bagian 9). Di luar tepi agar tetap terlihat pada dial ON yang berisi gelap.
 *
 * Pasang **sebelum** `clip`/`background` dan sebelum `clickable`/`toggleable` yang menjadi target fokus; cincin
 * menyala saat target di bawahnya menerima fokus. [cornerRadius] adalah radius kontrol (`null` = bulat/pill);
 * cincin memakai radius + jarak agar konsentris. [around] mengecilkan cincin ke ukuran visual yang lebih kecil
 * dari area sentuh (mis. track switch).
 */
@Composable
fun Modifier.nodevFocusRing(cornerRadius: Dp? = null, around: DpSize? = null): Modifier {
    val dimens = NodevTheme.dimens
    val color = NodevTheme.colors.inkPrimary
    var focused by remember { mutableStateOf(false) }
    return this
        .onFocusChanged { focused = it.hasFocus }
        .semantics { focusRingShown = focused }
        .drawWithContent {
            drawContent()
            if (focused) {
                val gap = dimens.focusRingGap.toPx()
                val target = around?.let { Size(it.width.toPx(), it.height.toPx()) } ?: size
                val ringSize = Size(target.width + 2 * gap, target.height + 2 * gap)
                val shape = if (cornerRadius == null) RoundedCornerShape(50) else RoundedCornerShape(cornerRadius + dimens.focusRingGap)
                val outline = shape.createOutline(ringSize, layoutDirection, this)
                translate((size.width - ringSize.width) / 2, (size.height - ringSize.height) / 2) {
                    drawOutline(outline, color, style = Stroke(dimens.focusRingWidth.toPx()))
                }
            }
        }
}
