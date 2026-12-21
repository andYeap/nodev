package io.github.andyeap.nodev.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.platform.PersistentError
import io.github.andyeap.nodev.ui.components.NodevChannelWidgetTile
import io.github.andyeap.nodev.ui.components.NodevErrorBanner
import io.github.andyeap.nodev.ui.components.NodevIconButton
import io.github.andyeap.nodev.ui.components.NodevIcons
import io.github.andyeap.nodev.ui.components.NodevPowerDial
import io.github.andyeap.nodev.ui.components.NodevScreen
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Home ultra-lapang: brand, satu dial utama, error persisten bila ada, dan dock 2 ubin status. */
@Composable
fun HomeScreen(
    ui: HomeUiState,
    onToggle: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    NodevScreen(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.space6),
    ) {
        Box(Modifier.fillMaxWidth().padding(top = dimens.space2).height(64.dp), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.brand),
                style = NodevTheme.typography.brand,
                color = colors.inkPrimary,
            )
            NodevIconButton(
                icon = NodevIcons.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                onClick = onOpenSettings,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
        NodevPowerDial(state = ui.dial, onClick = onToggle)
        ui.error?.let { error ->
            NodevErrorBanner(
                message = stringResource(error.messageRes()),
                onRetry = onRetry,
                onDismiss = onDismissError,
            )
        }
        Row(Modifier.fillMaxWidth().padding(bottom = dimens.space6), horizontalArrangement = Arrangement.spacedBy(dimens.space3)) {
            ChannelTile(R.string.channel_usb, ui.usbDebugging, Modifier.weight(1f))
            ChannelTile(R.string.channel_wireless, ui.wirelessDebugging, Modifier.weight(1f))
        }
    }
}

@StringRes
private fun PersistentError.messageRes(): Int = when (this) {
    PersistentError.Aapm, PersistentError.ChannelsAapm -> R.string.error_aapm
    PersistentError.ReadAfterWrite -> R.string.error_read_after_write
    PersistentError.ChannelsReadAfterWrite -> R.string.error_channels
}

@Composable
private fun ChannelTile(title: Int, active: Boolean, modifier: Modifier) {
    NodevChannelWidgetTile(
        title = stringResource(title),
        status = stringResource(if (active) R.string.dial_status_on else R.string.dial_status_off),
        active = active,
        onActiveChange = {},
        enabled = false,
        modifier = modifier,
    )
}
