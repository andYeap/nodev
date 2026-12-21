package io.github.andyeap.nodev.core

import androidx.compose.runtime.Immutable
import io.github.andyeap.nodev.platform.AdbSnapshot
import io.github.andyeap.nodev.platform.GlobalSetting
import io.github.andyeap.nodev.platform.NodevPolicy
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
        val policy = gateway.loadPolicy()
        val wasOn = gateway.read(GlobalSetting.DevelopmentSettings)
        val usbBefore = gateway.read(GlobalSetting.UsbDebugging)
        val target = !wasOn
        if (gateway.write(GlobalSetting.DevelopmentSettings, target) == WriteResult.NotGranted) {
            return ToggleOutcome.NeedsSetup
        }
        if (gateway.read(GlobalSetting.DevelopmentSettings) != target) return fail()
        val channelsOk = if (target) restoreAdb(policy) else syncAdb(policy, usbBefore)
        gateway.requestSurfaceRefresh()
        if (!channelsOk) return fail()
        gateway.clearPersistentError()
        return ToggleOutcome.Applied(readState())
    }

    private fun fail(): ToggleOutcome.Failed {
        val error = if (gateway.isAdvancedProtectionActive()) PersistentError.Aapm else PersistentError.ReadAfterWrite
        gateway.savePersistentError(error)
        return ToggleOutcome.Failed(error, readState())
    }

    /**
     * OFF: **Debugging Sync** mematikan kanal debugging, **ADB Restore** mengingat status USB sebelumnya.
     * Mengembalikan `false` bila pembacaan ulang menunjukkan kanal tidak berubah.
     */
    private fun syncAdb(policy: NodevPolicy, usbBefore: Boolean): Boolean {
        if (policy.adbRestore) gateway.saveAdbSnapshot(AdbSnapshot(usbBefore))
        if (!policy.debuggingSync) return true
        val channels = listOf(GlobalSetting.UsbDebugging, GlobalSetting.WirelessDebugging)
        channels.forEach { gateway.write(it, false) }
        return channels.none { gateway.read(it) }
    }

    /**
     * ON: **ADB Restore** hanya menyalakan kembali USB Debugging yang sebelumnya aktif. Status mati tidak dipaksakan
     * (agar pilihan pengguna tidak ditimpa) dan Wireless Debugging tidak pernah dinyalakan otomatis.
     */
    private fun restoreAdb(policy: NodevPolicy): Boolean {
        val snapshot = gateway.loadAdbSnapshot()
        gateway.clearAdbSnapshot()
        if (!policy.adbRestore || snapshot?.usbDebugging != true) return true
        gateway.write(GlobalSetting.UsbDebugging, true)
        return gateway.read(GlobalSetting.UsbDebugging)
    }
}
