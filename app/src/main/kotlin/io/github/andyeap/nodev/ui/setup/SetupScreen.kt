package io.github.andyeap.nodev.ui.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.ui.components.DialState
import io.github.andyeap.nodev.ui.components.NodevButton
import io.github.andyeap.nodev.ui.components.NodevButtonStyle
import io.github.andyeap.nodev.ui.components.NodevInfoBanner
import io.github.andyeap.nodev.ui.components.NodevPowerDial
import io.github.andyeap.nodev.ui.components.NodevScreen
import io.github.andyeap.nodev.ui.theme.NodevTheme

/**
 * Layar **Setup Grant**: dial kompak `SETUP`, perintah ADB, aksi salin/cek, dan tips OEM.
 * [checkMissing] `true` bila "Cek izin" baru ditekan dan izin belum terdeteksi; salinan perintah dikonfirmasi lokal.
 */
@Composable
fun SetupScreen(
    tip: OemTip,
    checkMissing: Boolean,
    onCopyCommand: () -> Unit,
    onCheckPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    var copied by rememberSaveable { mutableStateOf(false) }
    val check = { copied = false; onCheckPermission() }
    val copy = { copied = true; onCopyCommand() }
    NodevScreen(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.space5),
        verticalPadding = dimens.space5,
    ) {
        NodevPowerDial(state = DialState.Setup, onClick = check, size = dimens.dialSizeCompact)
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
        val stacked = LocalDensity.current.fontScale > dimens.stackActionsFontScale
        val copyButton: @Composable (Modifier) -> Unit = { NodevButton(stringResource(R.string.action_copy_command), copy, it) }
        val checkButton: @Composable (Modifier) -> Unit = {
            NodevButton(stringResource(R.string.action_check_permission), check, it, style = NodevButtonStyle.Secondary)
        }
        if (stacked) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimens.space3)) {
                copyButton(Modifier.fillMaxWidth())
                checkButton(Modifier.fillMaxWidth())
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dimens.space3)) {
                copyButton(Modifier.weight(1f))
                checkButton(Modifier.weight(1f))
            }
        }
        when {
            checkMissing -> StatusLine(R.string.setup_status_missing, colors.warning)
            copied -> StatusLine(R.string.setup_status_copied, colors.inkSecondary)
        }
        NodevInfoBanner(title = stringResource(tip.title), message = stringResource(tip.message))
    }
}

@Composable
private fun StatusLine(text: Int, color: Color) {
    Text(
        stringResource(text),
        style = NodevTheme.typography.readout,
        color = color,
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    )
}
