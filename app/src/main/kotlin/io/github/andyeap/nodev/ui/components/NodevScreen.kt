package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.ui.theme.NodevTheme

/**
 * Kerangka semua layar: kanvas matte, [insets] (default `safeDrawing`), scroll (aman hingga font 200%), konten
 * terpusat maksimal `maxContentWidth`, padding horizontal `space4` (`space6` bila lebar window `>= wideBreakpoint`,
 * dihitung sebelum inset). Padding vertikal minimal `space2` agar cincin fokus di tepi konten tidak terpotong scroll.
 * [fillHeight] membuat konten setinggi area aman (tetap bisa di-scroll bila lebih tinggi), sehingga
 * `Arrangement.SpaceBetween` dapat menaruh bagian tengah di tengah dan bagian akhir di dasar layar.
 */
@Composable
fun NodevScreen(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    verticalPadding: Dp = 0.dp,
    insets: WindowInsets = WindowInsets.safeDrawing,
    fillHeight: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = NodevTheme.dimens
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NodevTheme.colors.canvas),
    ) {
        val horizontalPadding = if (maxWidth >= dimens.wideBreakpoint) dimens.space6 else dimens.space4
        Box(Modifier.fillMaxSize().windowInsetsPadding(insets), contentAlignment = Alignment.TopCenter) {
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val minHeight = if (fillHeight) maxHeight else 0.dp
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .widthIn(max = dimens.maxContentWidth)
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .padding(horizontal = horizontalPadding, vertical = verticalPadding.coerceAtLeast(dimens.space2)),
                    horizontalAlignment = horizontalAlignment,
                    verticalArrangement = verticalArrangement,
                    content = content,
                )
            }
        }
    }
}
