package io.github.andyeap.nodev

import androidx.compose.runtime.Composable
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.home.HomeScreen
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.setup.GRANT_COMMAND
import io.github.andyeap.nodev.ui.setup.OemTip
import io.github.andyeap.nodev.ui.setup.SetupScreen

/** Akar navigasi: Setup selama **Setup Grant** belum ada, lalu Home. */
@Composable
fun NodevApp(holder: HomeStateHolder, onCopyCommand: (String) -> Unit) {
    val ui = holder.ui
    if (ui.dial == DialState.Setup) {
        SetupScreen(
            tip = OemTip.forManufacturer(holder.manufacturer),
            onCopyCommand = { onCopyCommand(GRANT_COMMAND) },
            onCheckPermission = holder::refresh,
        )
    } else {
        HomeScreen(
            ui = ui,
            onToggle = holder::onDialClick,
            onDismissError = holder::onDismissError,
            onOpenSettings = {},
        )
    }
}
