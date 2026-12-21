package io.github.andyeap.nodev.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.theme.NodevTheme
import io.github.andyeap.nodev.ui.theme.flipSpec
import io.github.andyeap.nodev.ui.theme.LocalReducedMotion

@Immutable
enum class DialState { On, Off, Setup }

/**
 * Sakelar lingkaran utama (`dialSize` `220×220.dp`): cincin titik, ikon Power dot-matrix, dan status `Doto`.
 * ON/OFF dibaca sebagai switch; pada Setup ia tombol "Cek izin". Skala font di dalam dial dibatasi
 * ([io.github.andyeap.nodev.ui.theme.NodevDimens.dialMaxFontScale]) karena ukuran lingkarannya tetap.
 */
@Composable
fun NodevPowerDial(
    state: DialState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = NodevTheme.dimens.dialSize,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    val on = state == DialState.On
    val spec = flipSpec<Color>(LocalReducedMotion.current)
    val container by animateColorAsState(if (on) colors.signalSurface else colors.surface, spec, label = "dialContainer")
    val content by animateColorAsState(if (on) colors.onSignal else colors.inkPrimary, spec, label = "dialContent")
    val ring by animateColorAsState(
        when (state) {
            DialState.On -> colors.onSignal.copy(alpha = dimens.ringOnAlpha)
            DialState.Off -> colors.inkMuted.copy(alpha = dimens.ringOffAlpha)
            DialState.Setup -> colors.warning
        },
        spec, label = "dialRing",
    )
    val statusText = stringResource(
        when (state) {
            DialState.On -> R.string.dial_status_on
            DialState.Off -> R.string.dial_status_off
            DialState.Setup -> R.string.dial_status_setup
        },
    )
    val stateText = stringResource(
        when (state) {
            DialState.On -> R.string.dial_state_on
            DialState.Off -> R.string.dial_state_off
            DialState.Setup -> R.string.dial_state_setup
        },
    )
    val label = stringResource(if (state == DialState.Setup) R.string.action_check_permission else R.string.dial_label)
    val source = remember { MutableInteractionSource() }
    val action = if (state == DialState.Setup) {
        Modifier.clickable(role = Role.Button, interactionSource = source, indication = null, onClick = onClick)
    } else {
        Modifier.toggleable(
            value = on, role = Role.Switch, interactionSource = source, indication = null, onValueChange = { onClick() },
        )
    }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .size(size)
            .pressScale(source)
            .nodevFocusRing()
            .clip(CircleShape)
            .background(container)
            .then(action)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                stateDescription = stateText
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size).clearAndSetSemantics { }) {
            val stroke = dimens.dotRingWidth.toPx()
            inset(stroke) {
                drawCircle(
                    color = ring,
                    style = Stroke(
                        width = stroke,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.2f, dimens.space2.toPx())),
                    ),
                )
            }
        }
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(dimens.dialMaxFontScale)),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(dimens.space2)) {
                Image(
                    imageVector = NodevIcons.PowerDotMatrix,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(content),
                    modifier = Modifier.size(dimens.iconHero),
                )
                Text(text = statusText, style = NodevTheme.typography.dialStatus, color = content)
            }
        }
    }
}
