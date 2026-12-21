package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import io.github.andyeap.nodev.ui.theme.NodevTheme

enum class NodevButtonStyle { Primary, Secondary, Compact }

/** Primary/Secondary: pill `52.dp`. Compact: radius `16.dp`, `48.dp`. */
@Composable
fun NodevButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: NodevButtonStyle = NodevButtonStyle.Primary,
    enabled: Boolean = true,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    val shape = RoundedCornerShape(if (style == NodevButtonStyle.Compact) dimens.radiusMd else dimens.radiusPill)
    val minHeight = if (style == NodevButtonStyle.Compact) dimens.buttonHeightCompact else dimens.buttonHeight
    val (container, content) = when (style) {
        NodevButtonStyle.Primary -> colors.activeSurface to colors.onActive
        NodevButtonStyle.Secondary, NodevButtonStyle.Compact -> colors.surface to colors.inkPrimary
    }
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .pressScale(source)
            .alpha(if (enabled) 1f else dimens.disabledAlpha)
            .nodevFocusRing(if (style == NodevButtonStyle.Compact) dimens.radiusMd else dimens.radiusPill)
            .clip(shape)
            .background(container)
            .then(
                if (style == NodevButtonStyle.Primary) Modifier
                else Modifier.border(BorderStroke(dimens.hairline, colors.borderDefault), shape),
            )
            .clickable(enabled = enabled, role = Role.Button, interactionSource = source, indication = null, onClick = onClick)
            .padding(horizontal = dimens.space6, vertical = dimens.space3),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = NodevTheme.typography.button, color = content)
    }
}
