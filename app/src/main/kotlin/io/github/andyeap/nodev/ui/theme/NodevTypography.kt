package io.github.andyeap.nodev.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.andyeap.nodev.R

/** Pairing penuh dua font OFL-1.1 tanpa Sans-Serif (lihat `DESIGN.md` bagian 5). */
@OptIn(ExperimentalTextApi::class)
object NodevFonts {
    /** Dot-matrix untuk display (brand, status dial, judul layar), hanya dari 22sp ke atas. */
    val Doto: FontFamily = FontFamily(
        Font(R.font.doto_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
        Font(R.font.doto_variable, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    )

    /** Monospace untuk body, label, dan readout. */
    val Mono: FontFamily = FontFamily(
        Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
        Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
        Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
    )
}

private const val TABULAR_NUMBERS = "tnum"

/** Skala tipografi `NodevTheme` v2.2. Floor absolut `11.sp`. */
@Immutable
object NodevTypography {
    val dialStatus = TextStyle(
        fontFamily = NodevFonts.Doto, fontWeight = FontWeight.Bold,
        fontSize = 36.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp,
    )
    val brand = TextStyle(
        fontFamily = NodevFonts.Doto, fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.5.sp,
    )
    /** Judul kartu dan ubin. Mono, bukan Doto: dot-matrix di bawah 22sp menutup kurang dari separuh tinta Mono. */
    val title = TextStyle(
        fontFamily = NodevFonts.Mono, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.6.sp, fontFeatureSettings = TABULAR_NUMBERS,
    )
    val body = TextStyle(
        fontFamily = NodevFonts.Mono, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 22.sp, fontFeatureSettings = TABULAR_NUMBERS,
    )
    val eyebrow = TextStyle(
        fontFamily = NodevFonts.Mono, fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp, lineHeight = 16.sp, fontFeatureSettings = TABULAR_NUMBERS,
    )
    val readout = TextStyle(
        fontFamily = NodevFonts.Mono, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 18.sp, fontFeatureSettings = TABULAR_NUMBERS,
    )
    val button = TextStyle(
        fontFamily = NodevFonts.Mono, fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp, lineHeight = 20.sp, fontFeatureSettings = TABULAR_NUMBERS,
    )
}
