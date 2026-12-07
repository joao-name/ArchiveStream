package com.archivestream.tv.ui.screens.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.AudioTrackItem
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.SelectedStream
import com.archivestream.tv.domain.model.StreamSelectionResult
import com.archivestream.tv.domain.model.filterMeaningfulCollections
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.ui.components.ArchiveMediaCard
import com.archivestream.tv.ui.components.LoadingScenario
import com.archivestream.tv.ui.components.NostalgicLoadingMessage
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.TypographicVaultCover
import com.archivestream.tv.ui.components.VaultChipBadge
import com.archivestream.tv.ui.components.VaultListRow
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelInset
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal fun calculateDetailsBringIntoViewDistance(
    isHeroFocused: Boolean,
    offset: Float,
    size: Float,
    containerSize: Float,
    defaultScrollDistance: Float
): Float {
    if (!isHeroFocused) return defaultScrollDistance
    val overflowBottom = (offset + size) - containerSize
    return if (overflowBottom > 0f && offset > 0f) {
        overflowBottom.coerceAtMost(offset)
    } else {
        0f
    }
}

private class DetailsHeroFocusHolder(var isFocused: Boolean = true)

@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
    onBack: () -> Unit,
    onPlay: (identifier: String, fileName: String?, trackIndex: Int) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onRedirectToCollection: (String) -> Unit,
    onSearchByCreator: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val primaryFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val heroFocusHolder = remember(uiState.details?.identifier) { DetailsHeroFocusHolder(isFocused = true) }

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            if (event is DetailsNavigationEvent.RedirectToCollection) {
                onRedirectToCollection(event.collectionId)
            }
        }
    }

    DetailsInitialFocusEffect(
        isLoading = uiState.isLoading,
        identifier = uiState.details?.identifier,
        errorMessage = uiState.errorMessage,
        listState = listState,
        heroFocusHolder = heroFocusHolder,
        primaryFocusRequester = primaryFocusRequester
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultPalette.SlateBackground)
            .padding(
                start = 24.dp,
                end = TvSpacing.OverscanHorizontal,
                top = TvSpacing.OverscanVertical,
                bottom = TvSpacing.OverscanVertical
            )
    ) {
        when {
            uiState.isLoading -> DetailsLoadingState()
            uiState.errorMessage != null -> DetailsErrorState(
                errorMessage = uiState.errorMessage.orEmpty(),
                primaryFocusRequester = primaryFocusRequester,
                onRetry = viewModel::retry,
                onBack = onBack,
                modifier = Modifier.align(Alignment.Center)
            )
            uiState.details != null -> DetailsContentScaffold(
                uiState = uiState,
                details = uiState.details!!,
                listState = listState,
                coroutineScope = coroutineScope,
                heroFocusHolder = heroFocusHolder,
                primaryFocusRequester = primaryFocusRequester,
                onBack = onBack,
                onPlay = onPlay,
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenDetails = onOpenDetails,
                onOpenCollection = onOpenCollection,
                onSearchByCreator = onSearchByCreator
            )
        }
    }
}

@Composable
private fun DetailsInitialFocusEffect(
    isLoading: Boolean,
    identifier: String?,
    errorMessage: String?,
    listState: androidx.compose.foundation.lazy.LazyListState,
    heroFocusHolder: DetailsHeroFocusHolder,
    primaryFocusRequester: FocusRequester
) {
    LaunchedEffect(isLoading, identifier, errorMessage) {
        if (isLoading) return@LaunchedEffect
        heroFocusHolder.isFocused = true
        listState.scrollToItem(0, 0)
        runCatching { primaryFocusRequester.requestFocus() }
        withFrameNanos { }
        if (heroFocusHolder.isFocused &&
            (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0)
        ) {
            listState.scrollToItem(0, 0)
        }
    }
}

@Composable
private fun DetailsLoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NostalgicLoadingMessage(
            scenario = LoadingScenario.DETAILS,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun DetailsErrorState(
    errorMessage: String,
    primaryFocusRequester: FocusRequester,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.details_load_error_title),
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MutedCeladon
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onRetry,
                modifier = Modifier.focusRequester(primaryFocusRequester),
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors()
            ) {
                Text(text = stringResource(R.string.action_retry))
            }
            Button(
                onClick = onBack,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = stringResource(R.string.action_back))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DetailsContentScaffold(
    uiState: DetailsUiState,
    details: ArchiveMediaDetails,
    listState: androidx.compose.foundation.lazy.LazyListState,
    coroutineScope: CoroutineScope,
    heroFocusHolder: DetailsHeroFocusHolder,
    primaryFocusRequester: FocusRequester,
    onBack: () -> Unit,
    onPlay: (identifier: String, fileName: String?, trackIndex: Int) -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onSearchByCreator: (String) -> Unit
) {
    val videoResult = uiState.streamSelection as? StreamSelectionResult.VideoSuccess
    val playableVideo = videoResult?.stream
    val availableVideos = videoResult?.availableVideos.orEmpty()
    val playableAudio = uiState.streamSelection as? StreamSelectionResult.AudioPlaylistSuccess
    val navigableCollections = filterMeaningfulCollections(collections = details.collections, limit = 3)
    val primaryColId = navigableCollections.firstOrNull()
    val resumeProgress = uiState.savedProgress?.takeIf { it.isResumeCandidate }
    val activeResumeVideoIndex = resolveActiveResumeVideoIndex(availableVideos, resumeProgress)

    val defaultBringIntoViewSpec = LocalBringIntoViewSpec.current
    val detailsBringIntoViewSpec = rememberDetailsBringIntoViewSpec(defaultBringIntoViewSpec, heroFocusHolder)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DetailsTopHeaderRow(
            title = details.title,
            listState = listState,
            coroutineScope = coroutineScope,
            onBack = onBack
        )

        CompositionLocalProvider(LocalBringIntoViewSpec provides detailsBringIntoViewSpec) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item(key = "details_top_hero") {
                    DetailsHeroRow(
                        details = details,
                        streamSelection = uiState.streamSelection,
                        isFavorite = uiState.isFavorite,
                        primaryColId = primaryColId,
                        playableVideo = playableVideo,
                        playableAudio = playableAudio,
                        navigableCollections = navigableCollections,
                        resumeProgress = resumeProgress,
                        activeResumeVideoIndex = activeResumeVideoIndex,
                        listState = listState,
                        coroutineScope = coroutineScope,
                        heroFocusHolder = heroFocusHolder,
                        primaryFocusRequester = primaryFocusRequester,
                        onPlay = { onPlay(details.identifier, null, -1) },
                        onToggleFavorite = onToggleFavorite,
                        onOpenCollection = onOpenCollection,
                        onSearchByCreator = onSearchByCreator
                    )
                }

                if (availableVideos.size > 1) {
                    item {
                        Text(
                            text = stringResource(R.string.details_videos_section, availableVideos.size),
                            style = MaterialTheme.typography.headlineMedium,
                            color = VaultPalette.ManilaFocus
                        )
                    }
                    itemsIndexed(availableVideos, key = { _, v -> "vid_${v.fileName}" }) { index, video ->
                        DetailsVideoFileRow(
                            index = index,
                            video = video,
                            isCurrentEpisode = index == activeResumeVideoIndex,
                            onClick = { onPlay(details.identifier, video.fileName, -1) }
                        )
                    }
                }

                if (playableAudio != null && playableAudio.tracks.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.details_tracks_section, playableAudio.tracks.size),
                            style = MaterialTheme.typography.headlineMedium,
                            color = VaultPalette.ManilaFocus
                        )
                    }
                    itemsIndexed(playableAudio.tracks, key = { _, t -> t.id }) { index, track ->
                        DetailsAudioTrackRow(
                            track = track,
                            onClick = { onPlay(details.identifier, null, index) }
                        )
                    }
                }

                if (uiState.similarItems.isNotEmpty()) {
                    item {
                        DetailsSimilarItemsSection(
                            similarItems = uiState.similarItems,
                            defaultBringIntoViewSpec = defaultBringIntoViewSpec,
                            onOpenDetails = onOpenDetails
                        )
                    }
                }
            }
        }
    }
}

private fun resolveActiveResumeVideoIndex(
    availableVideos: List<SelectedStream>,
    resumeProgress: PlaybackHistoryItem?
): Int {
    if (availableVideos.size <= 1 || resumeProgress?.fileName == null) return -1
    return availableVideos.indexOfFirst { it.fileName == resumeProgress.fileName }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun rememberDetailsBringIntoViewSpec(
    defaultSpec: BringIntoViewSpec,
    heroFocusHolder: DetailsHeroFocusHolder
): BringIntoViewSpec = remember(defaultSpec, heroFocusHolder) {
    object : BringIntoViewSpec {
        override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
            calculateDetailsBringIntoViewDistance(
                isHeroFocused = heroFocusHolder.isFocused,
                offset = offset,
                size = size,
                containerSize = containerSize,
                defaultScrollDistance = defaultSpec.calculateScrollDistance(offset, size, containerSize)
            )
    }
}

@Composable
private fun DetailsTopHeaderRow(
    title: String,
    listState: androidx.compose.foundation.lazy.LazyListState,
    coroutineScope: CoroutineScope,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onBack,
            modifier = Modifier.onFocusChanged { focusState ->
                val isScrolled = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                if (focusState.isFocused && isScrolled) {
                    coroutineScope.launch { listState.animateScrollToItem(0, 0) }
                }
            },
            shape = ghostVaultButtonShape(),
            colors = ghostVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.action_back), style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }

        ScrollingText(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = VaultPalette.HighlightYellowBright,
            alwaysScroll = true,
            unfocusedMaxLines = 1,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DetailsHeroRow(
    details: ArchiveMediaDetails,
    streamSelection: StreamSelectionResult?,
    isFavorite: Boolean,
    primaryColId: String?,
    playableVideo: SelectedStream?,
    playableAudio: StreamSelectionResult.AudioPlaylistSuccess?,
    navigableCollections: List<String>,
    resumeProgress: PlaybackHistoryItem?,
    activeResumeVideoIndex: Int,
    listState: androidx.compose.foundation.lazy.LazyListState,
    coroutineScope: CoroutineScope,
    heroFocusHolder: DetailsHeroFocusHolder,
    primaryFocusRequester: FocusRequester,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onSearchByCreator: (String) -> Unit
) {
    val canPlay = playableVideo != null || playableAudio != null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { state ->
                heroFocusHolder.isFocused = state.hasFocus
                val isScrolled = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                if (state.hasFocus && isScrolled) {
                    coroutineScope.launch { listState.animateScrollToItem(0, 0) }
                }
            },
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        DetailsPosterBox(details = details, primaryColId = primaryColId)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailsBadgesRow(
                details = details,
                primaryColId = primaryColId,
                playableVideo = playableVideo,
                playableAudio = playableAudio
            )
            DetailsCreatorSection(creator = details.creator, onSearchByCreator = onSearchByCreator)
            DetailsSynopsisBox(synopsis = details.cleanSynopsis)
            DetailsPlaybackNotice(playableVideo = playableVideo, streamSelection = streamSelection)
            DetailsPrimaryActionsRow(
                details = details,
                canPlay = canPlay,
                isAudio = playableAudio != null,
                isFavorite = isFavorite,
                resumeProgress = resumeProgress,
                activeResumeVideoIndex = activeResumeVideoIndex,
                navigableCollections = navigableCollections,
                primaryFocusRequester = primaryFocusRequester,
                onPlay = onPlay,
                onToggleFavorite = onToggleFavorite,
                onOpenCollection = onOpenCollection
            )
        }
    }
}

@Composable
private fun DetailsPosterBox(
    details: ArchiveMediaDetails,
    primaryColId: String?
) {
    val posterShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    val fallbackSummary = ArchiveMediaSummary(
        identifier = details.identifier,
        title = details.title,
        year = details.year,
        cleanSynopsis = details.cleanSynopsis,
        primaryCollection = primaryColId.orEmpty(),
        thumbnailUrl = details.thumbnailUrl
    )
    Box(
        modifier = Modifier
            .width(244.dp)
            .height(312.dp)
            .clip(posterShape)
            .border(BorderStroke(2.dp, VaultPalette.SlateOutline), posterShape)
            .background(VaultPalette.SlateSurface)
    ) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(details.thumbnailUrl)
                .crossfade(true)
                .build(),
            contentDescription = details.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = { TypographicVaultCover(item = fallbackSummary, isLoading = true) },
            error = { TypographicVaultCover(item = fallbackSummary, isLoading = false) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsBadgesRow(
    details: ArchiveMediaDetails,
    primaryColId: String?,
    playableVideo: SelectedStream?,
    playableAudio: StreamSelectionResult.AudioPlaylistSuccess?
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        VaultChipBadge(
            text = details.year ?: stringResource(R.string.details_unknown_year),
            emphasized = true
        )
        if (!details.runtimeFormatted.isNullOrBlank()) {
            VaultChipBadge(text = details.runtimeFormatted)
        }
        if (!primaryColId.isNullOrBlank()) {
            VaultChipBadge(text = ArchiveMetadataSanitizer.humanizeCollectionLabel(primaryColId))
        }
        if (playableVideo != null) {
            val streamText = listOfNotNull(playableVideo.formatBadge, playableVideo.resolutionBadge)
                .joinToString(" · ")
            VaultChipBadge(text = streamText, isCeladon = true)
        } else if (playableAudio != null) {
            VaultChipBadge(
                text = stringResource(
                    R.string.details_audio_tracks_badge,
                    playableAudio.formatBadge,
                    playableAudio.tracks.size
                ),
                isCeladon = true
            )
        }
    }
}

@Composable
private fun DetailsCreatorSection(
    creator: String?,
    onSearchByCreator: (String) -> Unit
) {
    val creatorName = creator?.trim()?.takeIf { it.isNotEmpty() }
    if (creatorName == null) {
        Text(
            text = stringResource(R.string.details_unknown_creator),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.MistSecondary
        )
        return
    }
    Button(
        onClick = { onSearchByCreator(creatorName) },
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(contentColor = VaultPalette.MistSecondary),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(imageVector = Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(TvSpacing.IconCompact))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.details_creator_search, creatorName),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun DetailsSynopsisBox(synopsis: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = 6.dp)
            .padding(14.dp)
    ) {
        ScrollingText(
            text = synopsis.ifBlank { stringResource(R.string.home_stage_default_synopsis) },
            style = MaterialTheme.typography.bodyLarge,
            color = VaultPalette.ManilaFocus,
            focused = false,
            unfocusedMaxLines = 3
        )
    }
}

@Composable
private fun DetailsPlaybackNotice(
    playableVideo: SelectedStream?,
    streamSelection: StreamSelectionResult?
) {
    if (playableVideo != null) {
        val subInfo = if (playableVideo.subtitles.isNotEmpty()) {
            stringResource(R.string.details_subtitles_count, playableVideo.subtitles.size)
        } else {
            stringResource(R.string.details_no_subtitles)
        }
        Text(text = subInfo, style = MaterialTheme.typography.labelMedium, color = VaultPalette.MistSecondary)
        return
    }
    if (streamSelection is StreamSelectionResult.UnsupportedFormat) {
        val alertShape = RoundedCornerShape(vaultEffectiveRadius(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(alertShape)
                .background(VaultPalette.AlertCoralContainer)
                .border(1.dp, VaultPalette.AlertCoral, alertShape)
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.details_unsupported_format),
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.ManilaFocus
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsPrimaryActionsRow(
    details: ArchiveMediaDetails,
    canPlay: Boolean,
    isAudio: Boolean,
    isFavorite: Boolean,
    resumeProgress: PlaybackHistoryItem?,
    activeResumeVideoIndex: Int,
    navigableCollections: List<String>,
    primaryFocusRequester: FocusRequester,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenCollection: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (canPlay) {
            DetailsWatchButton(
                isAudio = isAudio,
                resumeProgress = resumeProgress,
                activeResumeVideoIndex = activeResumeVideoIndex,
                modifier = Modifier.focusRequester(primaryFocusRequester),
                onClick = onPlay
            )
        }

        DetailsFavoriteButton(
            isFavorite = isFavorite,
            modifier = if (!canPlay) Modifier.focusRequester(primaryFocusRequester) else Modifier,
            onClick = onToggleFavorite
        )

        navigableCollections.forEach { colId ->
            DetailsCollectionShortcutButton(
                label = ArchiveMetadataSanitizer.humanizeCollectionLabel(colId),
                icon = Icons.Rounded.FolderOpen,
                onClick = { onOpenCollection(colId) }
            )
        }

        val uploaderProfileId = details.uploaderProfileId
        val uploaderName = details.uploaderDisplayName
        if (!uploaderProfileId.isNullOrBlank() && !uploaderName.isNullOrBlank()) {
            DetailsCollectionShortcutButton(
                label = stringResource(R.string.action_uploader_profile, uploaderName),
                icon = Icons.Rounded.Person,
                onClick = { onOpenCollection(uploaderProfileId) }
            )
        }
    }
}

@Composable
private fun DetailsWatchButton(
    isAudio: Boolean,
    resumeProgress: PlaybackHistoryItem?,
    activeResumeVideoIndex: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val label = resolveWatchButtonLabel(isAudio, resumeProgress, activeResumeVideoIndex)
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = vaultButtonShape(),
        colors = primaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = if (isAudio) Icons.Rounded.MusicNote else Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconStandard)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
private fun resolveWatchButtonLabel(
    isAudio: Boolean,
    resumeProgress: PlaybackHistoryItem?,
    activeResumeVideoIndex: Int
): String {
    if (resumeProgress != null) {
        val totalSec = resumeProgress.positionMs / 1000L
        val formattedTime = String.format(Locale.ROOT, "%02d:%02d", totalSec / 60L, totalSec % 60L)
        return if (activeResumeVideoIndex >= 0) {
            stringResource(R.string.details_continue_episode, activeResumeVideoIndex + 1, formattedTime)
        } else {
            stringResource(R.string.details_continue_from, formattedTime)
        }
    }
    return stringResource(if (isAudio) R.string.details_listen_album else R.string.action_watch)
}

@Composable
private fun DetailsFavoriteButton(
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconCompact)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        )
    }
}

@Composable
private fun DetailsCollectionShortcutButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(TvSpacing.IconCompact))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun DetailsVideoFileRow(
    index: Int,
    video: SelectedStream,
    isCurrentEpisode: Boolean,
    onClick: () -> Unit
) {
    val durationText = ArchiveMetadataSanitizer.formatDurationSeconds(video.durationSeconds)
    val sizeText = formatFileSizeBytes(video.sizeBytes)
    val metaParts = listOfNotNull(video.formatBadge, video.resolutionBadge, durationText, sizeText)
        .joinToString(" · ")
    VaultListRow(
        indexLabel = String.format(Locale.ROOT, "%02d", index + 1),
        title = video.displayTitle,
        metadataLine = metaParts,
        trailingBadge = if (isCurrentEpisode) stringResource(R.string.details_episode_in_progress) else null,
        isActive = isCurrentEpisode,
        onClick = onClick
    )
}

@Composable
private fun DetailsAudioTrackRow(
    track: AudioTrackItem,
    onClick: () -> Unit
) {
    val durationText = ArchiveMetadataSanitizer.formatDurationSeconds(track.durationSeconds)
    val metaParts = listOfNotNull(track.formatBadge, durationText).joinToString(" · ")
    VaultListRow(
        indexLabel = String.format(Locale.ROOT, "%02d", track.trackNumber),
        title = track.title,
        subtitle = track.fileName,
        metadataLine = metaParts,
        onClick = onClick
    )
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun DetailsSimilarItemsSection(
    similarItems: List<ArchiveMediaSummary>,
    defaultBringIntoViewSpec: BringIntoViewSpec,
    onOpenDetails: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.details_similar_items),
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        CompositionLocalProvider(LocalBringIntoViewSpec provides defaultBringIntoViewSpec) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRestorer(),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
            ) {
                items(items = similarItems, key = { "sim_${it.identifier}" }) { item ->
                    ArchiveMediaCard(item = item, onClick = { onOpenDetails(item.identifier) })
                }
            }
        }
    }
}

private fun formatFileSizeBytes(bytes: Long?): String? {
    if (bytes == null || bytes <= 0L) return null
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    if (gb >= 1.0) return String.format(Locale.ROOT, "%.2f GB", gb)
    val mb = bytes / (1024.0 * 1024.0)
    if (mb >= 1.0) return String.format(Locale.ROOT, "%.0f MB", mb)
    val kb = bytes / 1024.0
    return String.format(Locale.ROOT, "%.0f KB", kb)
}
