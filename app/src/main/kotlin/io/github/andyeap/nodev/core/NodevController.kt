package io.github.andyeap.nodev.core

import androidx.compose.runtime.Immutable
import io.github.andyeap.nodev.platform.AdbSnapshot
import io.github.andyeap.nodev.platform.DebugChannel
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

    /** Developer Options mati, jadi kanal tidak bisa diubah sendiri. */
    data object DeveloperOptionsOff : ToggleOutcome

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
        if (gateway.read(GlobalSetting.DevelopmentSettings) != target) return recordFailure(partial = false)
        if (!target) gateway.clearWirelessPeer()
        val channelsOk = if (target) applyAdbRestore(policy) else applyDebuggingSync(policy, usbBefore, rememberUsb = true)
        return finish(channelsOk)
    }

    /**
     * Menyelesaikan langkah kanal setelah **Soft Toggle** sebagian berhasil (Developer Options sudah berubah,
     * kanal belum). Tidak membalik Developer Options, jadi aman dipakai sebagai aksi `Coba lagi`.
     */
    fun retryChannels(): ToggleOutcome {
        if (!gateway.hasSetupGrant()) return ToggleOutcome.NeedsSetup
        val policy = gateway.loadPolicy()
        val on = gateway.read(GlobalSetting.DevelopmentSettings)
        val channelsOk = if (on) {
            applyAdbRestore(policy)
        } else {
            applyDebuggingSync(policy, usbBefore = gateway.read(GlobalSetting.UsbDebugging), rememberUsb = false)
                .also { if (!gateway.read(GlobalSetting.WirelessDebugging)) gateway.clearWirelessPeer() }
        }
        return finish(channelsOk)
    }

    /**
     * Membalik satu kanal debugging saat Developer Options aktif. Tidak menyentuh Developer Options maupun snapshot
     * **ADB Restore**. Gagal verifikasi disimpan sebagai [PersistentError] khusus kanal agar `Coba lagi` mengulang
     * kanal itu saja.
     */
    fun toggleChannel(channel: DebugChannel): ToggleOutcome {
        if (!gateway.hasSetupGrant()) return ToggleOutcome.NeedsSetup
        if (!gateway.read(GlobalSetting.DevelopmentSettings)) return ToggleOutcome.DeveloperOptionsOff
        val target = !gateway.read(channel.setting)
        gateway.write(channel.setting, target)
        gateway.requestSurfaceRefresh()
        if (gateway.read(channel.setting) != target) return recordChannelFailure(channel)
        if (channel == DebugChannel.Wireless && !target) gateway.clearWirelessPeer()
        gateway.clearPersistentError()
        return ToggleOutcome.Applied(readState())
    }

    private fun recordChannelFailure(channel: DebugChannel): ToggleOutcome.Failed {
        val aapm = gateway.isAdvancedProtectionActive()
        val error = when (channel) {
            DebugChannel.Usb -> if (aapm) PersistentError.UsbAapm else PersistentError.UsbReadAfterWrite
            DebugChannel.Wireless -> if (aapm) PersistentError.WirelessAapm else PersistentError.WirelessReadAfterWrite
        }
        gateway.savePersistentError(error)
        return ToggleOutcome.Failed(error, readState())
    }

    private fun finish(channelsOk: Boolean): ToggleOutcome {
        gateway.requestSurfaceRefresh()
        if (!channelsOk) return recordFailure(partial = true)
        gateway.clearPersistentError()
        return ToggleOutcome.Applied(readState())
    }

    /** Menyimpan **Persistent Error** (`Aapm` bila AAPM aktif, selain itu read-after-write) dan melapor [ToggleOutcome.Failed]. */
    private fun recordFailure(partial: Boolean): ToggleOutcome.Failed {
        val aapm = gateway.isAdvancedProtectionActive()
        val error = when {
            partial && aapm -> PersistentError.ChannelsAapm
            partial -> PersistentError.ChannelsReadAfterWrite
            aapm -> PersistentError.Aapm
            else -> PersistentError.ReadAfterWrite
        }
        gateway.savePersistentError(error)
        return ToggleOutcome.Failed(error, readState())
    }

    /**
     * OFF: **Debugging Sync** mematikan kanal debugging, **ADB Restore** mengingat status USB sebelumnya.
     * [rememberUsb] `false` pada percobaan ulang agar snapshot pertama tidak tertimpa.
     * Mengembalikan `false` bila pembacaan ulang menunjukkan kanal tidak berubah.
     */
    private fun applyDebuggingSync(policy: NodevPolicy, usbBefore: Boolean, rememberUsb: Boolean): Boolean {
        if (rememberUsb && policy.adbRestore) gateway.saveAdbSnapshot(AdbSnapshot(usbBefore))
        if (!policy.debuggingSync) return true
        val channels = listOf(GlobalSetting.UsbDebugging, GlobalSetting.WirelessDebugging)
        channels.forEach { gateway.write(it, false) }
        return channels.none { gateway.read(it) }
    }

    /**
     * ON: **ADB Restore** hanya menyalakan kembali USB Debugging yang sebelumnya aktif. Status mati tidak dipaksakan
     * (agar pilihan pengguna tidak ditimpa) dan Wireless Debugging tidak pernah dinyalakan otomatis.
     * Snapshot baru dihapus setelah pemulihan terverifikasi, supaya percobaan ulang masih bisa memakainya.
     */
    private fun applyAdbRestore(policy: NodevPolicy): Boolean {
        val snapshot = gateway.loadAdbSnapshot()
        if (!policy.adbRestore || snapshot?.usbDebugging != true) {
            gateway.clearAdbSnapshot()
            return true
        }
        gateway.write(GlobalSetting.UsbDebugging, true)
        if (!gateway.read(GlobalSetting.UsbDebugging)) return false
        gateway.clearAdbSnapshot()
        return true
    }
}
