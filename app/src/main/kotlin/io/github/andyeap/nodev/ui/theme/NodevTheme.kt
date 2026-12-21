package io.github.andyeap.nodev.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object NodevTheme {
    val colors: NodevColors
        @Composable @ReadOnlyComposable get() = LocalNodevColors.current
    val dimens: NodevDimens
        @Composable @ReadOnlyComposable get() = LocalNodevDimens.current
    val typography: NodevTypography
        get() = NodevTypography
}

@Composable
fun NodevTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) NodevDarkColors else NodevLightColors
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.activeSurface, onPrimary = colors.onActive,
            background = colors.canvas, onBackground = colors.inkPrimary,
            surface = colors.surface, onSurface = colors.inkPrimary,
            surfaceVariant = colors.surfaceSubtle, onSurfaceVariant = colors.inkSecondary,
            outline = colors.borderDefault, error = colors.error,
        )
    } else {
        lightColorScheme(
            primary = colors.activeSurface, onPrimary = colors.onActive,
            background = colors.canvas, onBackground = colors.inkPrimary,
            surface = colors.surface, onSurface = colors.inkPrimary,
            surfaceVariant = colors.surfaceSubtle, onSurfaceVariant = colors.inkSecondary,
            outline = colors.borderDefault, error = colors.error,
        )
    }
    CompositionLocalProvider(
        LocalNodevColors provides colors,
        LocalNodevDimens provides NodevDimens(),
        LocalReducedMotion provides rememberReducedMotion(),
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
