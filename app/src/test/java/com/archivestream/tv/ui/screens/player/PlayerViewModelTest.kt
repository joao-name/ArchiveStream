package com.archivestream.tv.ui.screens.player

import androidx.lifecycle.SavedStateHandle
import com.archivestream.tv.domain.model.ArchiveFileEntry
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.usecase.StreamSelector
import com.archivestream.tv.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `selecting a different video file from the same item starts at zero and displays file title`() = runTest {
        val details = multiVideoDetails()
        val savedHistory = PlaybackHistoryItem(
            identifier = details.identifier,
            title = details.title,
            thumbnailUrl = details.thumbnailUrl,
            mediaKind = MediaKind.VIDEO,
            positionMs = 185_000L,
            durationMs = 600_000L,
            fileName = "ep01_pilot.mp4",
            trackIndex = 0,
            isCompleted = false
        )

        val vm = createViewModel(
            savedState = mapOf(
                "identifier" to details.identifier,
                "fileName" to "ep02_second_adventure.mp4",
                "trackIndex" to -1
            ),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("ep02_second_adventure.mp4", state.videoStream?.fileName)
        assertEquals(0L, state.resumePositionMs)
        assertEquals("The Second Adventure", state.displayTitle)
        assertEquals("Classic Cartoons Pack · 2/2", state.displaySubtitle)
    }

    @Test
    fun `selecting the same video file or continuing resumes at saved position`() = runTest {
        val details = multiVideoDetails()
        val savedHistory = PlaybackHistoryItem(
            identifier = details.identifier,
            title = details.title,
            thumbnailUrl = details.thumbnailUrl,
            mediaKind = MediaKind.VIDEO,
            positionMs = 185_000L,
            durationMs = 600_000L,
            fileName = "ep01_pilot.mp4",
            trackIndex = 0,
            isCompleted = false
        )

        val vmExplicitSame = createViewModel(
            savedState = mapOf(
                "identifier" to details.identifier,
                "fileName" to "ep01_pilot.mp4",
                "trackIndex" to -1
            ),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()

        assertEquals("ep01_pilot.mp4", vmExplicitSame.uiState.value.videoStream?.fileName)
        assertEquals(185_000L, vmExplicitSame.uiState.value.resumePositionMs)
        assertEquals("ep01 pilot", vmExplicitSame.uiState.value.displayTitle)

        val vmContinue = createViewModel(
            savedState = mapOf(
                "identifier" to details.identifier,
                "fileName" to "",
                "trackIndex" to -1
            ),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()

        assertEquals("ep01_pilot.mp4", vmContinue.uiState.value.videoStream?.fileName)
        assertEquals(185_000L, vmContinue.uiState.value.resumePositionMs)
    }

    @Test
    fun `single video item displays curated item title instead of raw filename`() = runTest {
        val details = ArchiveMediaDetails(
            identifier = "night_living_dead",
            title = "Night of the Living Dead (1968)",
            year = "1968",
            creator = "George A. Romero",
            runtimeFormatted = "96 min",
            cleanSynopsis = "Classic film",
            collections = listOf("feature_films"),
            thumbnailUrl = "https://archive.org/services/img/night_living_dead",
            mediaKind = MediaKind.VIDEO,
            files = listOf(
                ArchiveFileEntry(
                    name = "night_living_dead_512kb.mp4",
                    source = "derivative",
                    format = "MPEG4",
                    height = 720
                )
            )
        )

        val vm = createViewModel(
            savedState = mapOf("identifier" to details.identifier, "trackIndex" to -1),
            details = details,
            savedProgress = null
        )
        advanceUntilIdle()

        assertEquals("Night of the Living Dead (1968)", vm.uiState.value.displayTitle)
        assertNull(vm.uiState.value.displaySubtitle)
    }

    @Test
    fun `playing next video in item resets resume position and updates displayTitle`() = runTest {
        val details = multiVideoDetails()
        val savedHistory = PlaybackHistoryItem(
            identifier = details.identifier,
            title = details.title,
            thumbnailUrl = details.thumbnailUrl,
            mediaKind = MediaKind.VIDEO,
            positionMs = 120_000L,
            durationMs = 600_000L,
            fileName = "ep01_pilot.mp4",
            trackIndex = 0,
            isCompleted = false
        )

        val vm = createViewModel(
            savedState = mapOf("identifier" to details.identifier, "fileName" to "ep01_pilot.mp4"),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()

        vm.playNextVideoInItem()

        val state = vm.uiState.value
        assertEquals("ep02_second_adventure.mp4", state.videoStream?.fileName)
        assertEquals(0L, state.resumePositionMs)
        assertEquals("The Second Adventure", state.displayTitle)
        assertEquals("Classic Cartoons Pack · 2/2", state.displaySubtitle)
    }

    @Test
    fun `selecting a different audio track including index zero starts at zero while continue resumes saved track`() = runTest {
        val details = ArchiveMediaDetails(
            identifier = "live_concert_99",
            title = "Live Concert 1999",
            year = "1999",
            creator = "Band",
            runtimeFormatted = null,
            cleanSynopsis = "Concert",
            collections = listOf("etree"),
            thumbnailUrl = "https://archive.org/services/img/live_concert_99",
            mediaKind = MediaKind.AUDIO,
            files = listOf(
                ArchiveFileEntry(name = "01_intro.mp3", format = "VBR MP3", title = "Intro", track = "1"),
                ArchiveFileEntry(name = "02_hit_song.mp3", format = "VBR MP3", title = "Hit Song", track = "2"),
                ArchiveFileEntry(name = "03_encore.mp3", format = "VBR MP3", title = "Encore", track = "3")
            )
        )
        val savedHistory = PlaybackHistoryItem(
            identifier = details.identifier,
            title = details.title,
            thumbnailUrl = details.thumbnailUrl,
            mediaKind = MediaKind.AUDIO,
            positionMs = 95_000L,
            durationMs = 240_000L,
            fileName = null,
            trackIndex = 1,
            isCompleted = false
        )

        // Explicitly clicking Track 0 (different from saved track 1)
        val vmTrackZero = createViewModel(
            savedState = mapOf("identifier" to details.identifier, "trackIndex" to 0),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()
        assertEquals(0, vmTrackZero.uiState.value.initialTrackIndex)
        assertEquals(0L, vmTrackZero.uiState.value.resumePositionMs)

        // Explicitly clicking Track 2 (different from saved track 1)
        val vmTrackTwo = createViewModel(
            savedState = mapOf("identifier" to details.identifier, "trackIndex" to 2),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()
        assertEquals(2, vmTrackTwo.uiState.value.initialTrackIndex)
        assertEquals(0L, vmTrackTwo.uiState.value.resumePositionMs)

        // Continue watching (trackIndex = -1) resumes saved track 1 and position
        val vmContinue = createViewModel(
            savedState = mapOf("identifier" to details.identifier, "trackIndex" to -1),
            details = details,
            savedProgress = savedHistory
        )
        advanceUntilIdle()
        assertEquals(1, vmContinue.uiState.value.initialTrackIndex)
        assertEquals(95_000L, vmContinue.uiState.value.resumePositionMs)
    }

    @Test
    fun `queue playlist exposes nextUp metadata, playQueueItemAt jumps items, and toggleAutoPlayNext persists`() = runTest {
        PlayerQueueHolder.clear()
        PlayerQueueHolder.setActiveList(
            listTitle = "Animações Clássicas",
            items = listOf(
                ArchiveMediaSummary(
                    identifier = "vid_1",
                    title = "Primeiro Desenho",
                    year = "1940",
                    cleanSynopsis = "",
                    primaryCollection = "classic_cartoons",
                    thumbnailUrl = "https://archive.org/services/img/vid_1"
                ),
                ArchiveMediaSummary(
                    identifier = "vid_2",
                    title = "Segundo Desenho",
                    year = "1942",
                    cleanSynopsis = "",
                    primaryCollection = "classic_cartoons",
                    thumbnailUrl = "https://archive.org/services/img/vid_2"
                )
            )
        )
        val singleVideoDetails = ArchiveMediaDetails(
            identifier = "vid_1",
            title = "Primeiro Desenho",
            year = "1940",
            creator = "Studio",
            runtimeFormatted = null,
            cleanSynopsis = "",
            collections = listOf("classic_cartoons"),
            thumbnailUrl = "https://archive.org/services/img/vid_1",
            mediaKind = MediaKind.VIDEO,
            files = listOf(
                ArchiveFileEntry(name = "vid_1.mp4", source = "derivative", format = "MPEG4", height = 720)
            )
        )

        val prefsFlow = MutableStateFlow(UserPreferences(autoPlayNextEnabled = true))
        val vm = createViewModel(
            savedState = mapOf("identifier" to "vid_1", "queue" to "vid_1,vid_2", "index" to 0),
            details = singleVideoDetails,
            savedProgress = null,
            prefsFlow = prefsFlow
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value.hasVideoPlaylist)
        assertEquals("Animações Clássicas", vm.uiState.value.queueTitle)
        assertEquals("Segundo Desenho", vm.uiState.value.nextUp?.title)
        assertEquals(2, vm.uiState.value.nextUp?.nextNumber)
        assertEquals(2, vm.uiState.value.nextUp?.totalCount)

        assertTrue(
            shouldShowUpNextCard(
                isAudioMode = false,
                hasError = false,
                hasNextVideo = true,
                dismissed = false,
                durationMs = 100_000L,
                positionMs = 90_000L,
                autoPlayNextEnabled = true
            )
        )
        assertFalse(
            shouldShowUpNextCard(
                isAudioMode = false,
                hasError = false,
                hasNextVideo = true,
                dismissed = false,
                durationMs = 100_000L,
                positionMs = 90_000L,
                autoPlayNextEnabled = false
            )
        )

        vm.toggleAutoPlayNext()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.autoPlayNextEnabled)
        assertFalse(prefsFlow.value.autoPlayNextEnabled)

        vm.playQueueItemAt(1)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.queueIndex)
        assertEquals("vid_2", vm.uiState.value.identifier)
        PlayerQueueHolder.clear()
    }

    @Test
    fun `player OSD exposes synopsis, channel label, channel number, clock preference and pause-only badge`() = runTest {
        PlayerQueueHolder.clear()
        val details = multiVideoDetails()
        val prefsFlow = MutableStateFlow(UserPreferences(playerClockEnabled = false))

        val vm = createViewModel(
            savedState = mapOf("identifier" to details.identifier, "fileName" to "ep02_second_adventure.mp4"),
            details = details,
            savedProgress = null,
            prefsFlow = prefsFlow
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("Multiple episodes", state.synopsis)
        assertEquals("1955", state.year)
        assertEquals("Archive", state.creator)
        assertEquals("CLASSIC CARTOONS", state.channelLabel)
        assertEquals("02", state.channelNumberLabel)
        assertFalse(state.playerClockEnabled)

        prefsFlow.value = prefsFlow.value.copy(playerClockEnabled = true)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.playerClockEnabled)

        vm.selectScanlineMode(ScanlineMode.BROADCAST_PVM)
        vm.selectScanlineIntensity(RetroFilterIntensity.STRONG)
        advanceUntilIdle()
        assertEquals(ScanlineMode.BROADCAST_PVM, vm.uiState.value.scanlineMode)
        assertEquals(ScanlineMode.BROADCAST_PVM, prefsFlow.value.scanlineMode)
        assertEquals(RetroFilterIntensity.STRONG, vm.uiState.value.scanlineIntensity)
        assertEquals(RetroFilterIntensity.STRONG, prefsFlow.value.scanlineIntensity)

        prefsFlow.value = prefsFlow.value.copy(gpuRetroFiltersEnabled = true)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.gpuRetroFiltersEnabled)

        // Pause badge only appears when controls are hidden and video is paused
        assertTrue(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = false,
                controlsVisible = false,
                isPlaying = false
            )
        )
        assertFalse(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = false,
                controlsVisible = true,
                isPlaying = false
            )
        )
        assertFalse(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = false,
                controlsVisible = false,
                isPlaying = true
            )
        )
    }

    private fun multiVideoDetails() = ArchiveMediaDetails(
        identifier = "classic_cartoons_pack",
        title = "Classic Cartoons Pack",
        year = "1955",
        creator = "Archive",
        runtimeFormatted = null,
        cleanSynopsis = "Multiple episodes",
        collections = listOf("classic_cartoons"),
        thumbnailUrl = "https://archive.org/services/img/classic_cartoons_pack",
        mediaKind = MediaKind.VIDEO,
        files = listOf(
            ArchiveFileEntry(
                name = "ep01_pilot.mp4",
                source = "derivative",
                format = "MPEG4",
                track = "1",
                height = 720
            ),
            ArchiveFileEntry(
                name = "ep02_second_adventure.mp4",
                source = "derivative",
                format = "MPEG4",
                title = "The Second Adventure",
                track = "2",
                height = 720
            )
        )
    )

    private fun createViewModel(
        savedState: Map<String, Any?>,
        details: ArchiveMediaDetails,
        savedProgress: PlaybackHistoryItem?,
        prefsFlow: MutableStateFlow<UserPreferences> = MutableStateFlow(UserPreferences())
    ): PlayerViewModel {
        val fakeCatalog = object : CatalogRepository {
            override suspend fun getCollectionItems(
                collectionId: String,
                displayLabel: String,
                page: Int,
                rows: Int,
                yearRange: YearRange?,
                mediaFilter: MediaKind?,
                textFilter: String?,
                filters: MediaFilterCriteria
            ) = Result.success(emptyList<ArchiveMediaSummary>())

            override suspend fun getSubCollections(
                collectionId: String,
                page: Int,
                rows: Int,
                textFilter: String?
            ) = Result.success(emptyList<ArchiveMediaSummary>())

            override suspend fun searchMedia(
                query: String,
                page: Int,
                rows: Int,
                yearRange: YearRange?,
                collectionsOnly: Boolean,
                filters: MediaFilterCriteria
            ) = Result.success(emptyList<ArchiveMediaSummary>())

            override suspend fun getMovieDetails(identifier: String, forceRefresh: Boolean) =
                Result.success(details)

            override suspend fun getSimilarItems(identifier: String, fallbackCollection: String?) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }

        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
            override suspend fun setScanlineMode(mode: ScanlineMode) {
                prefsFlow.value = prefsFlow.value.copy(scanlineMode = mode)
            }
            override suspend fun setScanlineIntensity(intensity: RetroFilterIntensity) {
                prefsFlow.value = prefsFlow.value.copy(scanlineIntensity = intensity)
            }
            override suspend fun setGpuRetroFiltersEnabled(enabled: Boolean) {
                prefsFlow.value = prefsFlow.value.copy(gpuRetroFiltersEnabled = enabled)
            }
            override suspend fun setAutoPlayNextEnabled(enabled: Boolean) {
                prefsFlow.value = prefsFlow.value.copy(autoPlayNextEnabled = enabled)
            }
        }

        val fakeHistory = object : PlaybackHistoryRepository {
            override fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>> = flowOf(emptyList())
            override fun observeAllHistory(): Flow<List<PlaybackHistoryItem>> = flowOf(emptyList())
            override suspend fun getProgress(identifier: String): PlaybackHistoryItem? = savedProgress
            override suspend fun saveProgress(
                identifier: String,
                title: String,
                thumbnailUrl: String,
                mediaKind: MediaKind,
                positionMs: Long,
                durationMs: Long,
                fileName: String?,
                trackIndex: Int,
                forceCompleted: Boolean
            ) = Unit
            override suspend fun removeItem(identifier: String) = Unit
            override suspend fun clearAll() = Unit
        }

        return PlayerViewModel(
            savedStateHandle = SavedStateHandle(savedState),
            catalogRepository = fakeCatalog,
            preferencesRepository = fakePrefs,
            playbackHistoryRepository = fakeHistory,
            streamSelector = StreamSelector()
        )
    }

    @Test
    fun `resolvePostOverlayFocusTarget routes playlist selection, close, scanline, subtitles and hidden controls accurately`() {
        // After switching video from playlist drawer -> focus returns to Play/Pause
        assertEquals(
            BannerFocusTarget.PLAY_PAUSE,
            resolvePostOverlayFocusTarget(
                requestedTarget = BannerFocusTarget.PLAY_PAUSE,
                controlsVisible = true,
                isAudioMode = false,
                hasVideoPlaylist = true,
                hasSubtitles = true
            )
        )
        // Closing playlist drawer without changing item -> focus returns to Playlist button
        assertEquals(
            BannerFocusTarget.PLAYLIST,
            resolvePostOverlayFocusTarget(
                requestedTarget = BannerFocusTarget.PLAYLIST,
                controlsVisible = true,
                isAudioMode = false,
                hasVideoPlaylist = true,
                hasSubtitles = false
            )
        )
        // Closing scanline menu -> focus returns to CRT Scanline button
        assertEquals(
            BannerFocusTarget.SCANLINE,
            resolvePostOverlayFocusTarget(
                requestedTarget = BannerFocusTarget.SCANLINE,
                controlsVisible = true,
                isAudioMode = false,
                hasVideoPlaylist = false,
                hasSubtitles = false
            )
        )
        // Closing subtitle picker -> focus returns to Subtitles button (or PLAY_PAUSE if none)
        assertEquals(
            BannerFocusTarget.SUBTITLES,
            resolvePostOverlayFocusTarget(
                requestedTarget = BannerFocusTarget.SUBTITLES,
                controlsVisible = true,
                isAudioMode = false,
                hasVideoPlaylist = true,
                hasSubtitles = true
            )
        )
        assertEquals(
            BannerFocusTarget.PLAY_PAUSE,
            resolvePostOverlayFocusTarget(
                requestedTarget = BannerFocusTarget.SUBTITLES,
                controlsVisible = true,
                isAudioMode = false,
                hasVideoPlaylist = true,
                hasSubtitles = false
            )
        )
        // Controls hidden -> returns NONE so player surface receives focus
        assertEquals(
            BannerFocusTarget.NONE,
            resolvePostOverlayFocusTarget(
                requestedTarget = BannerFocusTarget.PLAY_PAUSE,
                controlsVisible = false,
                isAudioMode = false,
                hasVideoPlaylist = true,
                hasSubtitles = true
            )
        )
    }
}
