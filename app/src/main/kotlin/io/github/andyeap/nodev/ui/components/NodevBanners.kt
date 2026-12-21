package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.theme.NodevTheme

/**
 * **Persistent Error** dengan aksi pemulihan. Tidak pernah hilang sendiri: hanya lewat
 * `onRetry` atau `onDismiss` yang diputuskan pemanggil.
 */
@Composable
fun NodevErrorBanner(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    Banner(
        icon = NodevIcons.Warning, accent = colors.error, surface = colors.errorSurface,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        Text(text = message, style = NodevTheme.typography.body, color = colors.inkPrimary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(NodevTheme.dimens.space2),
            verticalArrangement = Arrangement.spacedBy(NodevTheme.dimens.space2),
        ) {
            NodevButton(stringResource(R.string.action_retry), onRetry, style = NodevButtonStyle.Compact)
            NodevButton(stringResource(R.string.action_dismiss), onDismiss, style = NodevButtonStyle.Compact)
        }
    }
}

/** Tips OEM otomatis (Realme UI / ColorOS, Xiaomi). */
@Composable
fun NodevInfoBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    Banner(icon = NodevIcons.Info, accent = colors.info, surface = colors.infoSurface, modifier = modifier) {
        Text(text = title, style = NodevTheme.typography.title, color = colors.info)
        Text(text = message, style = NodevTheme.typography.body, color = colors.inkPrimary)
    }
}

@Composable
private fun Banner(
    icon: ImageVector,
    accent: Color,
    surface: Color,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val dimens = NodevTheme.dimens
    val shape = RoundedCornerShape(dimens.radiusLg)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(surface, shape)
            .border(BorderStroke(dimens.hairline, accent), shape)
            .padding(dimens.space4),
        horizontalArrangement = Arrangement.spacedBy(dimens.space3),
        verticalAlignment = Alignment.Top,
    ) {
        Image(icon, contentDescription = null, colorFilter = ColorFilter.tint(accent), modifier = Modifier.size(dimens.iconLg))
        Column(verticalArrangement = Arrangement.spacedBy(dimens.space2)) { content() }
    }
}
