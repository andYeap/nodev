package io.github.andyeap.nodev.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.components.NodevButton
import io.github.andyeap.nodev.ui.components.NodevButtonStyle
import io.github.andyeap.nodev.ui.components.NodevIconButton
import io.github.andyeap.nodev.ui.components.NodevIcons
import io.github.andyeap.nodev.ui.components.NodevScreen
import io.github.andyeap.nodev.ui.components.NodevSwitchRow
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Layar Pengaturan: kebijakan, status **Setup Grant**, opsi **Akses Notifikasi**, dan **Full Reset**. */
@Composable
fun SettingsScreen(
    ui: SettingsUiState,
    onBack: () -> Unit,
    onDebuggingSyncChange: (Boolean) -> Unit,
    onAdbRestoreChange: (Boolean) -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onOpenNotificationAccess: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    NodevScreen(modifier = modifier, verticalArrangement = Arrangement.spacedBy(dimens.space3)) {
        Row(Modifier.fillMaxWidth().padding(top = dimens.space2), verticalAlignment = Alignment.CenterVertically) {
            NodevIconButton(NodevIcons.Back, stringResource(R.string.cd_back), onBack)
            Text(
                stringResource(R.string.settings_title),
                style = NodevTheme.typography.brand,
                color = colors.inkPrimary,
                modifier = Modifier.padding(start = dimens.space2),
            )
        }
        NodevSwitchRow(
            stringResource(R.string.debugging_sync_title), stringResource(R.string.debugging_sync_body),
            ui.debuggingSync, onDebuggingSyncChange,
        )
        NodevSwitchRow(
            stringResource(R.string.adb_restore_title), stringResource(R.string.adb_restore_body),
            ui.adbRestore, onAdbRestoreChange,
        )
        Card {
            Text(stringResource(R.string.setup_grant_title), style = NodevTheme.typography.title, color = colors.inkPrimary)
            Text(stringResource(R.string.setup_grant_granted), style = NodevTheme.typography.readout, color = colors.inkSecondary)
        }
        Card {
            Text(stringResource(R.string.notification_access_title), style = NodevTheme.typography.title, color = colors.inkPrimary)
            Text(
                stringResource(if (ui.notificationAccessGranted) R.string.notification_access_enabled else R.string.notification_access_disabled),
                style = NodevTheme.typography.readout,
                color = colors.inkSecondary,
            )
            Text(stringResource(R.string.notification_access_body), style = NodevTheme.typography.body, color = colors.inkSecondary)
            NodevButton(
                stringResource(R.string.action_open_notification_access),
                onOpenNotificationAccess,
                Modifier.fillMaxWidth(),
                style = NodevButtonStyle.Secondary,
            )
        }
        Card {
            Text(stringResource(R.string.full_reset_title), style = NodevTheme.typography.title, color = colors.inkPrimary)
            Text(stringResource(R.string.full_reset_body), style = NodevTheme.typography.body, color = colors.inkSecondary)
            NodevButton(
                stringResource(R.string.action_open_developer_options),
                onOpenDeveloperOptions,
                Modifier.fillMaxWidth(),
                style = NodevButtonStyle.Secondary,
            )
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    val dimens = NodevTheme.dimens
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusXl))
            .background(NodevTheme.colors.surface)
            .padding(dimens.space4),
        verticalArrangement = Arrangement.spacedBy(dimens.space2),
    ) { content() }
}
