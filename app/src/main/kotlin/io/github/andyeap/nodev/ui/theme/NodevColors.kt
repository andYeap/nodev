package io.github.andyeap.nodev.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Token warna `NodevTheme` v2.2 (lihat `DESIGN.md` bagian 3). Satu-satunya tempat hex boleh muncul. */
@Immutable
data class NodevColors(
    val canvas: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val activeSurface: Color,
    val onActive: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val borderDefault: Color,
    val accentSignal: Color,
    val signalSurface: Color,
    val onSignal: Color,
    val signalOnActive: Color,
    val warning: Color,
    val warningSurface: Color,
    val error: Color,
    val errorSurface: Color,
    val info: Color,
    val infoSurface: Color,
)

/** Matte Stone. */
val NodevLightColors = NodevColors(
    canvas = Color(0xFFEFEFF2),
    surface = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFE2E3E8),
    activeSurface = Color(0xFF141518),
    onActive = Color(0xFFF5F6F8),
    inkPrimary = Color(0xFF111215),
    inkSecondary = Color(0xFF4E525B),
    inkMuted = Color(0xFF565B65),
    borderDefault = Color(0xFFDCDDE2),
    accentSignal = Color(0xFFD71921),
    signalSurface = Color(0xFFD71921),
    onSignal = Color(0xFFFFFFFF),
    signalOnActive = Color(0xFFE5252C),
    warning = Color(0xFF9F4A07),
    warningSurface = Color(0xFFFEF3C7),
    error = Color(0xFFB91C1C),
    errorSurface = Color(0xFFFEE2E2),
    info = Color(0xFF1D4ED8),
    infoSurface = Color(0xFFDBEAFE),
)

/** Matte Obsidian. */
val NodevDarkColors = NodevColors(
    canvas = Color(0xFF0D0E11),
    surface = Color(0xFF181A1F),
    surfaceSubtle = Color(0xFF23262E),
    activeSurface = Color(0xFFF3F4F6),
    onActive = Color(0xFF111215),
    inkPrimary = Color(0xFFF3F4F6),
    inkSecondary = Color(0xFFA3A8B2),
    inkMuted = Color(0xFF8C929D),
    borderDefault = Color(0xFF2A2D36),
    accentSignal = Color(0xFFFF453A),
    signalSurface = Color(0xFFD71921),
    onSignal = Color(0xFFFFFFFF),
    signalOnActive = Color(0xFFD71921),
    warning = Color(0xFFFBBF24),
    warningSurface = Color(0xFF2B2110),
    error = Color(0xFFF87171),
    errorSurface = Color(0xFF2D1416),
    info = Color(0xFF60A5FA),
    infoSurface = Color(0xFF132238),
)

val LocalNodevColors = staticCompositionLocalOf { NodevLightColors }
