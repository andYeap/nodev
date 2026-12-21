package io.github.andyeap.nodev.tile

import io.github.andyeap.nodev.core.NodevController
import io.github.andyeap.nodev.platform.PlatformGateway

enum class TileStatus { NeedsSetup, Off, On, OnWithAdb }

/** Logika Quick Settings Tile di atas [NodevController]; terpisah dari `TileService` agar bisa diuji di JVM. */
class QuickTileLogic(private val gateway: PlatformGateway) {

    private val controller = NodevController(gateway)

    fun status(): TileStatus {
        if (!gateway.hasSetupGrant()) return TileStatus.NeedsSetup
        val state = controller.readState()
        return when {
            !state.developerOptions -> TileStatus.Off
            state.usbDebugging || state.wirelessDebugging -> TileStatus.OnWithAdb
            else -> TileStatus.On
        }
    }

    /**
     * Saat [locked], aksi (ON maupun OFF) selalu dibungkus [unlockAndRun]. Tanpa **Setup Grant**,
     * tile hanya mengarahkan ke Setup lewat [openSetup] dan tidak menulis apa pun.
     */
    fun onClick(locked: Boolean, unlockAndRun: (() -> Unit) -> Unit, openSetup: () -> Unit) {
        val action: () -> Unit = {
            if (gateway.hasSetupGrant()) controller.toggle() else openSetup()
        }
        if (locked) unlockAndRun(action) else action()
    }
}
