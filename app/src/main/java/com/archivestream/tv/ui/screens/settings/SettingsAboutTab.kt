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
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppProjectLinks
import com.archivestream.tv.domain.model.AppUpdateErrorReason
import com.archivestream.tv.domain.model.AppUpdateState
import com.archivestream.tv.ui.components.QrCodeGenerator
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.VaultChipBadge
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelInset

internal fun LazyListScope.settingsAboutTabItems(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    item(key = "about_version_update") {
        AboutVersionUpdateSection(
            updateState = uiState.updateState,
            onCheckForUpdates = viewModel::checkForUpdates
        )
    }

    item(key = "about_project_community") {
        AboutProjectCommunitySection()
    }

    item(key = "about_disclaimer_donate") {
        AboutDisclaimerDonateSection()
    }

    item(key = "about_credits") {
        AboutCreditsSection()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutVersionUpdateSection(
    updateState: AppUpdateState,
    onCheckForUpdates: () -> Unit
) {
    val isChecking = updateState is AppUpdateState.Checking
    SettingsCardSection(title = stringResource(R.string.about_version_section)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VaultChipBadge(
                text = stringResource(
                    R.string.about_version_badge,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE
                ),
                emphasized = true
            )
            VaultChipBadge(
                text = stringResource(R.string.about_license_badge),
                subtle = true
            )
            VaultChipBadge(
                text = stringResource(R.string.about_client_only_badge),
                subtle = true
            )
        }

        Button(
            onClick = onCheckForUpdates,
            enabled = !isChecking,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors()
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (isChecking) R.string.about_checking_updates else R.string.about_check_updates
                )
            )
        }

        AboutUpdateStatusBanner(updateState = updateState)
    }
}

@Composable
private fun AboutUpdateStatusBanner(updateState: AppUpdateState) {
    when (updateState) {
        AppUpdateState.Idle -> {
            Text(
                text = stringResource(R.string.about_update_idle_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.MistSecondary
            )
        }
        AppUpdateState.Checking -> {
            Text(
                text = stringResource(R.string.about_checking_updates),
                style = MaterialTheme.typography.labelLarge,
                color = VaultPalette.HighlightYellowBright
            )
        }
        is AppUpdateState.UpToDate -> {
            Text(
                text = stringResource(R.string.about_update_up_to_date, updateState.currentVersion),
                style = MaterialTheme.typography.labelLarge,
                color = VaultPalette.OsdGreenBright
            )
        }
        is AppUpdateState.NoReleasePublished -> {
            Text(
                text = stringResource(R.string.about_update_no_release, updateState.currentVersion),
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.MistSecondary
            )
        }
        is AppUpdateState.UpdateAvailable -> {
            AboutUpdateAvailableCard(updateState = updateState)
        }
        is AppUpdateState.Error -> {
            Text(
                text = resolveUpdateErrorText(updateState.reason),
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.AlertCoral
            )
        }
    }
}

@Composable
private fun AboutUpdateAvailableCard(updateState: AppUpdateState.UpdateAvailable) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(
                R.string.about_update_available_title,
                updateState.latest.tagName,
                updateState.currentVersion
            ),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.HighlightYellowBright
        )
        val notes = updateState.latest.releaseNotes
        if (!notes.isNullOrBlank()) {
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.ManilaFocus
            )
        }
        Text(
            text = stringResource(R.string.about_update_available_hint, updateState.latest.htmlUrl),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun resolveUpdateErrorText(reason: AppUpdateErrorReason): String = when (reason) {
    AppUpdateErrorReason.RATE_LIMITED -> stringResource(R.string.about_update_error_rate_limit)
    AppUpdateErrorReason.NETWORK -> stringResource(R.string.about_update_error_network)
    AppUpdateErrorReason.UNKNOWN -> stringResource(R.string.about_update_error_unknown)
}

@Composable
private fun AboutProjectCommunitySection() {
    SettingsCardSection(title = stringResource(R.string.about_project_section)) {
        Text(
            text = stringResource(R.string.about_project_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Text(
            text = stringResource(R.string.about_ai_transparency_body),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        AboutQrInfoCard(
            badgeText = stringResource(R.string.about_github_qr_badge),
            url = AppProjectLinks.GITHUB_REPO_URL,
            hintText = stringResource(R.string.about_github_qr_hint)
        )
    }
}

@Composable
private fun AboutDisclaimerDonateSection() {
    SettingsCardSection(title = stringResource(R.string.about_disclaimer_section)) {
        Text(
            text = stringResource(R.string.about_disclaimer_ownership),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Text(
            text = stringResource(R.string.about_disclaimer_no_donations),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        AboutQrInfoCard(
            badgeText = stringResource(R.string.about_donate_qr_badge),
            url = AppProjectLinks.INTERNET_ARCHIVE_DONATE_URL,
            hintText = stringResource(R.string.about_donate_qr_hint)
        )
    }
}

@Composable
private fun AboutCreditsSection() {
    SettingsCardSection(title = stringResource(R.string.about_credits_section)) {
        Text(
            text = stringResource(R.string.about_credits_archive),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Text(
            text = stringResource(R.string.about_credits_stack),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        Text(
            text = stringResource(R.string.about_credits_fonts),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        Text(
            text = stringResource(R.string.about_credits_tools),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun AboutQrInfoCard(
    badgeText: String,
    url: String,
    hintText: String
) {
    val qrBitmap = remember(url) {
        QrCodeGenerator.generateBitmap(url, sizePx = 340)
    }
    val qrShape = RoundedCornerShape(vaultEffectiveRadius(8.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (qrBitmap != null) {
            Box(
                modifier = Modifier
                    .size(168.dp)
                    .clip(qrShape)
                    .background(Color.White)
                    .border(2.dp, VaultPalette.HighlightYellow, qrShape)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = qrBitmap,
                    contentDescription = url,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelLarge,
                color = VaultPalette.OsdGreenBright
            )
            ScrollingText(
                text = url,
                style = MaterialTheme.typography.titleMedium,
                color = VaultPalette.HighlightYellowBright,
                alwaysScroll = true,
                unfocusedMaxLines = 1
            )
            Text(
                text = hintText,
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.MistSecondary
            )
        }
    }
}
