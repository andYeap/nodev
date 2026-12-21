package io.github.andyeap.nodev.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = dimens.space4),
            verticalArrangement = Arrangement.spacedBy(dimens.space3),
        ) {
            Row(Modifier.fillMaxWidth().padding(top = dimens.space2), verticalAlignment = Alignment.CenterVertically) {
                NodevIconButton(NodevIcons.Back, stringResource(R.string.cd_back), onBack)
                Text(
                    stringResource(R.string.settings_title),
                    style = NodevTheme.typography.brand,
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(start = dimens.space2),
                )
            }
            SwitchRow(R.string.debugging_sync_title, R.string.debugging_sync_body, ui.debuggingSync, onDebuggingSyncChange)
            SwitchRow(R.string.adb_restore_title, R.string.adb_restore_body, ui.adbRestore, onAdbRestoreChange)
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
}

@Composable
private fun SwitchRow(title: Int, body: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimens.radiusLg))
            .background(colors.surface)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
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
