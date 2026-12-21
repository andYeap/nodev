package io.github.andyeap.nodev.ui.home

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.andyeap.nodev.core.NodevController
import io.github.andyeap.nodev.core.ToggleOutcome
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.platform.PlatformGateway
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.settings.SettingsStateHolder

@Immutable
data class HomeUiState(
    val dial: DialState,
    val usbDebugging: Boolean,
    val wirelessDebugging: Boolean,
    val error: PersistentError?,
)

/** Menjembatani layar Home dan [NodevController]. [onToggled] dipanggil hanya saat **Soft Toggle** berhasil (haptik). */
class HomeStateHolder(
    private val gateway: PlatformGateway,
    private val onToggled: () -> Unit,
) {
    private val controller = NodevController(gateway)

    val settings = SettingsStateHolder(gateway)

    val manufacturer: String get() = gateway.manufacturer()

    var ui by mutableStateOf(read())
        private set

    fun refresh() {
        ui = read()
        settings.refresh()
    }

    fun onDialClick() {
        if (controller.toggle() is ToggleOutcome.Applied) onToggled()
        refresh()
    }

    fun onDismissError() {
        gateway.clearPersistentError()
        refresh()
    }

    private fun read(): HomeUiState {
        val state = controller.readState()
        val dial = when {
            !gateway.hasSetupGrant() -> DialState.Setup
            state.developerOptions -> DialState.On
            else -> DialState.Off
        }
        return HomeUiState(dial, state.usbDebugging, state.wirelessDebugging, gateway.loadPersistentError())
    }
}
