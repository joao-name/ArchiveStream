package com.archivestream.tv.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.data.remote.control.RemoteControlController
import com.archivestream.tv.data.remote.control.RemoteServerState
import com.archivestream.tv.data.repository.GitHubRateLimitException
import com.archivestream.tv.domain.model.ApkDownloadEvent
import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppReleaseInfo
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.ArchiveUserList
import com.archivestream.tv.domain.model.AppUpdateErrorReason
import com.archivestream.tv.domain.model.AppUpdateState
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.model.isNewerSemanticVersion
import com.archivestream.tv.domain.model.sortHomeRailsByOrder
import com.archivestream.tv.domain.repository.AppUpdateRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.domain.repository.UserListsRepository
import com.archivestream.tv.ui.screens.home.HomeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderedHomeRailOption(
    val railKey: String,
    val title: String,
    val sourceBadge: String
)

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val favoriteCollections: List<FavoriteCollection> = emptyList(),
    val rssChannels: List<RssChannel> = emptyList(),
    val archiveLists: List<ArchiveUserList> = emptyList(),
    val remoteServerState: RemoteServerState = RemoteServerState(),
    val updateState: AppUpdateState = AppUpdateState.Idle,
    val usernameDraft: String = "",
    val initializedDraft: Boolean = false
) {
    val orderedHomeRails: List<OrderedHomeRailOption>
        get() {
            val curated = HomeViewModel.CURATED_SPECS
                .filterNot { it.collectionId in preferences.hiddenHomeCollectionIds }
                .map { spec ->
                    OrderedHomeRailOption(
                        railKey = "curated_${spec.collectionId}",
                        title = spec.defaultTitle,
                        sourceBadge = spec.codeBadge
                    )
                }
            val favoriteItems = buildList {
                if (preferences.showLocalFavoritesOnHome) {
                    add(
                        OrderedHomeRailOption(
                            railKey = HomeViewModel.RAIL_KEY_LOCAL_FAVORITES,
                            title = "My Favorites",
                            sourceBadge = "FAVORITES"
                        )
                    )
                }
                if (preferences.showPublicFavoritesOnHome && preferences.iaUsername.isNotBlank()) {
                    add(
                        OrderedHomeRailOption(
                            railKey = HomeViewModel.RAIL_KEY_PUBLIC_FAVORITES,
                            title = "Favorites of @${preferences.iaUsername}",
                            sourceBadge = "IA · FAV"
                        )
                    )
                }
            }
            val pinned = favoriteCollections
                .filter { it.showOnHome }
                .map { fav ->
                    OrderedHomeRailOption(
                        railKey = "favcol_${fav.collectionId}",
                        title = fav.title,
                        sourceBadge = "FAV · COL"
                    )
                }
            val lists = archiveLists
                .filterNot { it.homeRailKey in preferences.hiddenHomeCollectionIds }
                .map { list ->
                    OrderedHomeRailOption(
                        railKey = list.homeRailKey,
                        title = list.name,
                        sourceBadge = "IA · LIST"
                    )
                }
            val rss = rssChannels.map { channel ->
                OrderedHomeRailOption(
                    railKey = "rss_${channel.id}",
                    title = channel.title,
                    sourceBadge = "RSS"
                )
            }
            return sortHomeRailsByOrder(curated + favoriteItems + pinned + lists + rss, preferences.homeRailOrder) { it.railKey }
        }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val favoritesRepository: FavoritesRepository,
    private val rssChannelRepository: RssChannelRepository,
    private val remoteControlController: RemoteControlController,
    private val appUpdateRepository: AppUpdateRepository,
    private val userListsRepository: UserListsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userPreferences.collectLatest { prefs ->
                _uiState.update { prev ->
                    prev.copy(
                        preferences = prefs,
                        usernameDraft = if (!prev.initializedDraft) prefs.iaUsername else prev.usernameDraft,
                        initializedDraft = true
                    )
                }
            }
        }
        viewModelScope.launch {
            userListsRepository.cachedLists.collectLatest { lists ->
                _uiState.update { it.copy(archiveLists = lists) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { it.iaUsername }
                .distinctUntilChanged()
                .collectLatest { username -> userListsRepository.fetchPublicLists(username) }
        }
        viewModelScope.launch {
            favoritesRepository.observeFavoriteCollections().collectLatest { collections ->
                _uiState.update { it.copy(favoriteCollections = collections) }
            }
        }
        viewModelScope.launch {
            rssChannelRepository.observeSavedChannels().collectLatest { channels ->
                _uiState.update { it.copy(rssChannels = channels) }
            }
        }
        viewModelScope.launch {
            remoteControlController.serverState.collectLatest { remoteState ->
                _uiState.update { it.copy(remoteServerState = remoteState) }
            }
        }
    }

    fun startRemoteControl() {
        remoteControlController.startServer()
    }

    fun stopRemoteControl() {
        remoteControlController.stopServer()
    }

    fun regenerateRemoteToken() {
        remoteControlController.regenerateToken()
    }

    private var downloadJob: Job? = null
    private var lastCheckedVersion: String = BuildConfig.VERSION_NAME

    fun checkForUpdates(currentVersion: String = BuildConfig.VERSION_NAME) {
        if (_uiState.value.updateState is AppUpdateState.Checking) return
        lastCheckedVersion = currentVersion
        downloadJob?.cancel()
        _uiState.update { it.copy(updateState = AppUpdateState.Checking) }
        viewModelScope.launch {
            val result = appUpdateRepository.fetchLatestRelease()
            val nextState = result.fold(
                onSuccess = { release ->
                    when {
                        release == null -> AppUpdateState.NoReleasePublished(currentVersion)
                        isNewerSemanticVersion(currentVersion, release.versionName) ->
                            AppUpdateState.UpdateAvailable(currentVersion, release)
                        else -> AppUpdateState.UpToDate(currentVersion)
                    }
                },
                onFailure = { err ->
                    val reason = when (err) {
                        is GitHubRateLimitException -> AppUpdateErrorReason.RATE_LIMITED
                        is IOException -> AppUpdateErrorReason.NETWORK
                        else -> AppUpdateErrorReason.UNKNOWN
                    }
                    AppUpdateState.Error(reason)
                }
            )
            _uiState.update { it.copy(updateState = nextState) }
        }
    }

    fun startUpdateDownload(canInstallPackages: () -> Boolean = { true }) {
        val release = currentDownloadableRelease() ?: return
        downloadJob?.cancel()
        _uiState.update {
            it.copy(
                updateState = AppUpdateState.Downloading(
                    latest = release,
                    bytesDownloaded = 0L,
                    totalBytes = release.apkSizeBytes ?: -1L
                )
            )
        }
        downloadJob = viewModelScope.launch {
            appUpdateRepository.downloadReleaseApk(release).collect { event ->
                val nextState = mapDownloadEventToState(release, event, canInstallPackages)
                _uiState.update { it.copy(updateState = nextState) }
            }
        }
    }

    fun cancelUpdateDownload() {
        downloadJob?.cancel()
        downloadJob = null
        appUpdateRepository.clearCachedUpdates()
        val current = _uiState.value.updateState
        if (current is AppUpdateState.Downloading) {
            _uiState.update {
                it.copy(updateState = AppUpdateState.UpdateAvailable(lastCheckedVersion, current.latest))
            }
        }
    }

    fun onInstallPermissionResult(granted: Boolean) {
        val current = _uiState.value.updateState
        if (current is AppUpdateState.PermissionRequired && granted) {
            _uiState.update {
                it.copy(updateState = AppUpdateState.ReadyToInstall(current.latest, current.apkPath))
            }
        }
    }

    fun requireInstallPermission() {
        val current = _uiState.value.updateState
        if (current is AppUpdateState.ReadyToInstall) {
            _uiState.update {
                it.copy(updateState = AppUpdateState.PermissionRequired(current.latest, current.apkPath))
            }
        }
    }

    fun notifyInstallLaunchFailed() {
        val release = when (val current = _uiState.value.updateState) {
            is AppUpdateState.ReadyToInstall -> current.latest
            is AppUpdateState.PermissionRequired -> current.latest
            else -> return
        }
        _uiState.update {
            it.copy(updateState = AppUpdateState.DownloadError(release, AppUpdateErrorReason.UNKNOWN))
        }
    }

    private fun currentDownloadableRelease(): AppReleaseInfo? = when (val state = _uiState.value.updateState) {
        is AppUpdateState.UpdateAvailable -> state.latest
        is AppUpdateState.DownloadError -> state.latest
        else -> null
    }

    private fun mapDownloadEventToState(
        release: AppReleaseInfo,
        event: ApkDownloadEvent,
        canInstallPackages: () -> Boolean
    ): AppUpdateState = when (event) {
        is ApkDownloadEvent.Progress -> AppUpdateState.Downloading(
            latest = release,
            bytesDownloaded = event.bytesDownloaded,
            totalBytes = event.totalBytes
        )
        is ApkDownloadEvent.Completed -> if (canInstallPackages()) {
            AppUpdateState.ReadyToInstall(release, event.apkPath)
        } else {
            AppUpdateState.PermissionRequired(release, event.apkPath)
        }
        is ApkDownloadEvent.Failed -> AppUpdateState.DownloadError(release, event.reason)
    }

    fun onUsernameDraftChanged(value: String) {
        _uiState.update { it.copy(usernameDraft = value) }
    }

    fun saveUsername() {
        val draft = _uiState.value.usernameDraft
        viewModelScope.launch {
            preferencesRepository.setIaUsername(draft)
        }
    }

    fun clearUsername() {
        _uiState.update { it.copy(usernameDraft = "") }
        viewModelScope.launch {
            preferencesRepository.setIaUsername("")
        }
    }

    fun selectAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguage(language)
        }
    }

    fun selectTheme(theme: AppTheme) {
        viewModelScope.launch {
            preferencesRepository.setAppTheme(theme)
        }
    }

    fun selectScanlineMode(mode: ScanlineMode) {
        viewModelScope.launch {
            preferencesRepository.setScanlineMode(mode)
        }
    }

    fun selectScanlineIntensity(intensity: RetroFilterIntensity) {
        viewModelScope.launch {
            preferencesRepository.setScanlineIntensity(intensity)
        }
    }

    fun setGpuRetroFiltersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGpuRetroFiltersEnabled(enabled)
        }
    }

    fun setRetroVolumeOsdEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setRetroVolumeOsdEnabled(enabled)
        }
    }

    fun setAutoPlayNextEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoPlayNextEnabled(enabled)
        }
    }

    fun setPlayerClockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setPlayerClockEnabled(enabled)
        }
    }

    fun selectSplashStyle(style: SplashStyle) {
        viewModelScope.launch {
            preferencesRepository.setSplashStyle(style)
        }
    }

    fun toggleArchiveListOnHome(list: ArchiveUserList) {
        toggleCuratedHomeCollection(list.homeRailKey)
    }

    fun toggleCuratedHomeCollection(collectionId: String) {
        val currentlyHidden = collectionId in _uiState.value.preferences.hiddenHomeCollectionIds
        viewModelScope.launch {
            preferencesRepository.setHomeCollectionVisible(collectionId, visible = currentlyHidden)
        }
    }

    fun toggleLocalFavoritesOnHome() {
        val next = !_uiState.value.preferences.showLocalFavoritesOnHome
        viewModelScope.launch {
            preferencesRepository.setShowLocalFavoritesOnHome(next)
        }
    }

    fun togglePublicFavoritesOnHome() {
        val next = !_uiState.value.preferences.showPublicFavoritesOnHome
        viewModelScope.launch {
            preferencesRepository.setShowPublicFavoritesOnHome(next)
        }
    }

    fun toggleFavoriteCollectionOnHome(collection: FavoriteCollection) {
        viewModelScope.launch {
            favoritesRepository.setCollectionShowOnHome(
                collectionId = collection.collectionId,
                showOnHome = !collection.showOnHome
            )
        }
    }

    fun moveHomeRailUp(railKey: String) {
        moveHomeRailBy(railKey, delta = -1)
    }

    fun moveHomeRailDown(railKey: String) {
        moveHomeRailBy(railKey, delta = 1)
    }

    fun resetHomeRailOrder() {
        viewModelScope.launch {
            preferencesRepository.setHomeRailOrder(emptyList())
        }
    }

    private fun moveHomeRailBy(railKey: String, delta: Int) {
        val currentKeys = _uiState.value.orderedHomeRails.map { it.railKey }.toMutableList()
        val index = currentKeys.indexOf(railKey)
        if (index < 0) return
        val targetIndex = (index + delta).coerceIn(0, currentKeys.lastIndex)
        if (targetIndex == index) return
        val moved = currentKeys.removeAt(index)
        currentKeys.add(targetIndex, moved)
        viewModelScope.launch {
            preferencesRepository.setHomeRailOrder(currentKeys)
        }
    }
}
