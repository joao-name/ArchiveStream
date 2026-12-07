package com.archivestream.tv.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.data.remote.control.RemoteServerState
import com.archivestream.tv.ui.components.QrCodeGenerator
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelInset

internal fun LazyListScope.settingsRemoteTabItems(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    item(key = "remote_control_section") {
        SettingsRemoteControlSection(
            remoteState = uiState.remoteServerState,
            onStartRemoteControl = viewModel::startRemoteControl,
            onStopRemoteControl = viewModel::stopRemoteControl,
            onRegenerateToken = viewModel::regenerateRemoteToken
        )
    }
}

@Composable
private fun SettingsRemoteControlSection(
    remoteState: RemoteServerState,
    onStartRemoteControl: () -> Unit,
    onStopRemoteControl: () -> Unit,
    onRegenerateToken: () -> Unit
) {
    val qrBitmap = remember(remoteState.pairUrl) {
        if (remoteState.pairUrl.isNotBlank()) {
            QrCodeGenerator.generateBitmap(remoteState.pairUrl, sizePx = 380)
        } else {
            null
        }
    }

    SettingsCardSection(title = stringResource(R.string.settings_remote_section)) {
        Text(
            text = stringResource(R.string.settings_remote_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        RemoteControlActionRow(
            isRunning = remoteState.isRunning,
            onToggleRunning = {
                if (remoteState.isRunning) onStopRemoteControl() else onStartRemoteControl()
            },
            onRegenerateToken = onRegenerateToken
        )

        RemoteStatusBody(remoteState = remoteState, qrBitmap = qrBitmap)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemoteControlActionRow(
    isRunning: Boolean,
    onToggleRunning: () -> Unit,
    onRegenerateToken: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onToggleRunning,
            shape = vaultButtonShape(),
            colors = if (isRunning) secondaryVaultButtonColors() else primaryVaultButtonColors()
        ) {
            Icon(
                imageVector = Icons.Rounded.SettingsRemote,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isRunning) R.string.settings_remote_disable else R.string.settings_remote_enable
                )
            )
        }

        if (isRunning) {
            Button(
                onClick = onRegenerateToken,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.settings_remote_new_token))
            }
        }
    }
}

@Composable
private fun RemoteStatusBody(
    remoteState: RemoteServerState,
    qrBitmap: ImageBitmap?
) {
    if (remoteState.errorMessage == "no_wifi") {
        Text(
            text = stringResource(R.string.settings_remote_no_wifi),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.AlertCoral
        )
        return
    }
    if (remoteState.isRunning && qrBitmap != null) {
        RemotePairingQrCard(remoteState = remoteState, qrBitmap = qrBitmap)
    }
}

@Composable
private fun RemotePairingQrCard(
    remoteState: RemoteServerState,
    qrBitmap: ImageBitmap
) {
    val qrShape = RoundedCornerShape(vaultEffectiveRadius(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(208.dp)
                .clip(qrShape)
                .background(Color.White)
                .border(2.dp, VaultPalette.HighlightYellow, qrShape)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = qrBitmap,
                contentDescription = remoteState.pairUrl,
                modifier = Modifier.fillMaxSize()
            )
        }

        RemotePairingDetailsColumn(
            pairUrl = remoteState.pairUrl,
            backupNotice = remoteState.lastBackupNotice,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RemotePairingDetailsColumn(
    pairUrl: String,
    backupNotice: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_remote_active_badge),
            style = MaterialTheme.typography.labelLarge,
            color = VaultPalette.OsdGreenBright
        )
        ScrollingText(
            text = pairUrl,
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.HighlightYellowBright,
            alwaysScroll = true,
            unfocusedMaxLines = 1
        )
        Text(
            text = stringResource(R.string.settings_remote_steps),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        if (!backupNotice.isNullOrBlank()) {
            Text(
                text = backupNotice,
                style = MaterialTheme.typography.labelLarge,
                color = VaultPalette.OsdGreenBright
            )
        }
    }
}
