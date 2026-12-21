package io.github.andyeap.nodev.core

import androidx.compose.runtime.Immutable
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.platform.PlatformGateway
import io.github.andyeap.nodev.platform.WriteResult

/** **Developer State**: kondisi gabungan Developer Options, USB Debugging, dan Wireless Debugging. */
@Immutable
data class DeveloperState(
    val developerOptions: Boolean,
    val usbDebugging: Boolean,
    val wirelessDebugging: Boolean,
)

sealed interface ToggleOutcome {
    /** **Soft Toggle** berhasil dan terverifikasi lewat read-after-write. */
    data class Applied(val state: DeveloperState) : ToggleOutcome

    /** **Setup Grant** belum diberikan. */
    data object NeedsSetup : ToggleOutcome

    /** Penulisan tampak berhasil tetapi nilai aktual tidak berubah. [state] adalah nilai aktual. */
    data class Failed(val error: PersistentError, val state: DeveloperState) : ToggleOutcome
}

/** Orkestrator **Soft Toggle** di atas [PlatformGateway]. */
class NodevController(private val gateway: PlatformGateway) {

    fun readState(): DeveloperState = DeveloperState(
        developerOptions = gateway.read(GlobalSetting.DevelopmentSettings),
        usbDebugging = gateway.read(GlobalSetting.UsbDebugging),
        wirelessDebugging = gateway.read(GlobalSetting.WirelessDebugging),
    )

    fun toggle(): ToggleOutcome {
        val target = !gateway.read(GlobalSetting.DevelopmentSettings)
        if (gateway.write(GlobalSetting.DevelopmentSettings, target) == WriteResult.NotGranted) {
            return ToggleOutcome.NeedsSetup
        }
        val actual = readState()
        if (actual.developerOptions != target) {
            val error = if (gateway.isAdvancedProtectionActive()) PersistentError.Aapm else PersistentError.ReadAfterWrite
            gateway.savePersistentError(error)
            return ToggleOutcome.Failed(error, actual)
        }
        gateway.clearPersistentError()
        gateway.requestSurfaceRefresh()
        return ToggleOutcome.Applied(actual)
    }
}
