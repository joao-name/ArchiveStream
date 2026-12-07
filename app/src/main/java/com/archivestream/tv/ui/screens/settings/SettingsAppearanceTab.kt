package com.archivestream.tv.ui.screens.settings

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.AppThemeGroup
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.ui.components.LocalRetroVolumePreviewTrigger
import com.archivestream.tv.ui.components.LocalSplashPreviewTrigger
import com.archivestream.tv.ui.components.RetroFilterPreviewCard
import com.archivestream.tv.ui.components.RetroVolumeOsdPreviewBar
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.scanlineIntensityLabelRes
import com.archivestream.tv.ui.components.scanlineModeLabelRes
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

internal fun LazyListScope.settingsAppearanceTabItems(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    item(key = "theme_section") {
        SettingsThemeSection(
            selectedTheme = uiState.preferences.appTheme,
            onSelectTheme = viewModel::selectTheme
        )
    }

    item(key = "splash_style_section") {
        SettingsSplashStyleSection(
            selectedStyle = uiState.preferences.splashStyle,
            onSelectStyle = viewModel::selectSplashStyle
        )
    }

    item(key = "scanline_section") {
        SettingsScanlineSection(
            selectedMode = uiState.preferences.scanlineMode,
            selectedIntensity = uiState.preferences.scanlineIntensity,
            gpuFiltersEnabled = uiState.preferences.gpuRetroFiltersEnabled,
            onSelectMode = viewModel::selectScanlineMode,
            onSelectIntensity = viewModel::selectScanlineIntensity,
            onSetGpuFiltersEnabled = viewModel::setGpuRetroFiltersEnabled
        )
    }

    item(key = "retro_volume_osd_section") {
        SettingsRetroVolumeSection(
            enabled = uiState.preferences.retroVolumeOsdEnabled,
            onSetEnabled = viewModel::setRetroVolumeOsdEnabled
        )
    }

    item(key = "player_clock_osd_section") {
        SettingsPlayerClockSection(
            enabled = uiState.preferences.playerClockEnabled,
            onSetEnabled = viewModel::setPlayerClockEnabled
        )
    }
}

@Composable
private fun SettingsThemeSection(
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    SettingsCardSection(title = stringResource(R.string.settings_theme_section)) {
        Text(
            text = stringResource(R.string.settings_theme_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppThemeGroup.entries.forEach { group ->
                ThemeGroupGrid(
                    group = group,
                    selectedTheme = selectedTheme,
                    onSelectTheme = onSelectTheme
                )
            }
        }
    }
}

@Composable
private fun ThemeGroupGrid(
    group: AppThemeGroup,
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    val groupThemes = AppTheme.entries.filter { it.group == group }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = themeGroupDisplayName(group),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.HighlightYellowBright
        )

        groupThemes.chunked(3).forEach { rowThemes ->
            ThemeGridRow(
                rowThemes = rowThemes,
                selectedTheme = selectedTheme,
                onSelectTheme = onSelectTheme
            )
        }
    }
}

@Composable
private fun ThemeGridRow(
    rowThemes: List<AppTheme>,
    selectedTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rowThemes.forEach { theme ->
            ThemeOptionCard(
                theme = theme,
                title = themeDisplayName(theme),
                selected = selectedTheme == theme,
                onClick = { onSelectTheme(theme) },
                modifier = Modifier.weight(1f)
            )
        }
        repeat(3 - rowThemes.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsSplashStyleSection(
    selectedStyle: SplashStyle,
    onSelectStyle: (SplashStyle) -> Unit
) {
    val triggerSplashPreview = LocalSplashPreviewTrigger.current
    SettingsCardSection(title = stringResource(R.string.settings_splash_style_section)) {
        Text(
            text = stringResource(R.string.settings_splash_style_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableOptionButton(
                label = stringResource(R.string.settings_splash_style_theme),
                selected = selectedStyle == SplashStyle.THEME_ADAPTIVE,
                onClick = { onSelectStyle(SplashStyle.THEME_ADAPTIVE) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_splash_style_brand),
                selected = selectedStyle == SplashStyle.BRAND_SMPTE,
                onClick = { onSelectStyle(SplashStyle.BRAND_SMPTE) }
            )
            Button(
                onClick = triggerSplashPreview,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = stringResource(R.string.settings_splash_preview))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsScanlineSection(
    selectedMode: ScanlineMode,
    selectedIntensity: RetroFilterIntensity,
    gpuFiltersEnabled: Boolean,
    onSelectMode: (ScanlineMode) -> Unit,
    onSelectIntensity: (RetroFilterIntensity) -> Unit,
    onSetGpuFiltersEnabled: (Boolean) -> Unit
) {
    SettingsCardSection(title = stringResource(R.string.settings_scanline_section)) {
        Text(
            text = stringResource(R.string.settings_scanline_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        RetroFilterPreviewCard(
            mode = selectedMode,
            intensity = selectedIntensity
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScanlineMode.entries.forEach { mode ->
                ScanlineModeChip(
                    mode = mode,
                    selected = selectedMode == mode,
                    onClick = { onSelectMode(mode) }
                )
            }
        }

        ScanlineIntensitySelectorRow(
            selectedIntensity = selectedIntensity,
            onSelectIntensity = onSelectIntensity
        )

        ScanlineExperimentalEffectsRow(
            gpuFiltersEnabled = gpuFiltersEnabled,
            onSetGpuFiltersEnabled = onSetGpuFiltersEnabled
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScanlineIntensitySelectorRow(
    selectedIntensity: RetroFilterIntensity,
    onSelectIntensity: (RetroFilterIntensity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.settings_scanline_intensity),
            style = MaterialTheme.typography.labelLarge,
            color = VaultPalette.HighlightYellowBright
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RetroFilterIntensity.entries.forEach { intensity ->
                SelectableOptionButton(
                    label = stringResource(scanlineIntensityLabelRes(intensity)),
                    selected = selectedIntensity == intensity,
                    onClick = { onSelectIntensity(intensity) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScanlineExperimentalEffectsRow(
    gpuFiltersEnabled: Boolean,
    onSetGpuFiltersEnabled: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.settings_scanline_experimental_label),
            style = MaterialTheme.typography.labelLarge,
            color = VaultPalette.HighlightYellowBright
        )
        Text(
            text = stringResource(R.string.settings_scanline_experimental_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableOptionButton(
                label = stringResource(R.string.settings_scanline_experimental_off),
                selected = !gpuFiltersEnabled,
                onClick = { onSetGpuFiltersEnabled(false) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_scanline_experimental_on),
                selected = gpuFiltersEnabled,
                onClick = { onSetGpuFiltersEnabled(true) }
            )
        }
    }
}

@Composable
private fun ScanlineModeChip(
    mode: ScanlineMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = vaultButtonShape(),
        colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = stringResource(scanlineModeLabelRes(mode)), style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsRetroVolumeSection(
    enabled: Boolean,
    onSetEnabled: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val triggerOsdPreview = LocalRetroVolumePreviewTrigger.current
    val audioDiag = remember(context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val fixed = am?.isVolumeFixed == true
        val maxVol = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 0
        fixed to maxVol
    }

    SettingsCardSection(title = stringResource(R.string.settings_retro_volume_section)) {
        Text(
            text = stringResource(R.string.settings_retro_volume_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        RetroVolumeDiagBanner(isFixedVolume = audioDiag.first, maxVolume = audioDiag.second)
        RetroVolumeOsdPreviewBar()

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableOptionButton(
                label = stringResource(R.string.settings_retro_volume_off),
                selected = !enabled,
                onClick = { onSetEnabled(false) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_retro_volume_on),
                selected = enabled,
                onClick = { onSetEnabled(true) }
            )
            Button(
                onClick = triggerOsdPreview,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = stringResource(R.string.settings_retro_volume_test))
            }
        }
    }
}

@Composable
private fun RetroVolumeDiagBanner(
    isFixedVolume: Boolean,
    maxVolume: Int
) {
    val fixedOrUnavailable = isFixedVolume || maxVolume <= 0
    Text(
        text = if (fixedOrUnavailable) {
            stringResource(R.string.settings_retro_volume_diag_fixed)
        } else {
            stringResource(R.string.settings_retro_volume_diag_ok, maxVolume)
        },
        style = MaterialTheme.typography.labelMedium,
        color = if (fixedOrUnavailable) VaultPalette.MistSecondary else VaultPalette.OsdGreenBright
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsPlayerClockSection(
    enabled: Boolean,
    onSetEnabled: (Boolean) -> Unit
) {
    SettingsCardSection(title = stringResource(R.string.settings_player_clock_section)) {
        Text(
            text = stringResource(R.string.settings_player_clock_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectableOptionButton(
                label = stringResource(R.string.settings_player_clock_on),
                selected = enabled,
                onClick = { onSetEnabled(true) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_player_clock_off),
                selected = !enabled,
                onClick = { onSetEnabled(false) }
            )
        }
    }
}
