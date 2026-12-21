package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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

/** Lebar layar mulai dari sini memakai padding `24.dp` dan konten dibatasi [MAX_CONTENT_WIDTH]. */
private val WIDE_BREAKPOINT = 600.dp
private val MAX_CONTENT_WIDTH = 600.dp

/**
 * Kerangka semua layar: kanvas matte, `safeDrawing`, scroll (aman hingga font 200%), konten terpusat
 * maksimal `600.dp`, padding horizontal `16.dp` (`24.dp` pada layar `>= 600.dp`).
 */
@Composable
fun NodevScreen(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    verticalPadding: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = NodevTheme.dimens
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NodevTheme.colors.canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        val horizontalPadding = if (maxWidth >= WIDE_BREAKPOINT) dimens.space6 else dimens.space4
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = MAX_CONTENT_WIDTH)
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}
