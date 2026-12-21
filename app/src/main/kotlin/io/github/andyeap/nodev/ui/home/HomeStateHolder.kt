package io.github.andyeap.nodev.ui.home

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.andyeap.nodev.core.NodevController
import io.github.andyeap.nodev.core.ToggleOutcome
import io.github.andyeap.nodev.platform.DebugChannel
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.platform.PlatformGateway
import io.github.andyeap.nodev.platform.WIRELESS_PEER_TTL_MILLIS
import io.github.andyeap.nodev.platform.WirelessNotificationState
import io.github.andyeap.nodev.platform.WirelessPeer
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.settings.SettingsStateHolder

/** Status koneksi ringkas untuk ubin `WIRELESS` di layar Home. */
@Immutable
sealed interface WirelessConnectionState {
    data object Off : WirelessConnectionState
    data object Active : WirelessConnectionState
    data object ConnectedGeneric : WirelessConnectionState
    data class Connected(val host: String) : WirelessConnectionState
}

@Immutable
data class HomeUiState(
    val dial: DialState,
    val usbDebugging: Boolean,
    val wirelessDebugging: Boolean,
    val error: PersistentError?,
    /** `true` hanya sesudah pengguna menekan "Cek izin" dan izin masih belum terdeteksi. */
    val setupCheckMissing: Boolean = false,
    val wirelessConnection: WirelessConnectionState =
        if (dial == DialState.On && wirelessDebugging) WirelessConnectionState.Active else WirelessConnectionState.Off,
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

    /** "Cek izin" di layar Setup. Berbeda dari [refresh], hasilnya yang masih kosong ikut dilaporkan ke pengguna. */
    fun onCheckPermission() {
        val read = read()
        ui = read.copy(setupCheckMissing = read.dial == DialState.Setup)
        settings.refresh()
    }

    fun onDialClick() {
        if (controller.toggle() is ToggleOutcome.Applied) onToggled()
        refresh()
    }

    /** Ketuk ubin USB atau Wireless di Home. Haptik hanya saat perubahan terverifikasi. */
    fun onChannelClick(channel: DebugChannel) {
        if (controller.toggleChannel(channel) is ToggleOutcome.Applied) onToggled()
        refresh()
    }

    /**
     * `Coba lagi` pada banner mengulang langkah yang gagal saja: satu kanal (error kanal), langkah kanal setelah
     * Developer Options berubah (`partial`), atau **Soft Toggle** penuh (state tidak berubah sama sekali).
     */
    fun onRetryClick() {
        val error = gateway.loadPersistentError()
        val channel = error?.channel
        val outcome = when {
            channel != null -> controller.toggleChannel(channel)
            error?.partial == true -> controller.retryChannels()
            else -> controller.toggle()
        }
        if (outcome is ToggleOutcome.Applied) onToggled()
        refresh()
    }

    fun onDismissError() {
        gateway.clearPersistentError()
        refresh()
    }

    /** Memantau perubahan **WirelessPeer** dari broadcast receiver dan menyegarkan [ui]. */
    fun observeWirelessPeerChanges(): () -> Unit = gateway.observeWirelessPeerChanges { refresh() }

    /** Sisa umur TTL **WirelessPeer** yang sedang aktif, atau `null` bila tidak ada peer valid. */
    fun remainingWirelessTtlMillis(): Long? {
        val peer = gateway.loadWirelessPeer() ?: return null
        return validPeerRemainingMillis(peer)
    }

    private fun validPeerRemainingMillis(peer: WirelessPeer): Long? {
        val age = gateway.nowMillis() - peer.lastSeenMillis
        if (age < 0L || age > WIRELESS_PEER_TTL_MILLIS) return null
        return WIRELESS_PEER_TTL_MILLIS - age
    }

    private fun read(): HomeUiState {
        val state = controller.readState()
        val dial = when {
            !gateway.hasSetupGrant() -> DialState.Setup
            state.developerOptions -> DialState.On
            else -> DialState.Off
        }
        val wirelessConnection = resolveWirelessConnection(state.developerOptions, state.wirelessDebugging)
        return HomeUiState(
            dial = dial,
            usbDebugging = state.usbDebugging,
            wirelessDebugging = state.wirelessDebugging,
            error = gateway.loadPersistentError(),
            wirelessConnection = wirelessConnection,
        )
    }

    private fun resolveWirelessConnection(developerOptions: Boolean, wirelessDebugging: Boolean): WirelessConnectionState {
        val storedPeer = gateway.loadWirelessPeer()
        if (!developerOptions || !wirelessDebugging) {
            if (storedPeer != null) gateway.clearWirelessPeer()
            return WirelessConnectionState.Off
        }
        val notificationState = gateway.wirelessNotificationState()
        if (notificationState == WirelessNotificationState.Inactive) {
            if (storedPeer != null) gateway.clearWirelessPeer()
            return WirelessConnectionState.Active
        }
        if (storedPeer != null) {
            if (validPeerRemainingMillis(storedPeer) != null) {
                return WirelessConnectionState.Connected(storedPeer.host)
            }
            gateway.clearWirelessPeer()
        }
        return if (notificationState == WirelessNotificationState.Active) {
            WirelessConnectionState.ConnectedGeneric
        } else {
            WirelessConnectionState.Active
        }
    }
}
