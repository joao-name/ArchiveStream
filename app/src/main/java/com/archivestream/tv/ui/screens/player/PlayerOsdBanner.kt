package com.archivestream.tv.ui.screens.player

import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.scanlineIntensityLabelRes
import com.archivestream.tv.ui.components.scanlineModeLabelRes
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.theme.ArchiveTabularFontFamily
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

internal data class OsdBannerPalette(
    val frameBg: Color,
    val frameBorder: Color,
    val programStripBg: Color,
    val clockTabBg: Color,
    val clockTabFg: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accentYellow: Color,
    val seekTrackBg: Color,
    val seekFill: Color,
    val seekBorder: Color
)

internal fun resolveOsdBannerPalette(): OsdBannerPalette {
    val scheme = VaultPalette.activeScheme
    if (scheme.isLight) {
        return OsdBannerPalette(
            frameBg = scheme.slateSurface.copy(alpha = 0.96f),
            frameBorder = scheme.rimOuter,
            programStripBg = scheme.rowHoverBottom,
            clockTabBg = scheme.highlightYellow,
            clockTabFg = scheme.manilaInk,
            primaryText = scheme.manilaFocus,
            secondaryText = scheme.mistSecondary,
            accentYellow = scheme.highlightYellow,
            seekTrackBg = scheme.rowTop,
            seekFill = scheme.highlightYellow,
            seekBorder = scheme.rimOuter
        )
    }
    return OsdBannerPalette(
        frameBg = scheme.epgBg.copy(alpha = 0.94f),
        frameBorder = scheme.bevelLightTop,
        programStripBg = scheme.slateBackground.copy(alpha = 0.88f),
        clockTabBg = scheme.bevelLightTop,
        clockTabFg = scheme.manilaInk,
        primaryText = scheme.manilaFocus,
        secondaryText = scheme.mistSecondary,
        accentYellow = scheme.highlightYellowBright,
        seekTrackBg = scheme.insetSurface,
        seekFill = scheme.bevelBtnLightTop,
        seekBorder = scheme.bevelLightTop
    )
}

@Composable
internal fun CableOsdBanner(
    uiState: PlayerUiState,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    wallClockText: String,
    activeSubtitleCode: String?,
    synopsisExpanded: Boolean,
    scanlineMenuExpanded: Boolean,
    osdPalette: OsdBannerPalette,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onSeekDelta: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleSynopsis: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onToggleScanlineMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outerRadius = vaultEffectiveRadius(VaultPalette.PanelCornerRadius)
    val frameShape = RoundedCornerShape(
        topStart = outerRadius,
        topEnd = if (uiState.playerClockEnabled) 0.dp else outerRadius,
        bottomStart = outerRadius,
        bottomEnd = outerRadius
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        if (uiState.playerClockEnabled) {
            OsdClockTab(wallClockText = wallClockText, osdPalette = osdPalette)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(frameShape)
                .background(osdPalette.frameBg)
                .border(BorderStroke(2.dp, osdPalette.frameBorder), frameShape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OsdProgramStrip(uiState = uiState, osdPalette = osdPalette)
            OsdSeekBar(
                positionMs = positionMs,
                durationMs = durationMs,
                osdPalette = osdPalette,
                onSeekDelta = onSeekDelta
            )
            OsdControlsBar(
                uiState = uiState,
                isPlaying = isPlaying,
                activeSubtitleCode = activeSubtitleCode,
                synopsisExpanded = synopsisExpanded,
                scanlineMenuExpanded = scanlineMenuExpanded,
                osdPalette = osdPalette,
                playPauseFocusRequester = playPauseFocusRequester,
                playlistButtonFocusRequester = playlistButtonFocusRequester,
                subtitleButtonFocusRequester = subtitleButtonFocusRequester,
                scanlineButtonFocusRequester = scanlineButtonFocusRequester,
                onTogglePlayPause = onTogglePlayPause,
                onToggleSynopsis = onToggleSynopsis,
                onOpenSubtitles = onOpenSubtitles,
                onOpenPlaylist = onOpenPlaylist,
                onToggleScanlineMenu = onToggleScanlineMenu
            )
        }
    }
}

@Composable
private fun OsdClockTab(
    wallClockText: String,
    osdPalette: OsdBannerPalette
) {
    val innerRadius = vaultEffectiveRadius(VaultPalette.InsetCornerRadius)
    val tabShape = RoundedCornerShape(
        topStart = innerRadius,
        topEnd = innerRadius,
        bottomStart = 0.dp,
        bottomEnd = 0.dp
    )
    Box(
        modifier = Modifier
            .clip(tabShape)
            .background(osdPalette.clockTabBg)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(
            text = wallClockText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = ArchiveTabularFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = osdPalette.clockTabFg,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun OsdProgramStrip(
    uiState: PlayerUiState,
    osdPalette: OsdBannerPalette
) {
    val stripShape = RoundedCornerShape(vaultEffectiveRadius(4.dp))
    val metaLabel = buildProgramMetaLabel(uiState)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(stripShape)
            .background(osdPalette.programStripBg)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScrollingText(
            text = uiState.displayTitle,
            style = MaterialTheme.typography.titleLarge,
            color = osdPalette.primaryText,
            alwaysScroll = true,
            unfocusedMaxLines = 1,
            modifier = Modifier.weight(1f)
        )

        if (metaLabel.isNotEmpty()) {
            Text(
                text = metaLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = ArchiveTabularFontFamily),
                color = osdPalette.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun buildProgramMetaLabel(uiState: PlayerUiState): String {
    val showAlbumTitle = uiState.availableVideos.size > 1 &&
        uiState.title.isNotBlank() &&
        uiState.title != uiState.displayTitle
    return buildList {
        if (showAlbumTitle) add(uiState.title)
        uiState.year?.takeIf { it.isNotBlank() }?.let(::add)
    }.joinToString(" · ")
}

@Composable
private fun OsdControlsBar(
    uiState: PlayerUiState,
    isPlaying: Boolean,
    activeSubtitleCode: String?,
    synopsisExpanded: Boolean,
    scanlineMenuExpanded: Boolean,
    osdPalette: OsdBannerPalette,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onTogglePlayPause: () -> Unit,
    onToggleSynopsis: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onToggleScanlineMenu: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OsdLeftControlsRow(
            isPlaying = isPlaying,
            synopsisExpanded = synopsisExpanded,
            osdPalette = osdPalette,
            playPauseFocusRequester = playPauseFocusRequester,
            onTogglePlayPause = onTogglePlayPause,
            onToggleSynopsis = onToggleSynopsis
        )
        OsdRightControlsRow(
            uiState = uiState,
            activeSubtitleCode = activeSubtitleCode,
            scanlineMenuExpanded = scanlineMenuExpanded,
            osdPalette = osdPalette,
            subtitleButtonFocusRequester = subtitleButtonFocusRequester,
            playlistButtonFocusRequester = playlistButtonFocusRequester,
            scanlineButtonFocusRequester = scanlineButtonFocusRequester,
            onOpenSubtitles = onOpenSubtitles,
            onOpenPlaylist = onOpenPlaylist,
            onToggleScanlineMenu = onToggleScanlineMenu
        )
    }
}

@Composable
private fun OsdLeftControlsRow(
    isPlaying: Boolean,
    synopsisExpanded: Boolean,
    osdPalette: OsdBannerPalette,
    playPauseFocusRequester: FocusRequester,
    onTogglePlayPause: () -> Unit,
    onToggleSynopsis: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OsdPlayPauseButton(
            isPlaying = isPlaying,
            osdPalette = osdPalette,
            focusRequester = playPauseFocusRequester,
            onClick = onTogglePlayPause
        )
        OsdSynopsisButton(
            synopsisExpanded = synopsisExpanded,
            osdPalette = osdPalette,
            onClick = onToggleSynopsis
        )
    }
}

@Composable
private fun OsdPlayPauseButton(
    isPlaying: Boolean,
    osdPalette: OsdBannerPalette,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    val playPauseDesc = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play)
    Button(
        onClick = onClick,
        modifier = Modifier.focusRequester(focusRequester),
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(contentColor = osdPalette.primaryText),
        scale = compactVaultButtonScale(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = playPauseDesc,
            modifier = Modifier.size(TvSpacing.IconPlayer)
        )
    }
}

@Composable
private fun OsdSynopsisButton(
    synopsisExpanded: Boolean,
    osdPalette: OsdBannerPalette,
    onClick: () -> Unit
) {
    var synopsisFocused by remember { mutableStateOf(false) }
    val contentColor = if (synopsisExpanded) osdPalette.accentYellow else osdPalette.primaryText
    val iconTint = if (synopsisFocused) VaultPalette.ManilaInk else osdPalette.accentYellow
    Button(
        onClick = onClick,
        modifier = Modifier.onFocusChanged { synopsisFocused = it.isFocused },
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(contentColor = contentColor),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(TvSpacing.IconStandard)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.player_synopsis),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun OsdRightControlsRow(
    uiState: PlayerUiState,
    activeSubtitleCode: String?,
    scanlineMenuExpanded: Boolean,
    osdPalette: OsdBannerPalette,
    subtitleButtonFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onOpenSubtitles: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onToggleScanlineMenu: () -> Unit
) {
    val hasSubtitles = uiState.videoStream?.subtitles?.isNotEmpty() == true
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hasSubtitles) {
            OsdSubtitlesButton(
                isSubActive = activeSubtitleCode != null,
                osdPalette = osdPalette,
                focusRequester = subtitleButtonFocusRequester,
                onClick = onOpenSubtitles
            )
        }
        if (uiState.hasVideoPlaylist) {
            OsdPlaylistButton(
                counterText = buildPlaylistCounterText(uiState),
                osdPalette = osdPalette,
                focusRequester = playlistButtonFocusRequester,
                onClick = onOpenPlaylist
            )
        }
        OsdScanlineButton(
            shortBadge = uiState.scanlineMode.shortBadge,
            scanlineMenuExpanded = scanlineMenuExpanded,
            osdPalette = osdPalette,
            focusRequester = scanlineButtonFocusRequester,
            onClick = onToggleScanlineMenu
        )
    }
}

@Composable
private fun OsdSubtitlesButton(
    isSubActive: Boolean,
    osdPalette: OsdBannerPalette,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.focusRequester(focusRequester),
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(
            contentColor = if (isSubActive) osdPalette.accentYellow else osdPalette.secondaryText
        ),
        scale = compactVaultButtonScale(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ClosedCaption,
            contentDescription = stringResource(R.string.player_subtitles),
            modifier = Modifier
                .size(TvSpacing.IconPlayer)
                .alpha(if (isSubActive) 1f else 0.45f)
        )
    }
}

@Composable
private fun OsdPlaylistButton(
    counterText: String,
    osdPalette: OsdBannerPalette,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.focusRequester(focusRequester),
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(contentColor = osdPalette.primaryText),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
            contentDescription = stringResource(R.string.player_playlist_button),
            modifier = Modifier.size(TvSpacing.IconStandard)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = counterText,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = ArchiveTabularFontFamily),
            maxLines = 1,
            softWrap = false
        )
    }
}

private fun buildPlaylistCounterText(uiState: PlayerUiState): String {
    val inItem = uiState.availableVideos.size > 1
    val currentPos = if (inItem) uiState.currentVideoIndex + 1 else uiState.queueIndex + 1
    val totalPos = if (inItem) uiState.availableVideos.size else uiState.queueIds.size
    return String.format(Locale.ROOT, "%02d/%02d", currentPos, totalPos)
}

@Composable
private fun OsdScanlineButton(
    shortBadge: String,
    scanlineMenuExpanded: Boolean,
    osdPalette: OsdBannerPalette,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.focusRequester(focusRequester),
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(
            contentColor = if (scanlineMenuExpanded) osdPalette.accentYellow else osdPalette.primaryText
        ),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = Icons.Rounded.Tv,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconCompact)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "CRT: 70s FILM",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.alpha(0f)
            )
            Text(
                text = "CRT: $shortBadge",
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
internal fun OsdScanlineMenu(
    selectedMode: ScanlineMode,
    focusedMode: ScanlineMode,
    activeIntensity: RetroFilterIntensity,
    osdPalette: OsdBannerPalette,
    onPreviewMode: (ScanlineMode) -> Unit,
    onSelectMode: (ScanlineMode) -> Unit,
    onStepIntensity: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = ScanlineMode.entries
    val selectedIndex = modes.indexOf(selectedMode).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val activeItemFocusRequester = remember { FocusRequester() }
    val menuShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.PanelCornerRadius))

    ScanlineMenuFocusEffect(
        selectedIndex = selectedIndex,
        listState = listState,
        activeItemFocusRequester = activeItemFocusRequester
    )

    Column(
        modifier = modifier
            .width(320.dp)
            .clip(menuShape)
            .background(osdPalette.frameBg.copy(alpha = 0.88f))
            .border(BorderStroke(2.dp, osdPalette.frameBorder), menuShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_scanline_section),
            style = MaterialTheme.typography.labelLarge,
            color = osdPalette.accentYellow,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            itemsIndexed(modes, key = { _, m -> m.storageKey }) { idx, mode ->
                val isSelected = idx == selectedIndex
                OsdScanlineOptionButton(
                    mode = mode,
                    isSelected = isSelected,
                    focusRequester = if (isSelected) activeItemFocusRequester else null,
                    onFocused = { onPreviewMode(mode) },
                    onStepIntensity = onStepIntensity,
                    onClick = { onSelectMode(mode) }
                )
            }
        }

        OsdScanlineIntensityFooter(
            focusedMode = focusedMode,
            activeIntensity = activeIntensity,
            osdPalette = osdPalette
        )
    }
}

@Composable
private fun OsdScanlineIntensityFooter(
    focusedMode: ScanlineMode,
    activeIntensity: RetroFilterIntensity,
    osdPalette: OsdBannerPalette
) {
    val stripShape = RoundedCornerShape(vaultEffectiveRadius(4.dp))
    val enabled = focusedMode != ScanlineMode.OFF
    val canDecrease = enabled && activeIntensity != RetroFilterIntensity.SUBTLE
    val canIncrease = enabled && activeIntensity != RetroFilterIntensity.STRONG

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.35f)
            .clip(stripShape)
            .background(osdPalette.programStripBg)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.settings_scanline_intensity),
            style = MaterialTheme.typography.labelMedium,
            color = osdPalette.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "◀",
                style = MaterialTheme.typography.labelMedium,
                color = if (canDecrease) osdPalette.accentYellow else osdPalette.secondaryText,
                modifier = Modifier.alpha(if (canDecrease) 1f else 0.35f)
            )
            Text(
                text = stringResource(scanlineIntensityLabelRes(activeIntensity)),
                style = MaterialTheme.typography.labelLarge,
                color = osdPalette.primaryText,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "▶",
                style = MaterialTheme.typography.labelMedium,
                color = if (canIncrease) osdPalette.accentYellow else osdPalette.secondaryText,
                modifier = Modifier.alpha(if (canIncrease) 1f else 0.35f)
            )
        }
    }
}

@Composable
private fun ScanlineMenuFocusEffect(
    selectedIndex: Int,
    listState: LazyListState,
    activeItemFocusRequester: FocusRequester
) {
    LaunchedEffect(Unit) {
        listState.scrollToItem(selectedIndex)
        delay(60L)
        val ok = runCatching { activeItemFocusRequester.requestFocus() }.isSuccess
        if (!ok) {
            delay(80L)
            runCatching { activeItemFocusRequester.requestFocus() }
        }
    }
}

@Composable
private fun OsdScanlineOptionButton(
    mode: ScanlineMode,
    isSelected: Boolean,
    focusRequester: FocusRequester?,
    onFocused: () -> Unit,
    onStepIntensity: (Int) -> Unit,
    onClick: () -> Unit
) {
    val requesterModifier = if (focusRequester != null) {
        Modifier.focusRequester(focusRequester)
    } else {
        Modifier
    }
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .then(requesterModifier)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .onPreviewKeyEvent { event ->
                handleScanlineOptionKey(
                    action = event.nativeKeyEvent.action,
                    keyCode = event.nativeKeyEvent.keyCode,
                    isOffMode = mode == ScanlineMode.OFF,
                    onStepIntensity = onStepIntensity
                )
            },
        shape = vaultButtonShape(),
        colors = if (isSelected) primaryVaultButtonColors() else secondaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(scanlineModeLabelRes(mode)),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
            }
        }
    }
}

private fun handleScanlineOptionKey(
    action: Int,
    keyCode: Int,
    isOffMode: Boolean,
    onStepIntensity: (Int) -> Unit
): Boolean {
    if (action != KeyEvent.ACTION_DOWN) return false
    return when (keyCode) {
        KeyEvent.KEYCODE_DPAD_LEFT -> {
            if (!isOffMode) onStepIntensity(-1)
            true
        }
        KeyEvent.KEYCODE_DPAD_RIGHT -> {
            if (!isOffMode) onStepIntensity(1)
            true
        }
        else -> false
    }
}

@Composable
internal fun OsdSynopsisPanel(
    uiState: PlayerUiState,
    osdPalette: OsdBannerPalette,
    modifier: Modifier = Modifier
) {
    val panelShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.PanelCornerRadius))
    val metaChips = collectSynopsisMetaChips(uiState)
    val synopsisBody = uiState.synopsis.ifBlank { stringResource(R.string.player_synopsis_empty) }

    Column(
        modifier = modifier
            .clip(panelShape)
            .background(osdPalette.frameBg)
            .border(BorderStroke(2.dp, osdPalette.frameBorder), panelShape)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.displayTitle,
                style = MaterialTheme.typography.titleLarge,
                color = osdPalette.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (metaChips.isNotEmpty()) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = metaChips.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = ArchiveTabularFontFamily),
                    color = osdPalette.accentYellow,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Text(
            text = synopsisBody,
            style = MaterialTheme.typography.bodyMedium,
            color = osdPalette.secondaryText,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun collectSynopsisMetaChips(uiState: PlayerUiState): List<String> {
    val stream = uiState.videoStream
    return buildList {
        uiState.year?.takeIf { it.isNotBlank() }?.let(::add)
        uiState.creator?.takeIf { it.isNotBlank() }?.let(::add)
        stream?.resolutionBadge?.takeIf { it.isNotBlank() }?.let(::add)
        stream?.formatBadge?.takeIf { it.isNotBlank() }?.let(::add)
    }
}

@Composable
internal fun AudioPlayerBottomBar(
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    osdPalette: OsdBannerPalette,
    playPauseFocusRequester: FocusRequester,
    onSeekDelta: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.PanelCornerRadius))
    val playPauseDesc = stringResource(if (isPlaying) R.string.player_pause else R.string.player_play)

    Column(
        modifier = modifier
            .clip(barShape)
            .background(osdPalette.frameBg)
            .border(BorderStroke(2.dp, osdPalette.frameBorder), barShape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OsdSeekBar(
            positionMs = positionMs,
            durationMs = durationMs,
            osdPalette = osdPalette,
            onSeekDelta = onSeekDelta
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onTogglePlayPause,
                modifier = Modifier.focusRequester(playPauseFocusRequester),
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(contentColor = osdPalette.primaryText),
                scale = compactVaultButtonScale(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = playPauseDesc,
                    modifier = Modifier.size(TvSpacing.IconPlayer)
                )
            }
        }
    }
}

@Composable
internal fun OsdSeekBar(
    positionMs: Long,
    durationMs: Long,
    osdPalette: OsdBannerPalette,
    onSeekDelta: (Long) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val fraction = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "${formatClock(positionMs)} / ${formatClock(durationMs)}",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = ArchiveTabularFontFamily),
            color = if (focused) osdPalette.accentYellow else osdPalette.primaryText,
            maxLines = 1,
            softWrap = false
        )

        OsdSeekTrack(
            fraction = fraction,
            focused = focused,
            osdPalette = osdPalette,
            onFocusChanged = { focused = it },
            onSeekDelta = onSeekDelta,
            modifier = Modifier.weight(1f)
        )

        if (focused) {
            Text(
                text = stringResource(R.string.player_seek_hint),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = ArchiveTabularFontFamily),
                color = osdPalette.accentYellow,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun OsdSeekTrack(
    fraction: Float,
    focused: Boolean,
    osdPalette: OsdBannerPalette,
    onFocusChanged: (Boolean) -> Unit,
    onSeekDelta: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(vaultEffectiveRadius(2.dp))
    Box(
        modifier = modifier
            .height(if (focused) 16.dp else 12.dp)
            .clip(barShape)
            .background(osdPalette.seekTrackBg)
            .border(
                width = if (focused) 2.dp else 1.5.dp,
                color = if (focused) osdPalette.accentYellow else osdPalette.seekBorder,
                shape = barShape
            )
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .onKeyEvent { event ->
                handleSeekBarKeyEvent(
                    action = event.nativeKeyEvent.action,
                    keyCode = event.nativeKeyEvent.keyCode,
                    onSeekDelta = onSeekDelta
                )
            }
            .focusable()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .background(if (focused) osdPalette.accentYellow else osdPalette.seekFill)
        )
    }
}

private fun handleSeekBarKeyEvent(
    action: Int,
    keyCode: Int,
    onSeekDelta: (Long) -> Unit
): Boolean {
    if (action != KeyEvent.ACTION_DOWN) return false
    return when (keyCode) {
        KeyEvent.KEYCODE_DPAD_LEFT -> {
            onSeekDelta(-15_000L)
            true
        }
        KeyEvent.KEYCODE_DPAD_RIGHT -> {
            onSeekDelta(15_000L)
            true
        }
        else -> false
    }
}

internal fun formatClock(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L)) / 1000L
    val h = totalSeconds / 3600L
    val m = (totalSeconds % 3600L) / 60L
    val s = totalSeconds % 60L
    return if (h > 0L) {
        String.format(Locale.ROOT, "%02d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.ROOT, "%02d:%02d", m, s)
    }
}

internal fun formatWallClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
