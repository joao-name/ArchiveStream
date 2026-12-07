package com.archivestream.tv.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.data.remote.control.RemoteControlController
import com.archivestream.tv.data.remote.control.RemoteServerState
import com.archivestream.tv.data.repository.GitHubRateLimitException
import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppTheme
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
import com.archivestream.tv.ui.screens.home.HomeViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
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
            val rss = rssChannels.map { channel ->
                OrderedHomeRailOption(
                    railKey = "rss_${channel.id}",
                    title = channel.title,
                    sourceBadge = "RSS"
                )
            }
            return sortHomeRailsByOrder(curated + favoriteItems + pinned + rss, preferences.homeRailOrder) { it.railKey }
        }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val favoritesRepository: FavoritesRepository,
    private val rssChannelRepository: RssChannelRepository,
    private val remoteControlController: RemoteControlController,
    private val appUpdateRepository: AppUpdateRepository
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

    fun checkForUpdates(currentVersion: String = BuildConfig.VERSION_NAME) {
        if (_uiState.value.updateState is AppUpdateState.Checking) return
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
