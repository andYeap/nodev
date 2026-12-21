package io.github.andyeap.nodev.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.platform.DebugChannel
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.components.NodevChannelWidgetTile
import io.github.andyeap.nodev.ui.components.NodevErrorBanner
import io.github.andyeap.nodev.ui.components.NodevIconButton
import io.github.andyeap.nodev.ui.components.NodevIcons
import io.github.andyeap.nodev.ui.components.NodevPowerDial
import io.github.andyeap.nodev.ui.components.NodevScreen
import io.github.andyeap.nodev.ui.theme.NodevTheme

/**
 * Home: brand di atas, dial utama beserta penjelasannya di tengah ruang bebas, error persisten bila ada,
 * dan dock dua ubin kanal menempel ke dasar. Ubin kanal hanya bisa diketuk saat Developer Options menyala.
 */
@Composable
fun HomeScreen(
    ui: HomeUiState,
    onToggle: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onOpenSettings: () -> Unit,
    onChannelToggle: (DebugChannel) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val dimens = NodevTheme.dimens
    NodevScreen(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        fillHeight = true,
    ) {
        HomeHeader(active = ui.dial == DialState.On, onOpenSettings = onOpenSettings)
        Column(
            Modifier.fillMaxWidth().padding(vertical = dimens.space6),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimens.space5),
        ) {
            NodevPowerDial(state = ui.dial, onClick = onToggle)
            DialCaption(on = ui.dial == DialState.On)
            ui.error?.let { error ->
                NodevErrorBanner(
                    message = stringResource(error.messageRes()),
                    onRetry = onRetry,
                    onDismiss = onDismissError,
                )
            }
        }
        val interactive = ui.dial == DialState.On
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Max).padding(bottom = dimens.space6),
            horizontalArrangement = Arrangement.spacedBy(dimens.space3),
        ) {
            ChannelTile(
                title = R.string.channel_usb,
                active = ui.usbDebugging,
                enabled = interactive,
                onToggle = { onChannelToggle(DebugChannel.Usb) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            WirelessChannelTile(
                active = ui.wirelessDebugging,
                connection = ui.wirelessConnection,
                enabled = interactive,
                onToggle = { onChannelToggle(DebugChannel.Wireless) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun HomeHeader(active: Boolean, onOpenSettings: () -> Unit) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    Row(
        Modifier.fillMaxWidth().padding(top = dimens.space2).height(dimens.topBarHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = stringResource(R.string.brand), style = NodevTheme.typography.brand, color = colors.inkPrimary)
        if (active) {
            Spacer(Modifier.width(dimens.space2))
            Box(Modifier.size(dimens.signalDot).background(colors.accentSignal, CircleShape).clearAndSetSemantics { })
        }
        Spacer(Modifier.weight(1f))
        NodevIconButton(
            icon = NodevIcons.Settings,
            contentDescription = stringResource(R.string.cd_settings),
            onClick = onOpenSettings,
        )
    }
}

@Composable
private fun DialCaption(on: Boolean) {
    val colors = NodevTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(NodevTheme.dimens.space1)) {
        Text(
            stringResource(if (on) R.string.home_state_on else R.string.home_state_off),
            style = NodevTheme.typography.title,
            color = colors.inkPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(if (on) R.string.home_hint_turn_off else R.string.home_hint_turn_on),
            style = NodevTheme.typography.body,
            color = colors.inkSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@StringRes
private fun PersistentError.messageRes(): Int = when (this) {
    PersistentError.Aapm, PersistentError.ChannelsAapm, PersistentError.UsbAapm, PersistentError.WirelessAapm -> R.string.error_aapm
    PersistentError.ReadAfterWrite -> R.string.error_read_after_write
    PersistentError.ChannelsReadAfterWrite -> R.string.error_channels
    PersistentError.UsbReadAfterWrite -> R.string.error_usb_write
    PersistentError.WirelessReadAfterWrite -> R.string.error_wireless_write
}

@Composable
private fun ChannelTile(title: Int, active: Boolean, enabled: Boolean, onToggle: () -> Unit, modifier: Modifier) {
    NodevChannelWidgetTile(
        title = stringResource(title),
        status = stringResource(if (active) R.string.dial_status_on else R.string.dial_status_off),
        active = active,
        onActiveChange = { onToggle() },
        enabled = enabled,
        modifier = modifier,
    )
}

@Composable
private fun WirelessChannelTile(
    active: Boolean,
    connection: WirelessConnectionState,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier,
) {
    val status = when (connection) {
        WirelessConnectionState.Off -> stringResource(R.string.tile_state_off)
        WirelessConnectionState.Active -> stringResource(R.string.tile_state_on)
        WirelessConnectionState.ConnectedGeneric -> stringResource(R.string.wireless_state_connected_generic)
        is WirelessConnectionState.Connected -> connection.host
    }
    val stateDesc = when (connection) {
        WirelessConnectionState.Off -> stringResource(R.string.tile_state_off)
        WirelessConnectionState.Active -> stringResource(R.string.tile_state_on)
        WirelessConnectionState.ConnectedGeneric -> stringResource(R.string.wireless_state_connected_generic)
        is WirelessConnectionState.Connected -> stringResource(R.string.wireless_state_connected, connection.host)
    }
    NodevChannelWidgetTile(
        title = stringResource(R.string.channel_wireless),
        status = status,
        active = active,
        onActiveChange = { onToggle() },
        enabled = enabled,
        stateDescriptionText = stateDesc,
        modifier = modifier,
    )
}
