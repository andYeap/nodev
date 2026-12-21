package io.github.andyeap.nodev.ui.settings

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.components.NodevButton
import io.github.andyeap.nodev.ui.components.NodevButtonStyle
import io.github.andyeap.nodev.ui.components.NodevIconButton
import io.github.andyeap.nodev.ui.components.NodevIcons
import io.github.andyeap.nodev.ui.components.NodevScreen
import io.github.andyeap.nodev.ui.components.nodevFocusRing
import io.github.andyeap.nodev.ui.components.NodevSwitchTrack
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Layar Pengaturan: kebijakan, status **Setup Grant**, dan kartu **Full Reset**. */
@Composable
fun SettingsScreen(
    ui: SettingsUiState,
    onBack: () -> Unit,
    onDebuggingSyncChange: (Boolean) -> Unit,
    onAdbRestoreChange: (Boolean) -> Unit,
    onOpenDeveloperOptions: () -> Unit,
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
        SettingsSwitchRow(R.string.debugging_sync_title, R.string.debugging_sync_body, ui.debuggingSync, onDebuggingSyncChange)
        SettingsSwitchRow(R.string.adb_restore_title, R.string.adb_restore_body, ui.adbRestore, onAdbRestoreChange)
        Card {
            Text(stringResource(R.string.setup_grant_title), style = NodevTheme.typography.button, color = colors.inkPrimary)
            Text(
                stringResource(if (ui.setupGranted) R.string.setup_grant_granted else R.string.setup_grant_missing),
                style = NodevTheme.typography.readout,
                color = if (ui.setupGranted) colors.inkSecondary else colors.warning,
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
internal fun SettingsSwitchRow(
    title: Int,
    body: Int,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    val shape = RoundedCornerShape(dimens.radiusLg)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .nodevFocusRing(source, shape)
            .clip(shape)
            .background(colors.surface)
            .toggleable(
                value = checked, interactionSource = source, indication = LocalIndication.current,
                role = Role.Switch, onValueChange = onChange,
            )
            .padding(dimens.space4),
        horizontalArrangement = Arrangement.spacedBy(dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.space1)) {
            Text(stringResource(title), style = NodevTheme.typography.button, color = colors.inkPrimary)
            Text(stringResource(body), style = NodevTheme.typography.readout, color = colors.inkSecondary)
        }
        NodevSwitchTrack(checked)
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
