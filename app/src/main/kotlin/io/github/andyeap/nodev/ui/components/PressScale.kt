package io.github.andyeap.nodev.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import io.github.andyeap.nodev.ui.theme.NodevTheme
import io.github.andyeap.nodev.ui.theme.rememberReducedMotion

/** Skala tekan `0.97f` lewat `graphicsLayer` agar layout bounds tidak bergeser. */
@Composable
internal fun Modifier.pressScale(source: InteractionSource): Modifier {
    val pressed by source.collectIsPressedAsState()
    val target = if (pressed) NodevTheme.dimens.pressedScale else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = if (rememberReducedMotion()) snap() else spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "pressScale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
