package com.archivestream.tv.ui.screens.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.AudioTrackItem
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SelectedStream
import com.archivestream.tv.domain.model.StreamSelectionResult
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.usecase.StreamSelector
import com.archivestream.tv.domain.util.resolveSystemLanguageCode
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerNextUp(
    val key: String,
    val title: String,
    val nextNumber: Int,
    val totalCount: Int,
    val isInItemVideo: Boolean
)

data class PlayerUiState(
    val identifier: String = "",
    val title: String = "",
    val thumbnailUrl: String = "",
    val mediaKind: MediaKind = MediaKind.VIDEO,
    val isLoading: Boolean = true,
    val videoStream: SelectedStream? = null,
    val availableVideos: List<SelectedStream> = emptyList(),
    val currentVideoIndex: Int = 0,
    val audioTracks: List<AudioTrackItem> = emptyList(),
    val initialTrackIndex: Int = 0,
    val resumePositionMs: Long = 0L,
    val audioFormatBadge: String? = null,
    val selectedSubtitleId: String? = null,
    val scanlineMode: ScanlineMode = ScanlineMode.OFF,
    val scanlineIntensity: RetroFilterIntensity = RetroFilterIntensity.MEDIUM,
    val gpuRetroFiltersEnabled: Boolean = false,
    val autoPlayNextEnabled: Boolean = true,
    val playerClockEnabled: Boolean = true,
    val synopsis: String = "",
    val year: String? = null,
    val creator: String? = null,
    val channelLabel: String = "",
    val queueTitle: String = "",
    val queueIds: List<String> = emptyList(),
    val queueItems: List<QueuePlaylistEntry> = emptyList(),
    val queueIndex: Int = 0,
    val errorMessage: String? = null
) {
    val isAudioMode: Boolean
        get() = videoStream == null && audioTracks.isNotEmpty()

    val hasNextVideoInItem: Boolean
        get() = !isAudioMode && currentVideoIndex < availableVideos.lastIndex

    val hasPreviousVideoInItem: Boolean
        get() = !isAudioMode && currentVideoIndex > 0

    val nextVideoInItem: SelectedStream?
        get() = if (hasNextVideoInItem) availableVideos.getOrNull(currentVideoIndex + 1) else null

    val hasPreviousInQueue: Boolean
        get() = queueIndex > 0

    val hasNextInQueue: Boolean
        get() = queueIndex < queueIds.lastIndex

    val hasVideoPlaylist: Boolean
        get() = !isAudioMode && (availableVideos.size > 1 || queueIds.size > 1)

    val nextUp: PlayerNextUp?
        get() {
            if (isAudioMode) return null
            val nextInItem = nextVideoInItem
            if (nextInItem != null) {
                return PlayerNextUp(
                    key = "file:${nextInItem.fileName}",
                    title = nextInItem.displayTitle,
                    nextNumber = currentVideoIndex + 2,
                    totalCount = availableVideos.size,
                    isInItemVideo = true
                )
            }
            if (hasNextInQueue) {
                val nextId = queueIds[queueIndex + 1]
                val nextTitle = queueItems.getOrNull(queueIndex + 1)?.title
                    ?.takeIf { it.isNotBlank() }
                    ?: nextId
                return PlayerNextUp(
                    key = "queue:$nextId",
                    title = nextTitle,
                    nextNumber = queueIndex + 2,
                    totalCount = queueIds.size,
                    isInItemVideo = false
                )
            }
            return null
        }

    val displayTitle: String
        get() {
            val stream = videoStream
            return if (!isAudioMode && availableVideos.size > 1 && stream != null) {
                stream.displayTitle
            } else {
                title
            }
        }

    val displaySubtitle: String?
        get() = if (!isAudioMode && availableVideos.size > 1 && videoStream != null) {
            "$title · ${currentVideoIndex + 1}/${availableVideos.size}"
        } else {
            null
        }

    val channelNumberLabel: String
        get() = when {
            !isAudioMode && availableVideos.size > 1 -> String.format(Locale.ROOT, "%02d", currentVideoIndex + 1)
            queueIds.size > 1 -> String.format(Locale.ROOT, "%02d", queueIndex + 1)
            else -> "01"
        }
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val preferencesRepository: PreferencesRepository,
    private val playbackHistoryRepository: PlaybackHistoryRepository,
    private val streamSelector: StreamSelector
) : ViewModel() {

    private val initialId: String = checkNotNull(savedStateHandle["identifier"])
    private val rawQueue: String = savedStateHandle["queue"] ?: ""
    private val initialIndex: Int = savedStateHandle["index"] ?: 0
    private val preferredFileName: String? = (savedStateHandle["fileName"] as? String)?.takeIf { it.isNotBlank() }
    private val requestedTrackIndex: Int = savedStateHandle["trackIndex"] ?: -1

    private val queueList: List<String> = rawQueue
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .ifEmpty { listOf(initialId) }

    private val initialQueueItems: List<QueuePlaylistEntry> = queueList.map { id ->
        PlayerQueueHolder.getEntry(id) ?: QueuePlaylistEntry(
            identifier = id,
            title = id,
            thumbnailUrl = "https://archive.org/services/img/$id"
        )
    }

    private val _uiState = MutableStateFlow(
        PlayerUiState(
            identifier = queueList.getOrElse(initialIndex) { initialId },
            queueTitle = PlayerQueueHolder.getListTitle(),
            queueIds = queueList,
            queueItems = initialQueueItems,
            queueIndex = initialIndex.coerceIn(0, queueList.lastIndex)
        )
    )
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userPreferences.collectLatest { prefs ->
                _uiState.update {
                    it.copy(
                        scanlineMode = prefs.scanlineMode,
                        scanlineIntensity = prefs.scanlineIntensity,
                        gpuRetroFiltersEnabled = prefs.gpuRetroFiltersEnabled,
                        autoPlayNextEnabled = prefs.autoPlayNextEnabled,
                        playerClockEnabled = prefs.playerClockEnabled
                    )
                }
            }
        }
        prepareStreamAt(_uiState.value.queueIndex)
    }

    fun selectSubtitle(subtitleId: String?) {
        _uiState.update { it.copy(selectedSubtitleId = subtitleId) }
    }

    fun cycleScanlineMode() {
        selectScanlineMode(_uiState.value.scanlineMode.next())
    }

    fun selectScanlineMode(mode: ScanlineMode) {
        if (_uiState.value.scanlineMode == mode) return
        _uiState.update { it.copy(scanlineMode = mode) }
        viewModelScope.launch {
            preferencesRepository.setScanlineMode(mode)
        }
    }

    fun selectScanlineIntensity(intensity: RetroFilterIntensity) {
        if (_uiState.value.scanlineIntensity == intensity) return
        _uiState.update { it.copy(scanlineIntensity = intensity) }
        viewModelScope.launch {
            preferencesRepository.setScanlineIntensity(intensity)
        }
    }

    fun toggleAutoPlayNext() {
        val next = !_uiState.value.autoPlayNextEnabled
        _uiState.update { it.copy(autoPlayNextEnabled = next) }
        viewModelScope.launch {
            preferencesRepository.setAutoPlayNextEnabled(next)
        }
    }

    fun playQueueItemAt(index: Int) {
        val safeIndex = index.coerceIn(0, queueList.lastIndex)
        if (safeIndex == _uiState.value.queueIndex && !_uiState.value.isLoading) return
        prepareStreamAt(safeIndex)
    }

    fun playNextUp() {
        val state = _uiState.value
        when {
            state.hasNextVideoInItem -> playNextVideoInItem()
            state.hasNextInQueue -> playNextInQueue()
        }
    }

    fun playNextInQueue() {
        val state = _uiState.value
        if (state.hasNextInQueue) {
            prepareStreamAt(state.queueIndex + 1)
        }
    }

    fun playPreviousInQueue() {
        val state = _uiState.value
        if (state.hasPreviousInQueue) {
            prepareStreamAt(state.queueIndex - 1)
        }
    }

    fun playVideoInItemAt(index: Int) {
        val state = _uiState.value
        val target = state.availableVideos.getOrNull(index) ?: return
        val defaultSub = target.subtitles.firstOrNull { it.isDefault }?.id
        _uiState.update {
            it.copy(
                videoStream = target,
                currentVideoIndex = index,
                resumePositionMs = 0L,
                selectedSubtitleId = defaultSub,
                errorMessage = null
            )
        }
    }

    fun playNextVideoInItem() {
        val state = _uiState.value
        if (state.hasNextVideoInItem) {
            playVideoInItemAt(state.currentVideoIndex + 1)
        }
    }

    fun playPreviousVideoInItem() {
        val state = _uiState.value
        if (state.hasPreviousVideoInItem) {
            playVideoInItemAt(state.currentVideoIndex - 1)
        }
    }

    fun persistProgress(
        positionMs: Long,
        durationMs: Long,
        trackIndex: Int,
        forceCompleted: Boolean = false
    ) {
        val state = _uiState.value
        if (state.title.isBlank() || state.isLoading) return
        viewModelScope.launch(NonCancellable) {
            playbackHistoryRepository.saveProgress(
                identifier = state.identifier,
                title = state.title,
                thumbnailUrl = state.thumbnailUrl,
                mediaKind = state.mediaKind,
                positionMs = positionMs,
                durationMs = durationMs,
                fileName = state.videoStream?.fileName,
                trackIndex = trackIndex,
                forceCompleted = forceCompleted
            )
        }
    }

    fun retry() {
        prepareStreamAt(_uiState.value.queueIndex)
    }

    private fun prepareStreamAt(index: Int) {
        val targetId = queueList.getOrElse(index) { initialId }
        _uiState.update {
            it.copy(
                identifier = targetId,
                queueIndex = index,
                isLoading = true,
                videoStream = null,
                audioTracks = emptyList(),
                resumePositionMs = 0L,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val prefs = preferencesRepository.userPreferences.first()
            val savedProgress = playbackHistoryRepository.getProgress(targetId)
            val explicitFile = if (index == initialIndex) preferredFileName else null
            val resolvedFileName = explicitFile ?: savedProgress?.fileName

            catalogRepository.getMovieDetails(targetId).fold(
                onSuccess = { details ->
                    applyLoadedDetails(
                        details = details,
                        index = index,
                        resolvedFileName = resolvedFileName,
                        explicitFile = explicitFile,
                        savedProgress = savedProgress,
                        prefs = prefs
                    )
                },
                onFailure = ::applyLoadFailure
            )
        }
    }

    private fun applyLoadedDetails(
        details: ArchiveMediaDetails,
        index: Int,
        resolvedFileName: String?,
        explicitFile: String?,
        savedProgress: PlaybackHistoryItem?,
        prefs: UserPreferences
    ) {
        when (
            val selection = streamSelector.select(
                identifier = details.identifier,
                files = details.files,
                preferredQuality = prefs.preferredQuality,
                subtitlePreference = SubtitlePreference.OFF,
                mediaKindHint = details.mediaKind,
                preferredFileName = resolvedFileName,
                preferredLanguageCode = resolveSystemLanguageCode(languageOverride = prefs.appLanguage)
            )
        ) {
            is StreamSelectionResult.VideoSuccess ->
                applyVideoSelection(selection, details, explicitFile, savedProgress, prefs)
            is StreamSelectionResult.AudioPlaylistSuccess ->
                applyAudioSelection(selection, index, details, savedProgress)
            is StreamSelectionResult.UnsupportedFormat ->
                applyUnsupportedFormat(details)
        }
    }

    private fun applyVideoSelection(
        selection: StreamSelectionResult.VideoSuccess,
        details: ArchiveMediaDetails,
        explicitFile: String?,
        savedProgress: PlaybackHistoryItem?,
        prefs: UserPreferences
    ) {
        val resolvedVideos = selection.availableVideos.ifEmpty { listOf(selection.stream) }
        val resolvedVideoIdx = resolvedVideos
            .indexOfFirst { it.fileName == selection.stream.fileName }
            .coerceAtLeast(0)
        val defaultSub = selection.stream.subtitles.firstOrNull { it.isDefault }?.id
        val videoResumePos = resolveVideoResumePosition(
            savedProgress = savedProgress,
            selectedFileName = selection.stream.fileName,
            explicitFile = explicitFile,
            totalVideos = resolvedVideos.size
        )
        val resolvedChannel = resolveChannelLabel(_uiState.value.queueTitle, details.collections)
        _uiState.update {
            it.copy(
                isLoading = false,
                title = details.title,
                thumbnailUrl = details.thumbnailUrl,
                mediaKind = details.mediaKind,
                synopsis = details.cleanSynopsis,
                year = details.year,
                creator = details.creator,
                channelLabel = resolvedChannel,
                videoStream = selection.stream,
                availableVideos = resolvedVideos,
                currentVideoIndex = resolvedVideoIdx,
                audioTracks = emptyList(),
                resumePositionMs = videoResumePos,
                selectedSubtitleId = defaultSub,
                scanlineMode = prefs.scanlineMode,
                scanlineIntensity = prefs.scanlineIntensity,
                gpuRetroFiltersEnabled = prefs.gpuRetroFiltersEnabled,
                errorMessage = null
            )
        }
    }

    private fun resolveVideoResumePosition(
        savedProgress: PlaybackHistoryItem?,
        selectedFileName: String,
        explicitFile: String?,
        totalVideos: Int
    ): Long {
        if (savedProgress == null || !savedProgress.isResumeCandidate) return 0L
        val shouldResume = when {
            savedProgress.fileName != null -> savedProgress.fileName == selectedFileName
            explicitFile == null -> true
            else -> totalVideos == 1
        }
        return if (shouldResume) savedProgress.positionMs else 0L
    }

    private fun applyAudioSelection(
        selection: StreamSelectionResult.AudioPlaylistSuccess,
        index: Int,
        details: ArchiveMediaDetails,
        savedProgress: PlaybackHistoryItem?
    ) {
        val hasExplicitTrack = index == initialIndex && requestedTrackIndex >= 0
        val startTrack = resolveAudioStartTrack(hasExplicitTrack, savedProgress, selection.tracks.size)
        val audioResumePos = resolveAudioResumePosition(savedProgress, hasExplicitTrack, startTrack)
        val resolvedChannel = resolveChannelLabel(_uiState.value.queueTitle, details.collections)
        _uiState.update {
            it.copy(
                isLoading = false,
                title = details.title,
                thumbnailUrl = details.thumbnailUrl,
                mediaKind = MediaKind.AUDIO,
                synopsis = details.cleanSynopsis,
                year = details.year,
                creator = details.creator,
                channelLabel = resolvedChannel,
                videoStream = null,
                audioTracks = selection.tracks,
                initialTrackIndex = startTrack,
                resumePositionMs = audioResumePos,
                audioFormatBadge = selection.formatBadge,
                selectedSubtitleId = null,
                errorMessage = null
            )
        }
    }

    private fun resolveAudioStartTrack(
        hasExplicitTrack: Boolean,
        savedProgress: PlaybackHistoryItem?,
        trackCount: Int
    ): Int {
        val rawTrack = when {
            hasExplicitTrack -> requestedTrackIndex
            savedProgress != null && savedProgress.isResumeCandidate -> savedProgress.trackIndex
            else -> 0
        }
        return rawTrack.coerceIn(0, (trackCount - 1).coerceAtLeast(0))
    }

    private fun resolveAudioResumePosition(
        savedProgress: PlaybackHistoryItem?,
        hasExplicitTrack: Boolean,
        startTrack: Int
    ): Long {
        if (savedProgress == null || !savedProgress.isResumeCandidate) return 0L
        val matchesRequestedTrack = !hasExplicitTrack || savedProgress.trackIndex == startTrack
        return if (matchesRequestedTrack) savedProgress.positionMs else 0L
    }

    private fun applyUnsupportedFormat(details: ArchiveMediaDetails) {
        _uiState.update {
            it.copy(
                isLoading = false,
                title = details.title,
                thumbnailUrl = details.thumbnailUrl,
                synopsis = details.cleanSynopsis,
                year = details.year,
                creator = details.creator,
                channelLabel = resolveChannelLabel(
                    queueTitle = it.queueTitle,
                    collections = details.collections
                ),
                errorMessage = "unsupported_format"
            )
        }
    }

    private fun applyLoadFailure(err: Throwable) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = err.message ?: "network_error"
            )
        }
    }

    internal companion object {
        private val GENERIC_CHANNEL_COLLECTIONS = setOf(
            "movies",
            "audio",
            "etree",
            "opensource_movies",
            "opensource_audio",
            "community_video",
            "community_audio",
            "additional_collections"
        )

        internal fun resolveChannelLabel(
            queueTitle: String,
            collections: List<String>
        ): String {
            val cleanQueue = queueTitle.trim()
            if (cleanQueue.isNotEmpty()) return cleanQueue
            val picked = collections
                .map { it.trim() }
                .firstOrNull { col ->
                    col.isNotEmpty() &&
                        col.lowercase(Locale.ROOT) !in GENERIC_CHANNEL_COLLECTIONS &&
                        !col.startsWith("fav-", ignoreCase = true)
                }
            return picked
                ?.replace('_', ' ')
                ?.replace('-', ' ')
                ?.replace(Regex("\\s+"), " ")
                ?.trim()
                ?.uppercase(Locale.ROOT)
                .orEmpty()
        }
    }
}
