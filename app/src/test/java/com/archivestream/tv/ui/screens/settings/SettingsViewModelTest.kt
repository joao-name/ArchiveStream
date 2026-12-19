package com.archivestream.tv.ui.screens.settings

import com.archivestream.tv.data.remote.control.RemoteCommand
import com.archivestream.tv.data.remote.control.RemoteControlController
import com.archivestream.tv.data.remote.control.RemoteServerState
import com.archivestream.tv.data.repository.GitHubRateLimitException
import com.archivestream.tv.domain.model.ApkDownloadEvent
import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppReleaseInfo
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.AppUpdateErrorReason
import com.archivestream.tv.domain.model.AppUpdateState
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.repository.AppUpdateRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.testing.FakeUserListsRepository
import com.archivestream.tv.testing.MainDispatcherRule
import com.archivestream.tv.ui.components.calculateRetroVolumeBars
import com.archivestream.tv.ui.components.calculateRetroVolumePercent
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `settings tabs expose General, Home, Appearance, Remote and About in expected order`() {
        assertEquals(
            listOf(
                SettingsTab.GENERAL,
                SettingsTab.HOME,
                SettingsTab.APPEARANCE,
                SettingsTab.REMOTE,
                SettingsTab.ABOUT
            ),
            SettingsTab.entries
        )
    }

    @Test
    fun `selectTheme and selectScanlineMode persist updated appearance preferences`() = runTest {
        val prefsFlow = MutableStateFlow(UserPreferences())
        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setPreferredQuality(quality: PlaybackQuality) {
                prefsFlow.value = prefsFlow.value.copy(preferredQuality = quality)
            }
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) {
                prefsFlow.value = prefsFlow.value.copy(preferredSubtitle = preference)
            }
            override suspend fun setIaUsername(rawUsername: String) {
                prefsFlow.value = prefsFlow.value.copy(iaUsername = rawUsername)
            }
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
            override suspend fun setAppTheme(theme: AppTheme) {
                prefsFlow.value = prefsFlow.value.copy(appTheme = theme)
            }
            override suspend fun setScanlineMode(mode: ScanlineMode) {
                prefsFlow.value = prefsFlow.value.copy(scanlineMode = mode)
            }
            override suspend fun setScanlineIntensity(intensity: RetroFilterIntensity) {
                prefsFlow.value = prefsFlow.value.copy(scanlineIntensity = intensity)
            }
            override suspend fun setGpuRetroFiltersEnabled(enabled: Boolean) {
                prefsFlow.value = prefsFlow.value.copy(gpuRetroFiltersEnabled = enabled)
            }
            override suspend fun setHomeRailOrder(orderedKeys: List<String>) {
                prefsFlow.value = prefsFlow.value.copy(homeRailOrder = orderedKeys)
            }
            override suspend fun setRetroVolumeOsdEnabled(enabled: Boolean) {
                prefsFlow.value = prefsFlow.value.copy(retroVolumeOsdEnabled = enabled)
            }
            override suspend fun setShowLocalFavoritesOnHome(visible: Boolean) {
                prefsFlow.value = prefsFlow.value.copy(showLocalFavoritesOnHome = visible)
            }
            override suspend fun setShowPublicFavoritesOnHome(visible: Boolean) {
                prefsFlow.value = prefsFlow.value.copy(showPublicFavoritesOnHome = visible)
            }
            override suspend fun setSplashStyle(style: SplashStyle) {
                prefsFlow.value = prefsFlow.value.copy(splashStyle = style)
            }
            override suspend fun setAppLanguage(language: AppLanguage) {
                prefsFlow.value = prefsFlow.value.copy(appLanguage = language)
            }
        }
        val fakeFavorites = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = MutableStateFlow(emptyList())
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(username: String, page: Int, rows: Int) =
                Result.success(emptyList<ArchiveMediaSummary>())
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }
        val fakeRss = object : RssChannelRepository {
            override fun observeSavedChannels(): Flow<List<RssChannel>> = MutableStateFlow(emptyList())
            override suspend fun addChannel(title: String?, rawUrlOrCollection: String) =
                Result.failure<RssChannel>(UnsupportedOperationException())
            override suspend fun removeChannel(channelId: Long) = Unit
            override suspend fun fetchChannelItems(channel: RssChannel) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }

        val fakeRemote = object : RemoteControlController {
            override val serverState: StateFlow<RemoteServerState> = MutableStateFlow(RemoteServerState())
            override val commands: SharedFlow<RemoteCommand> = MutableSharedFlow()
            override fun startServer() = Unit
            override fun stopServer() = Unit
            override fun regenerateToken() = Unit
        }

        val fakeUpdateRepo = object : AppUpdateRepository {
            override suspend fun fetchLatestRelease(): Result<AppReleaseInfo?> = Result.success(null)
        }

        val vm = SettingsViewModel(fakePrefs, fakeFavorites, fakeRss, fakeRemote, fakeUpdateRepo, FakeUserListsRepository())
        vm.selectTheme(AppTheme.WIN95)
        vm.selectSplashStyle(SplashStyle.BRAND_SMPTE)
        vm.selectAppLanguage(AppLanguage.PORTUGUESE)
        vm.selectScanlineMode(ScanlineMode.BROADCAST_PVM)
        vm.selectScanlineIntensity(RetroFilterIntensity.STRONG)
        vm.setGpuRetroFiltersEnabled(true)
        vm.setRetroVolumeOsdEnabled(true)
        vm.onUsernameDraftChanged("retro_fan")
        vm.saveUsername()
        advanceUntilIdle()

        assertEquals(AppTheme.WIN95, vm.uiState.value.preferences.appTheme)
        assertEquals(SplashStyle.BRAND_SMPTE, vm.uiState.value.preferences.splashStyle)
        assertEquals(AppLanguage.PORTUGUESE, vm.uiState.value.preferences.appLanguage)
        assertEquals(ScanlineMode.BROADCAST_PVM, vm.uiState.value.preferences.scanlineMode)
        assertEquals(RetroFilterIntensity.STRONG, vm.uiState.value.preferences.scanlineIntensity)
        assertEquals(true, vm.uiState.value.preferences.gpuRetroFiltersEnabled)
        assertEquals(true, vm.uiState.value.preferences.retroVolumeOsdEnabled)
        assertEquals(
            true,
            vm.uiState.value.orderedHomeRails.any { it.railKey == "favorites_local" }
        )
        assertEquals(
            true,
            vm.uiState.value.orderedHomeRails.any { it.railKey == "favorites_ia" }
        )

        vm.toggleLocalFavoritesOnHome()
        vm.togglePublicFavoritesOnHome()
        advanceUntilIdle()
        assertEquals(
            false,
            vm.uiState.value.orderedHomeRails.any { it.railKey == "favorites_local" }
        )
        assertEquals(
            false,
            vm.uiState.value.orderedHomeRails.any { it.railKey == "favorites_ia" }
        )
    }

    @Test
    fun `retro volume bar and percentage calculation handles normal, muted and edge values`() {
        assertEquals(0, calculateRetroVolumeBars(currentVolume = 0, maxVolume = 15, isMuted = false, totalBars = 20))
        assertEquals(10, calculateRetroVolumeBars(currentVolume = 10, maxVolume = 20, isMuted = false, totalBars = 20))
        assertEquals(20, calculateRetroVolumeBars(currentVolume = 15, maxVolume = 15, isMuted = false, totalBars = 20))
        assertEquals(0, calculateRetroVolumeBars(currentVolume = 12, maxVolume = 15, isMuted = true, totalBars = 20))
        assertEquals(0, calculateRetroVolumeBars(currentVolume = 5, maxVolume = 0, isMuted = false, totalBars = 20))

        assertEquals(50, calculateRetroVolumePercent(currentVolume = 10, maxVolume = 20, isMuted = false))
        assertEquals(0, calculateRetroVolumePercent(currentVolume = 10, maxVolume = 20, isMuted = true))
        assertEquals(100, calculateRetroVolumePercent(currentVolume = 20, maxVolume = 20, isMuted = false))
    }

    @Test
    fun `checkForUpdates resolves UpToDate, UpdateAvailable, NoReleasePublished and Errors`() = runTest {
        var nextResult: Result<AppReleaseInfo?> = Result.success(null)
        val vm = createTestViewModel(object : AppUpdateRepository {
            override suspend fun fetchLatestRelease(): Result<AppReleaseInfo?> = nextResult
        })

        vm.checkForUpdates(currentVersion = "5.10.0")
        advanceUntilIdle()
        assertEquals(AppUpdateState.NoReleasePublished("5.10.0"), vm.uiState.value.updateState)

        nextResult = Result.success(
            AppReleaseInfo(
                versionName = "5.10.0",
                tagName = "v5.10.0",
                htmlUrl = "https://github.com/joao-name/ArchiveStream/releases/tag/v5.10.0",
                publishedAt = null,
                releaseNotes = "Initial release"
            )
        )
        vm.checkForUpdates(currentVersion = "5.10.0")
        advanceUntilIdle()
        assertEquals(AppUpdateState.UpToDate("5.10.0"), vm.uiState.value.updateState)

        val newerRelease = AppReleaseInfo(
            versionName = "5.11.0",
            tagName = "v5.11.0",
            htmlUrl = "https://github.com/joao-name/ArchiveStream/releases/tag/v5.11.0",
            publishedAt = null,
            releaseNotes = "New features"
        )
        nextResult = Result.success(newerRelease)
        vm.checkForUpdates(currentVersion = "5.10.0")
        advanceUntilIdle()
        assertEquals(AppUpdateState.UpdateAvailable("5.10.0", newerRelease), vm.uiState.value.updateState)

        nextResult = Result.failure(GitHubRateLimitException())
        vm.checkForUpdates(currentVersion = "5.10.0")
        advanceUntilIdle()
        assertEquals(AppUpdateState.Error(AppUpdateErrorReason.RATE_LIMITED), vm.uiState.value.updateState)

        nextResult = Result.failure(IOException("offline"))
        vm.checkForUpdates(currentVersion = "5.10.0")
        advanceUntilIdle()
        assertEquals(AppUpdateState.Error(AppUpdateErrorReason.NETWORK), vm.uiState.value.updateState)
    }

    @Test
    fun `startUpdateDownload transitions through Downloading, PermissionRequired, ReadyToInstall and DownloadError`() = runTest {
        val release = AppReleaseInfo(
            versionName = "6.1.0",
            tagName = "v6.1.0",
            htmlUrl = "https://github.com/joao-name/ArchiveStream/releases/tag/v6.1.0",
            publishedAt = null,
            releaseNotes = "In-app updater",
            apkDownloadUrl = "https://github.com/joao-name/ArchiveStream/releases/download/v6.1.0/ArchiveStream-v6.1.0-c63-release.apk",
            apkFileName = "ArchiveStream-v6.1.0-c63-release.apk",
            apkSizeBytes = 1024L
        )
        var shouldFail = false
        var cleared = false
        val vm = createTestViewModel(object : AppUpdateRepository {
            override suspend fun fetchLatestRelease(): Result<AppReleaseInfo?> = Result.success(release)
            override fun downloadReleaseApk(release: AppReleaseInfo) = flow {
                emit(ApkDownloadEvent.Progress(512L, 1024L))
                if (shouldFail) {
                    emit(ApkDownloadEvent.Failed(AppUpdateErrorReason.NETWORK))
                } else {
                    emit(ApkDownloadEvent.Completed("/tmp/ArchiveStream-update.apk"))
                }
            }
            override fun clearCachedUpdates() {
                cleared = true
            }
        })

        vm.checkForUpdates(currentVersion = "6.0.0")
        advanceUntilIdle()

        // Without install permission -> PermissionRequired, then granted -> ReadyToInstall
        vm.startUpdateDownload(canInstallPackages = { false })
        advanceUntilIdle()
        assertEquals(
            AppUpdateState.PermissionRequired(release, "/tmp/ArchiveStream-update.apk"),
            vm.uiState.value.updateState
        )

        vm.onInstallPermissionResult(granted = true)
        assertEquals(
            AppUpdateState.ReadyToInstall(release, "/tmp/ArchiveStream-update.apk"),
            vm.uiState.value.updateState
        )

        // Install launch failure -> DownloadError, then retry -> ReadyToInstall
        vm.notifyInstallLaunchFailed()
        assertEquals(
            AppUpdateState.DownloadError(release, AppUpdateErrorReason.UNKNOWN),
            vm.uiState.value.updateState
        )

        shouldFail = true
        vm.startUpdateDownload(canInstallPackages = { true })
        advanceUntilIdle()
        assertEquals(
            AppUpdateState.DownloadError(release, AppUpdateErrorReason.NETWORK),
            vm.uiState.value.updateState
        )

        // Cancel clears cache when not downloading
        vm.cancelUpdateDownload()
        assertEquals(true, cleared)
    }

    private fun createTestViewModel(updateRepository: AppUpdateRepository): SettingsViewModel {
        val prefsFlow = MutableStateFlow(UserPreferences())
        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
            override suspend fun setAppTheme(theme: AppTheme) = Unit
            override suspend fun setScanlineMode(mode: ScanlineMode) = Unit
            override suspend fun setScanlineIntensity(intensity: RetroFilterIntensity) = Unit
            override suspend fun setGpuRetroFiltersEnabled(enabled: Boolean) = Unit
            override suspend fun setHomeRailOrder(orderedKeys: List<String>) = Unit
            override suspend fun setRetroVolumeOsdEnabled(enabled: Boolean) = Unit
            override suspend fun setShowLocalFavoritesOnHome(visible: Boolean) = Unit
            override suspend fun setShowPublicFavoritesOnHome(visible: Boolean) = Unit
            override suspend fun setSplashStyle(style: SplashStyle) = Unit
            override suspend fun setAppLanguage(language: AppLanguage) = Unit
        }
        val fakeFavorites = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = MutableStateFlow(emptyList())
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(username: String, page: Int, rows: Int) =
                Result.success(emptyList<ArchiveMediaSummary>())
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }
        val fakeRss = object : RssChannelRepository {
            override fun observeSavedChannels(): Flow<List<RssChannel>> = MutableStateFlow(emptyList())
            override suspend fun addChannel(title: String?, rawUrlOrCollection: String) =
                Result.failure<RssChannel>(UnsupportedOperationException())
            override suspend fun removeChannel(channelId: Long) = Unit
            override suspend fun fetchChannelItems(channel: RssChannel) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }
        val fakeRemote = object : RemoteControlController {
            override val serverState: StateFlow<RemoteServerState> = MutableStateFlow(RemoteServerState())
            override val commands: SharedFlow<RemoteCommand> = MutableSharedFlow()
            override fun startServer() = Unit
            override fun stopServer() = Unit
            override fun regenerateToken() = Unit
        }
        return SettingsViewModel(fakePrefs, fakeFavorites, fakeRss, fakeRemote, updateRepository, FakeUserListsRepository())
    }
}
