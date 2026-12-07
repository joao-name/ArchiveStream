package com.archivestream.tv.ui.screens.settings

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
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
            onCheckForUpdates = viewModel::checkForUpdates,
            onStartDownload = viewModel::startUpdateDownload,
            onCancelDownload = viewModel::cancelUpdateDownload,
            onPermissionResult = viewModel::onInstallPermissionResult,
            onRequirePermission = viewModel::requireInstallPermission,
            onInstallLaunchFailed = viewModel::notifyInstallLaunchFailed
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
    onCheckForUpdates: () -> Unit,
    onStartDownload: (() -> Boolean) -> Unit,
    onCancelDownload: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onRequirePermission: () -> Unit,
    onInstallLaunchFailed: () -> Unit
) {
    val context = LocalContext.current
    val isBusy = updateState is AppUpdateState.Checking || updateState is AppUpdateState.Downloading
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onPermissionResult(ApkInstaller.canRequestPackageInstalls(context))
    }
    val launchInstall: (String) -> Unit = { apkPath ->
        if (!ApkInstaller.canRequestPackageInstalls(context)) {
            onRequirePermission()
        } else if (!ApkInstaller.launchApkInstaller(context, apkPath)) {
            onInstallLaunchFailed()
        }
    }

    LaunchedEffect(updateState) {
        if (updateState is AppUpdateState.ReadyToInstall) {
            launchInstall(updateState.apkPath)
        }
    }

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
            enabled = !isBusy,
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
                    if (updateState is AppUpdateState.Checking) {
                        R.string.about_checking_updates
                    } else {
                        R.string.about_check_updates
                    }
                )
            )
        }

        AboutUpdateStatusBanner(
            updateState = updateState,
            onDownloadClick = { onStartDownload { ApkInstaller.canRequestPackageInstalls(context) } },
            onCancelDownload = onCancelDownload,
            onRequestPermission = {
                try {
                    permissionLauncher.launch(ApkInstaller.createUnknownSourcesSettingsIntent(context))
                } catch (_: Exception) {
                    onInstallLaunchFailed()
                }
            },
            onInstallNow = launchInstall
        )
    }
}

@Composable
private fun AboutUpdateStatusBanner(
    updateState: AppUpdateState,
    onDownloadClick: () -> Unit,
    onCancelDownload: () -> Unit,
    onRequestPermission: () -> Unit,
    onInstallNow: (String) -> Unit
) {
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
            AboutUpdateAvailableCard(
                updateState = updateState,
                onDownloadClick = onDownloadClick
            )
        }
        is AppUpdateState.Downloading -> {
            AboutUpdateDownloadingCard(
                updateState = updateState,
                onCancelDownload = onCancelDownload
            )
        }
        is AppUpdateState.PermissionRequired -> {
            AboutUpdatePermissionCard(
                updateState = updateState,
                onRequestPermission = onRequestPermission
            )
        }
        is AppUpdateState.ReadyToInstall -> {
            AboutUpdateReadyCard(
                updateState = updateState,
                onInstallNow = { onInstallNow(updateState.apkPath) }
            )
        }
        is AppUpdateState.DownloadError -> {
            AboutUpdateDownloadErrorCard(
                updateState = updateState,
                onRetry = onDownloadClick
            )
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
private fun AboutUpdateAvailableCard(
    updateState: AppUpdateState.UpdateAvailable,
    onDownloadClick: () -> Unit
) {
    val context = LocalContext.current
    val hasDirectApk = !updateState.latest.apkDownloadUrl.isNullOrBlank()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
        if (hasDirectApk) {
            val sizeLabel = updateState.latest.apkSizeBytes
                ?.takeIf { it > 0L }
                ?.let { Formatter.formatShortFileSize(context, it) }
            Button(
                onClick = onDownloadClick,
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconStandard)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (sizeLabel != null) {
                        stringResource(R.string.about_update_download_now, sizeLabel)
                    } else {
                        stringResource(R.string.about_update_download_now_no_size)
                    }
                )
            }
        }
        Text(
            text = stringResource(
                if (hasDirectApk) R.string.about_update_qr_fallback_hint else R.string.about_update_available_hint,
                updateState.latest.htmlUrl
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun AboutUpdateDownloadingCard(
    updateState: AppUpdateState.Downloading,
    onCancelDownload: () -> Unit
) {
    val context = LocalContext.current
    val hasTotal = updateState.totalBytes > 0L
    val fraction = if (hasTotal) {
        (updateState.bytesDownloaded.toFloat() / updateState.totalBytes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val downloadedLabel = Formatter.formatShortFileSize(context, updateState.bytesDownloaded)
    val progressText = if (hasTotal) {
        val totalLabel = Formatter.formatShortFileSize(context, updateState.totalBytes)
        val percent = (fraction * 100f).toInt().coerceIn(0, 100)
        stringResource(R.string.about_update_downloading_progress, downloadedLabel, totalLabel, percent)
    } else {
        stringResource(R.string.about_update_downloading_unknown_total, downloadedLabel)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.about_update_downloading_title, updateState.latest.tagName),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.HighlightYellowBright
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(vaultEffectiveRadius(VaultPalette.CardCornerRadius)))
                .background(VaultPalette.SlateSurfaceElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (hasTotal) fraction else 0.35f)
                    .fillMaxHeight()
                    .background(VaultPalette.HighlightYellowBright)
            )
        }
        Text(
            text = progressText,
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Button(
            onClick = onCancelDownload,
            shape = vaultButtonShape(),
            colors = secondaryVaultButtonColors()
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.about_update_cancel_download))
        }
    }
}

@Composable
private fun AboutUpdatePermissionCard(
    updateState: AppUpdateState.PermissionRequired,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.about_update_permission_title),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.HighlightYellowBright
        )
        Text(
            text = stringResource(R.string.about_update_permission_desc, updateState.latest.tagName),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Button(
            onClick = onRequestPermission,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors()
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.about_update_open_permission_settings))
        }
    }
}

@Composable
private fun AboutUpdateReadyCard(
    updateState: AppUpdateState.ReadyToInstall,
    onInstallNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.about_update_ready_title, updateState.latest.tagName),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.OsdGreenBright
        )
        Text(
            text = stringResource(R.string.about_update_ready_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Button(
            onClick = onInstallNow,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors()
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.about_update_install_now))
        }
    }
}

@Composable
private fun AboutUpdateDownloadErrorCard(
    updateState: AppUpdateState.DownloadError,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.about_update_download_error_title, updateState.latest.tagName),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.AlertCoral
        )
        Text(
            text = resolveUpdateErrorText(updateState.reason),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.ManilaFocus
        )
        Button(
            onClick = onRetry,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors()
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.about_update_retry_download))
        }
        Text(
            text = stringResource(R.string.about_update_qr_fallback_hint, updateState.latest.htmlUrl),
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
