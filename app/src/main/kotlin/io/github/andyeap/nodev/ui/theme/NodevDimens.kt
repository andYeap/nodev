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
    /** Cincin fokus keyboard/D-pad: tebal garis dan jarak dari tepi kontrol (`DESIGN.md` bagian 9). */
    val focusRingWidth: Dp = 2.dp,
    val focusRingGap: Dp = 4.dp,
    /** Mulai lebar ini padding horizontal layar `space6` dan konten dibatasi [maxContentWidth] (`DESIGN.md` bagian 6). */
    val wideBreakpoint: Dp = 600.dp,
    val maxContentWidth: Dp = 600.dp,
    val topBarHeight: Dp = 64.dp,
    val dialSize: Dp = 220.dp,
    val dialSizeCompact: Dp = 160.dp,
    val tileMinHeight: Dp = 132.dp,
    val signalDot: Dp = 8.dp,
    val dotRingWidth: Dp = 2.dp,
    val buttonHeight: Dp = 52.dp,
    val buttonHeightCompact: Dp = 48.dp,
    val switchWidth: Dp = 52.dp,
    val switchHeight: Dp = 28.dp,
    val switchThumb: Dp = 22.dp,
    val switchInset: Dp = 3.dp,
    /** Cincin dial: `ON` di atas Signal Red, `OFF` di atas permukaan netral (>= 3:1, diuji di `NodevColorsTest`). */
    val ringOnAlpha: Float = 0.75f,
    val ringOffAlpha: Float = 0.7f,
    /** Kontrol nonaktif: tombol (`disabledAlpha`) dan ubin kanal yang tetap harus terbaca (`mutedAlpha`). */
    val disabledAlpha: Float = 0.4f,
    val mutedAlpha: Float = 0.6f,
    /** Teks di dalam dial berukuran tetap, jadi skala font dibatasi (DESIGN bagian 9). */
    val dialMaxFontScale: Float = 1.3f,
    /** Di atas skala font ini dua aksi bersisian ditumpuk agar teks tidak terpotong. */
    val stackActionsFontScale: Float = 1.3f,
    /** Matte Surface Stepping: tanpa blur shadow dan tanpa tonal elevation. */
    val elevation: Dp = 0.dp,
    val pressedScale: Float = 0.97f,
)

val LocalNodevDimens = staticCompositionLocalOf { NodevDimens() }
