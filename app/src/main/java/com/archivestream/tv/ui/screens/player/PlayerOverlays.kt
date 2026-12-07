package com.archivestream.tv.ui.screens.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.SubtitleTrack
import com.archivestream.tv.ui.components.LoadingScenario
import com.archivestream.tv.ui.components.NostalgicLoadingMessage
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.OsdTextShadow
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelPanel

internal fun shouldKeepScreenOn(
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean
): Boolean = !hasError && (isPlaying || isBuffering)

internal fun shouldShowPlayPauseBadge(
    isAudioMode: Boolean,
    hasError: Boolean,
    controlsVisible: Boolean,
    isPlaying: Boolean
): Boolean = !isAudioMode && !hasError && !controlsVisible && !isPlaying

internal fun shouldShowSubtitleBadge(
    isAudioMode: Boolean,
    hasError: Boolean,
    controlsVisible: Boolean
): Boolean = false

internal fun shouldShowUpNextCard(
    isAudioMode: Boolean,
    hasError: Boolean,
    hasNextVideo: Boolean,
    dismissed: Boolean,
    durationMs: Long,
    positionMs: Long,
    autoPlayNextEnabled: Boolean = true
): Boolean {
    if (!autoPlayNextEnabled || isAudioMode || hasError || !hasNextVideo || dismissed || durationMs <= 0L) {
        return false
    }
    val remainingMs = durationMs - positionMs
    val thresholdMs = if (durationMs > 20_000L) 15_000L else (durationMs / 2L).coerceAtLeast(1L)
    return remainingMs in 1L..thresholdMs
}

internal enum class BannerFocusTarget {
    NONE,
    PLAY_PAUSE,
    PLAYLIST,
    SCANLINE,
    SUBTITLES
}

internal fun resolvePostOverlayFocusTarget(
    requestedTarget: BannerFocusTarget,
    controlsVisible: Boolean,
    isAudioMode: Boolean,
    hasVideoPlaylist: Boolean,
    hasSubtitles: Boolean
): BannerFocusTarget {
    if (requestedTarget == BannerFocusTarget.NONE) return BannerFocusTarget.NONE
    if (!controlsVisible && !isAudioMode) return BannerFocusTarget.NONE
    return when (requestedTarget) {
        BannerFocusTarget.PLAYLIST -> if (hasVideoPlaylist) BannerFocusTarget.PLAYLIST else BannerFocusTarget.PLAY_PAUSE
        BannerFocusTarget.SUBTITLES -> if (hasSubtitles) BannerFocusTarget.SUBTITLES else BannerFocusTarget.PLAY_PAUSE
        BannerFocusTarget.SCANLINE -> if (!isAudioMode) BannerFocusTarget.SCANLINE else BannerFocusTarget.PLAY_PAUSE
        BannerFocusTarget.PLAY_PAUSE -> BannerFocusTarget.PLAY_PAUSE
        BannerFocusTarget.NONE -> BannerFocusTarget.NONE
    }
}

@Composable
internal fun SubtitlePickerDialog(
    tracks: List<SubtitleTrack>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { firstFocus.requestFocus() }
    }

    Dialog(onDismissRequest = onDismiss) {
        val dialogShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
        Column(
            modifier = Modifier
                .widthIn(min = 340.dp, max = 460.dp)
                .clip(dialogShape)
                .background(VaultPalette.SlateSurface)
                .border(BorderStroke(1.dp, vaultHairlineColor()), dialogShape)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.player_subtitles),
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.ManilaFocus
            )

            SubtitleOptionButton(
                label = stringResource(R.string.player_subtitles_off),
                selected = selectedId == null,
                onClick = { onSelect(null) },
                modifier = Modifier.focusRequester(firstFocus)
            )

            tracks.forEach { track ->
                SubtitleOptionButton(
                    label = track.label,
                    selected = selectedId == track.id,
                    onClick = { onSelect(track.id) }
                )
            }
        }
    }
}

@Composable
private fun SubtitleOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = vaultButtonShape(),
        colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors()
    ) {
        Text(text = label)
    }
}

@Composable
internal fun PlayerErrorOverlay(
    isUnsupported: Boolean,
    osdPalette: OsdBannerPalette,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val errorShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.PanelCornerRadius))
    Column(
        modifier = modifier
            .widthIn(max = 520.dp)
            .clip(errorShape)
            .background(osdPalette.frameBg)
            .border(BorderStroke(2.dp, VaultPalette.AlertCoral), errorShape)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(if (isUnsupported) R.string.details_unsupported_format else R.string.player_error),
            style = MaterialTheme.typography.bodyLarge,
            color = osdPalette.primaryText
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!isUnsupported) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.focusRequester(focusRequester),
                    shape = vaultButtonShape(),
                    colors = primaryVaultButtonColors()
                ) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
            Button(
                onClick = onBack,
                modifier = if (isUnsupported) Modifier.focusRequester(focusRequester) else Modifier,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(contentColor = osdPalette.primaryText),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = stringResource(R.string.action_back))
            }
        }
    }
}

@Composable
internal fun PlayerBufferingOverlay(
    osdPalette: OsdBannerPalette,
    modifier: Modifier = Modifier
) {
    val loadingShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.PanelCornerRadius))
    Box(
        modifier = modifier
            .clip(loadingShape)
            .background(osdPalette.frameBg)
            .border(BorderStroke(2.dp, osdPalette.frameBorder), loadingShape)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        NostalgicLoadingMessage(
            scenario = LoadingScenario.PLAYER_BUFFERING,
            style = MaterialTheme.typography.titleMedium,
            color = osdPalette.primaryText
        )
    }
}

@Composable
internal fun UpNextOverlayCard(
    nextUp: PlayerNextUp,
    secondsLeft: Int,
    requestInitialFocus: Boolean,
    onPlayNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val playNowFocusRequester = remember { FocusRequester() }
    LaunchedEffect(requestInitialFocus, nextUp.key) {
        if (requestInitialFocus) {
            runCatching { playNowFocusRequester.requestFocus() }
        }
    }

    Column(
        modifier = Modifier
            .width(340.dp)
            .bevelPanel(cornerRadius = 12.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.player_up_next_badge, nextUp.nextNumber, nextUp.totalCount),
                style = MaterialTheme.typography.labelLarge,
                color = VaultPalette.HighlightYellowBright
            )
            Text(
                text = stringResource(R.string.player_up_next_countdown, secondsLeft.coerceAtLeast(1)),
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.OsdGreenBright
            )
        }

        ScrollingText(
            text = nextUp.title,
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.ManilaFocus,
            alwaysScroll = true,
            unfocusedMaxLines = 1
        )

        UpNextActionRow(
            playNowFocusRequester = playNowFocusRequester,
            onPlayNow = onPlayNow,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun UpNextActionRow(
    playNowFocusRequester: FocusRequester,
    onPlayNow: () -> Unit,
    onDismiss: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onPlayNow,
            modifier = Modifier.focusRequester(playNowFocusRequester),
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.player_up_next_play_now),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }

        Button(
            onClick = onDismiss,
            shape = ghostVaultButtonShape(),
            colors = ghostVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Text(
                text = stringResource(R.string.player_up_next_cancel),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun PlayerStatusBadge(
    icon: ImageVector,
    label: String,
    osdPalette: OsdBannerPalette,
    modifier: Modifier = Modifier
) {
    val badgeShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.InsetCornerRadius))
    val labelStyle = MaterialTheme.typography.titleLarge.copy(
        fontFamily = ArchiveVtDisplayFontFamily,
        fontSize = 22.sp,
        shadow = if (VaultPalette.IsLight) null else OsdTextShadow
    )

    Row(
        modifier = modifier
            .clip(badgeShape)
            .background(osdPalette.frameBg)
            .border(width = 2.dp, color = osdPalette.frameBorder, shape = badgeShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = osdPalette.accentYellow,
            modifier = Modifier.size(TvSpacing.IconPlayer)
        )
        Text(
            text = label,
            style = labelStyle,
            color = osdPalette.primaryText,
            maxLines = 1,
            softWrap = false
        )
    }
}
