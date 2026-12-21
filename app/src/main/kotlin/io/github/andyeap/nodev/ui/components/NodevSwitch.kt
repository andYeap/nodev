package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpSize
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Pill `switchWidth × switchHeight` (`52×28.dp`). ON: `activeSurface` + thumb `signalOnActive`. OFF: `surfaceSubtle` + thumb `inkMuted`. */
@Composable
fun NodevSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val dimens = NodevTheme.dimens
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .width(dimens.switchWidth)
            .heightIn(min = dimens.minTouchTarget)
            .pressScale(source)
            .nodevFocusRing(around = DpSize(dimens.switchWidth, dimens.switchHeight))
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = source,
                indication = null,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        NodevSwitchTrack(checked)
    }
}

/** Visual saja (tanpa interaksi) agar bisa dipakai di dalam baris yang sudah `toggleable`. */
@Composable
fun NodevSwitchTrack(checked: Boolean, modifier: Modifier = Modifier) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    Box(
        modifier = modifier
            .width(dimens.switchWidth)
            .height(dimens.switchHeight)
            .background(if (checked) colors.activeSurface else colors.surfaceSubtle, CircleShape)
            .then(if (checked) Modifier else Modifier.border(dimens.hairline, colors.inkMuted, CircleShape))
            .padding(dimens.switchInset),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .size(dimens.switchThumb)
                .background(if (checked) colors.signalOnActive else colors.inkMuted, CircleShape),
        )
    }
}
