package io.github.andyeap.nodev

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.home.HomeScreen
import io.github.andyeap.nodev.ui.home.HomeStateHolder
import io.github.andyeap.nodev.ui.home.WirelessConnectionState
import io.github.andyeap.nodev.ui.settings.SettingsScreen
import io.github.andyeap.nodev.ui.setup.GRANT_COMMAND
import io.github.andyeap.nodev.ui.setup.OemTip
import io.github.andyeap.nodev.ui.setup.SetupScreen
import kotlinx.coroutines.delay

/** Akar navigasi: Setup selama **Setup Grant** belum ada, lalu Home dengan Pengaturan. */
@Composable
fun NodevApp(
    holder: HomeStateHolder,
    onCopyCommand: (String) -> Unit,
    onOpenDeveloperOptions: () -> Unit = {},
    onOpenNotificationAccess: () -> Unit = {},
) {
    val ui = holder.ui
    var showSettings by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(ui.wirelessConnection) {
        if (ui.wirelessConnection is WirelessConnectionState.Connected) {
            while (true) {
                val remaining = holder.remainingWirelessTtlMillis() ?: break
                delay(remaining + 1L)
                holder.refresh()
            }
        }
    }
    when {
        ui.dial == DialState.Setup -> SetupScreen(
            tip = OemTip.forManufacturer(holder.manufacturer),
            checkMissing = ui.setupCheckMissing,
            onCopyCommand = { onCopyCommand(GRANT_COMMAND) },
            onCheckPermission = holder::onCheckPermission,
        )
        showSettings -> {
            BackHandler { showSettings = false }
            val settings = holder.settings
            SettingsScreen(
                ui = settings.ui,
                onBack = { showSettings = false },
                onDebuggingSyncChange = settings::onDebuggingSyncChange,
                onAdbRestoreChange = settings::onAdbRestoreChange,
                onOpenDeveloperOptions = onOpenDeveloperOptions,
                onOpenNotificationAccess = onOpenNotificationAccess,
            )
        }
        else -> HomeScreen(
            ui = ui,
            onToggle = holder::onDialClick,
            onRetry = holder::onRetryClick,
            onDismissError = holder::onDismissError,
            onOpenSettings = { showSettings = true },
            onChannelToggle = holder::onChannelClick,
        )
    }
}
