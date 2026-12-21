package io.github.andyeap.nodev.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Token radius, spacing, ikon, dan elevasi (lihat `DESIGN.md` bagian 4 dan 6). */
@Immutable
data class NodevDimens(
    val radiusMd: Dp = 16.dp,
    val radiusLg: Dp = 24.dp,
    val radiusXl: Dp = 28.dp,
    val radius2xl: Dp = 32.dp,
    val radiusPill: Dp = 999.dp,
    val iconSm: Dp = 16.dp,
    val iconMd: Dp = 20.dp,
    val iconLg: Dp = 24.dp,
    val iconHero: Dp = 32.dp,
    val space1: Dp = 4.dp,
    val space2: Dp = 8.dp,
    val space3: Dp = 12.dp,
    val space4: Dp = 16.dp,
    val space5: Dp = 20.dp,
    val space6: Dp = 24.dp,
    val space7: Dp = 28.dp,
    val space8: Dp = 32.dp,
    val minTouchTarget: Dp = 48.dp,
    val hairline: Dp = 1.dp,
    /** Matte Surface Stepping: tanpa blur shadow dan tanpa tonal elevation. */
    val elevation: Dp = 0.dp,
    val pressedScale: Float = 0.97f,
)

val LocalNodevDimens = staticCompositionLocalOf { NodevDimens() }
