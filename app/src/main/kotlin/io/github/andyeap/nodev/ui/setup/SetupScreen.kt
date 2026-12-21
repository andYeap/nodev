package io.github.andyeap.nodev.ui.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.components.NodevButton
import io.github.andyeap.nodev.ui.components.NodevButtonStyle
import io.github.andyeap.nodev.ui.components.NodevInfoBanner
import io.github.andyeap.nodev.ui.components.NodevPowerDial
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Layar **Setup Grant**: dial kompak `SETUP`, perintah ADB, aksi salin/cek, dan tips OEM. */
@Composable
fun SetupScreen(
    tip: OemTip,
    onCopyCommand: () -> Unit,
    onCheckPermission: () -> Unit,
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
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = dimens.space4, vertical = dimens.space5),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimens.space5),
        ) {
            NodevPowerDial(state = DialState.Setup, onClick = onCheckPermission, size = 160.dp)
            Text(stringResource(R.string.setup_title), style = NodevTheme.typography.title, color = colors.inkPrimary)
            Text(
                stringResource(R.string.setup_body),
                style = NodevTheme.typography.body,
                color = colors.inkSecondary,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceSubtle, RoundedCornerShape(dimens.radiusMd))
                    .horizontalScroll(rememberScrollState())
                    .padding(dimens.space4),
            ) {
                Text(GRANT_COMMAND, style = NodevTheme.typography.readout, color = colors.inkPrimary, softWrap = false)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimens.space3)) {
                NodevButton(stringResource(R.string.action_copy_command), onCopyCommand, Modifier.weight(1f))
                NodevButton(
                    stringResource(R.string.action_check_permission), onCheckPermission, Modifier.weight(1f),
                    style = NodevButtonStyle.Secondary,
                )
            }
            NodevInfoBanner(title = stringResource(tip.title), message = stringResource(tip.message))
        }
    }
}
