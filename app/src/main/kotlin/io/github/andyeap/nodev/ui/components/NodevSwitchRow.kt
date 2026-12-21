package io.github.andyeap.nodev.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import io.github.andyeap.nodev.ui.theme.NodevTheme

/** Baris pengaturan seukuran kartu: judul, keterangan, dan [NodevSwitchTrack]; seluruh baris adalah satu target sentuh. */
@Composable
fun NodevSwitchRow(
    title: String,
    body: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = NodevTheme.colors
    val dimens = NodevTheme.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .nodevFocusRing(dimens.radiusLg)
            .clip(RoundedCornerShape(dimens.radiusLg))
            .background(colors.surface)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(dimens.space4),
        horizontalArrangement = Arrangement.spacedBy(dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimens.space1)) {
            Text(title, style = NodevTheme.typography.button, color = colors.inkPrimary)
            Text(body, style = NodevTheme.typography.readout, color = colors.inkSecondary)
        }
        NodevSwitchTrack(checked)
    }
}
