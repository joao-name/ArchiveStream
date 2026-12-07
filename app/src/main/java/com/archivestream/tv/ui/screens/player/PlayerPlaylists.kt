package com.archivestream.tv.ui.screens.player

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AudioTrackItem
import com.archivestream.tv.domain.model.SelectedStream
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.VaultListRow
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
import com.archivestream.tv.ui.theme.bevelPanel
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
internal fun AudioPlaylistStage(
    albumTitle: String,
    thumbnailUrl: String,
    formatBadge: String,
    tracks: List<AudioTrackItem>,
    activeTrackIndex: Int,
    onSelectTrack: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrack = tracks.getOrNull(activeTrackIndex)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AudioAlbumSidebar(
            albumTitle = albumTitle,
            thumbnailUrl = thumbnailUrl,
            displayTitle = activeTrack?.title ?: albumTitle,
            formatBadge = formatBadge,
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
        )
        AudioTracksColumn(
            tracks = tracks,
            activeTrackIndex = activeTrackIndex,
            onSelectTrack = onSelectTrack,
            modifier = Modifier
                .weight(1.25f)
                .fillMaxHeight()
        )
    }
}

@Composable
private fun AudioAlbumSidebar(
    albumTitle: String,
    thumbnailUrl: String,
    displayTitle: String,
    formatBadge: String,
    modifier: Modifier = Modifier
) {
    val coverShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(224.dp)
                .clip(coverShape)
                .border(BorderStroke(2.dp, VaultPalette.VaultCeladon), coverShape)
                .background(VaultPalette.SlateSurface),
            contentAlignment = Alignment.Center
        ) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = albumTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = VaultPalette.VaultCeladon,
                        modifier = Modifier.size(64.dp)
                    )
                }
            )
        }

        ScrollingText(
            text = displayTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = VaultPalette.ManilaFocus,
            alwaysScroll = true,
            unfocusedMaxLines = 2
        )

        ScrollingText(
            text = "$albumTitle · $formatBadge",
            style = MaterialTheme.typography.labelMedium,
            color = VaultPalette.VaultCeladon,
            focused = false,
            unfocusedMaxLines = 1
        )
    }
}

@Composable
private fun AudioTracksColumn(
    tracks: List<AudioTrackItem>,
    activeTrackIndex: Int,
    onSelectTrack: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "${stringResource(R.string.player_audio_tracks)} (${tracks.size})",
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            itemsIndexed(tracks, key = { _, t -> t.id }) { idx, track ->
                val isActive = idx == activeTrackIndex
                VaultListRow(
                    indexLabel = String.format(Locale.ROOT, "%02d", track.trackNumber),
                    title = track.title,
                    metadataLine = track.formatBadge,
                    trailingBadge = if (isActive) stringResource(R.string.player_playlist_now_playing) else null,
                    isActive = isActive,
                    onClick = { onSelectTrack(idx) }
                )
            }
        }
    }
}

@Composable
internal fun VideoPlaylistDrawer(
    uiState: PlayerUiState,
    onSelectInItemVideo: (Int) -> Unit,
    onSelectQueueItem: (Int) -> Unit,
    onToggleAutoPlayNext: () -> Unit,
    onClose: () -> Unit
) {
    val isInItemMode = uiState.availableVideos.size > 1
    val activeIndex = if (isInItemMode) uiState.currentVideoIndex else uiState.queueIndex
    val totalCount = if (isInItemMode) uiState.availableVideos.size else uiState.queueItems.size
    val heading = resolvePlaylistHeading(uiState, isInItemMode)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = activeIndex.coerceAtLeast(0))
    val activeItemFocusRequester = remember { FocusRequester() }
    val autoPlayFocusRequester = remember { FocusRequester() }

    VideoPlaylistDrawerFocusEffect(
        activeIndex = activeIndex,
        totalCount = totalCount,
        listState = listState,
        activeItemFocusRequester = activeItemFocusRequester,
        autoPlayFocusRequester = autoPlayFocusRequester
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(440.dp)
                .fillMaxHeight()
                .bevelPanel(cornerRadius = 0.dp)
                .padding(horizontal = 20.dp, vertical = TvSpacing.OverscanVertical),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VideoPlaylistHeaderRow(
                heading = heading,
                activeIndex = activeIndex,
                totalCount = totalCount,
                onClose = onClose
            )
            VideoPlaylistAutoPlayToggle(
                enabled = uiState.autoPlayNextEnabled,
                focusRequester = autoPlayFocusRequester,
                onToggle = onToggleAutoPlayNext
            )
            VideoPlaylistItemsList(
                isInItemMode = isInItemMode,
                uiState = uiState,
                listState = listState,
                activeItemFocusRequester = activeItemFocusRequester,
                onSelectInItemVideo = onSelectInItemVideo,
                onSelectQueueItem = onSelectQueueItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun resolvePlaylistHeading(uiState: PlayerUiState, isInItemMode: Boolean): String {
    val rawTitle = if (isInItemMode) uiState.title else uiState.queueTitle
    return rawTitle.ifBlank { stringResource(R.string.player_playlist_title) }
}

@Composable
private fun VideoPlaylistDrawerFocusEffect(
    activeIndex: Int,
    totalCount: Int,
    listState: LazyListState,
    activeItemFocusRequester: FocusRequester,
    autoPlayFocusRequester: FocusRequester
) {
    LaunchedEffect(activeIndex, totalCount) {
        if (totalCount > 0) {
            listState.scrollToItem(activeIndex.coerceIn(0, totalCount - 1))
        }
        delay(80L)
        if (runCatching { activeItemFocusRequester.requestFocus() }.isSuccess) return@LaunchedEffect
        delay(80L)
        if (!runCatching { activeItemFocusRequester.requestFocus() }.isSuccess) {
            runCatching { autoPlayFocusRequester.requestFocus() }
        }
    }
}

@Composable
private fun VideoPlaylistHeaderRow(
    heading: String,
    activeIndex: Int,
    totalCount: Int,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ScrollingText(
                text = heading,
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.HighlightYellowBright,
                alwaysScroll = true,
                unfocusedMaxLines = 1
            )
            Text(
                text = "${stringResource(R.string.player_playlist_title)} · ${activeIndex + 1}/$totalCount",
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.MistSecondary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onClose,
            shape = ghostVaultButtonShape(),
            colors = ghostVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.action_close),
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
        }
    }
}

@Composable
private fun VideoPlaylistAutoPlayToggle(
    enabled: Boolean,
    focusRequester: FocusRequester,
    onToggle: () -> Unit
) {
    Button(
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        shape = vaultButtonShape(),
        colors = if (enabled) primaryVaultButtonColors() else secondaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Text(
            text = stringResource(
                if (enabled) R.string.player_autoplay_toggle_on else R.string.player_autoplay_toggle_off
            ),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun VideoPlaylistItemsList(
    isInItemMode: Boolean,
    uiState: PlayerUiState,
    listState: LazyListState,
    activeItemFocusRequester: FocusRequester,
    onSelectInItemVideo: (Int) -> Unit,
    onSelectQueueItem: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        if (isInItemMode) {
            inItemVideoPlaylistItems(
                videos = uiState.availableVideos,
                currentVideoIndex = uiState.currentVideoIndex,
                activeItemFocusRequester = activeItemFocusRequester,
                onSelect = onSelectInItemVideo
            )
        } else {
            queuePlaylistItems(
                queueItems = uiState.queueItems,
                queueIndex = uiState.queueIndex,
                activeItemFocusRequester = activeItemFocusRequester,
                onSelect = onSelectQueueItem
            )
        }
    }
}

private fun LazyListScope.inItemVideoPlaylistItems(
    videos: List<SelectedStream>,
    currentVideoIndex: Int,
    activeItemFocusRequester: FocusRequester,
    onSelect: (Int) -> Unit
) {
    itemsIndexed(
        items = videos,
        key = { _, v -> "vp_file_${v.fileName}" }
    ) { idx, video ->
        val isActive = idx == currentVideoIndex
        VideoPlaylistRow(
            number = idx + 1,
            title = video.displayTitle,
            meta = formatVideoMeta(video),
            isActive = isActive,
            modifier = if (isActive) Modifier.focusRequester(activeItemFocusRequester) else Modifier,
            onClick = { onSelect(idx) }
        )
    }
}

private fun LazyListScope.queuePlaylistItems(
    queueItems: List<QueuePlaylistEntry>,
    queueIndex: Int,
    activeItemFocusRequester: FocusRequester,
    onSelect: (Int) -> Unit
) {
    itemsIndexed(
        items = queueItems,
        key = { _, item -> "vp_q_${item.identifier}" }
    ) { idx, item ->
        val isActive = idx == queueIndex
        VideoPlaylistRow(
            number = idx + 1,
            title = item.title,
            meta = item.year.orEmpty(),
            isActive = isActive,
            modifier = if (isActive) Modifier.focusRequester(activeItemFocusRequester) else Modifier,
            onClick = { onSelect(idx) }
        )
    }
}

private fun formatVideoMeta(video: SelectedStream): String = listOfNotNull(
    video.resolutionBadge,
    video.durationSeconds?.let { formatClock((it * 1000.0).toLong()) }
).joinToString(" · ")

@Composable
internal fun VideoPlaylistRow(
    number: Int,
    title: String,
    meta: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    VaultListRow(
        indexLabel = String.format(Locale.ROOT, "%02d", number),
        title = title,
        subtitle = meta.ifBlank { null },
        trailingBadge = if (isActive) stringResource(R.string.player_playlist_now_playing) else null,
        isActive = isActive,
        onClick = onClick,
        modifier = modifier
    )
}
