package io.github.andyeap.nodev.ui.settings

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.andyeap.nodev.platform.PlatformGateway

@Immutable
data class SettingsUiState(
    val debuggingSync: Boolean,
    val adbRestore: Boolean,
    val notificationAccessGranted: Boolean = false,
)

/** Membaca dan menyimpan kebijakan **Debugging Sync** dan **ADB Restore**. */
class SettingsStateHolder(private val gateway: PlatformGateway) {

    var ui by mutableStateOf(read())
        private set

    fun refresh() {
        ui = read()
    }

    fun onDebuggingSyncChange(enabled: Boolean) {
        gateway.savePolicy(gateway.loadPolicy().copy(debuggingSync = enabled))
        refresh()
    }

    fun onAdbRestoreChange(enabled: Boolean) {
        gateway.savePolicy(gateway.loadPolicy().copy(adbRestore = enabled))
        refresh()
    }

    private fun read(): SettingsUiState {
        val policy = gateway.loadPolicy()
        return SettingsUiState(
            debuggingSync = policy.debuggingSync,
            adbRestore = policy.adbRestore,
            notificationAccessGranted = gateway.hasNotificationAccess(),
        )
    }
}
