package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Ubin kanal dock `radius.xl`, tinggi min `tileMinHeight`. Polarity flip ke `activeSurface` saat aktif; redup saat [enabled] `false`. */
@Composable
fun NodevChannelWidgetTile(
    title: String,
    status: String,
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = NodevIcons.PowerDotMatrix,
    enabled: Boolean = true,
    stateDescriptionText: String? = null,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    val container = if (active) colors.activeSurface else colors.surface
    val content = if (active) colors.onActive else colors.inkPrimary
    val secondary = if (active) colors.onActive else colors.inkSecondary
    val stateText = stateDescriptionText ?: stringResource(if (active) R.string.tile_state_on else R.string.tile_state_off)
    val source = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimens.tileMinHeight)
            .pressScale(source)
            .alpha(if (enabled) 1f else dimens.mutedAlpha)
            .nodevFocusRing(dimens.radiusXl)
            .clip(RoundedCornerShape(dimens.radiusXl))
            .background(container)
            .toggleable(
                value = active, enabled = enabled, role = Role.Switch,
                interactionSource = source, indication = null, onValueChange = onActiveChange,
            )
            .semantics(mergeDescendants = true) { stateDescription = stateText }
            .padding(dimens.space4),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Image(
                imageVector = icon, contentDescription = null,
                colorFilter = ColorFilter.tint(content), modifier = Modifier.size(dimens.iconLg),
            )
            if (active) {
                Box(Modifier.size(dimens.signalDot).background(colors.signalOnActive, CircleShape).clearAndSetSemantics { })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(dimens.space1)) {
            Text(text = title, style = NodevTheme.typography.title, color = content)
            Text(
                text = status,
                style = NodevTheme.typography.readout,
                color = secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
