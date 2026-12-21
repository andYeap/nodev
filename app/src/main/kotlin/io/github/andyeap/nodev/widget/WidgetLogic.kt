package io.github.andyeap.nodev.widget

import io.github.andyeap.nodev.core.NodevController
import io.github.andyeap.nodev.core.ToggleOutcome
import io.github.andyeap.nodev.platform.PlatformGateway

enum class WidgetVisual { On, Off, Setup }

data class WidgetModel(val visual: WidgetVisual, val adbOn: Boolean)

sealed interface TapFeedback {
    data class Toggled(val on: Boolean) : TapFeedback
    data object NeedsSetup : TapFeedback
    data object Failed : TapFeedback
}

/** Logika Home Screen Widget di atas [NodevController]; terpisah dari `RemoteViews` agar bisa diuji di JVM. */
class WidgetLogic(private val gateway: PlatformGateway) {

    private val controller = NodevController(gateway)

    fun model(): WidgetModel {
        if (!gateway.hasSetupGrant()) return WidgetModel(WidgetVisual.Setup, adbOn = false)
        val state = controller.readState()
        return WidgetModel(
            visual = if (state.developerOptions) WidgetVisual.On else WidgetVisual.Off,
            adbOn = state.usbDebugging || state.wirelessDebugging,
        )
    }

    /** Selalu membaca state aktual lebih dulu (lewat controller), bukan mempercayai tampilan widget yang bisa stale. */
    fun onTap(): TapFeedback = when (val outcome = controller.toggle()) {
        is ToggleOutcome.Applied -> TapFeedback.Toggled(outcome.state.developerOptions)
        ToggleOutcome.NeedsSetup -> TapFeedback.NeedsSetup
        is ToggleOutcome.Failed, ToggleOutcome.DeveloperOptionsOff -> TapFeedback.Failed
    }
}
