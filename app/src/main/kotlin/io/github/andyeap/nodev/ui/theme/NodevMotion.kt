package io.github.andyeap.nodev.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** `true` bila pengguna memilih *Remove Animations* (skala durasi animator `0`). */
fun isReducedMotion(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReducedMotion(context) }
}

/** Transisi polarity flip `200ms`, atau instan saat reduced motion. */
fun <T> flipSpec(reducedMotion: Boolean): AnimationSpec<T> =
    if (reducedMotion) snap() else tween(durationMillis = 200, easing = FastOutSlowInEasing)
