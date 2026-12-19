package com.archivestream.tv.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.ArchiveUserList
import com.archivestream.tv.domain.model.CuratedCollectionSpec
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.model.sortHomeRailsByOrder
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.domain.repository.UserListsRepository
import com.archivestream.tv.domain.util.isPortugueseLocale
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeRailState(
    val railKey: String,
    val title: String,
    val badge: String,
    val isRss: Boolean,
    val isPinnedFavoriteCollection: Boolean = false,
    val isFavoriteItemsRail: Boolean = false,
    val isArchiveListRail: Boolean = false,
    val collectionId: String? = null,
    val archiveList: ArchiveUserList? = null,
    val rssChannel: RssChannel? = null,
    val items: List<ArchiveMediaSummary> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val endReached: Boolean = false,
    val hasError: Boolean = false
)

data class HomeUiState(
    val continueWatching: List<PlaybackHistoryItem> = emptyList(),
    val rails: List<HomeRailState> = emptyList(),
    val focusedItem: ArchiveMediaSummary? = null,
    val isInitialLoading: Boolean = true,
    val isGlobalOffline: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository,
    private val rssChannelRepository: RssChannelRepository,
    private val favoritesRepository: FavoritesRepository,
    private val preferencesRepository: PreferencesRepository,
    private val playbackHistoryRepository: PlaybackHistoryRepository,
    private val userListsRepository: UserListsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var focusDebounceJob: Job? = null
    private var curatedLoadJob: Job? = null
    private var hiddenCollectionIds: Set<String> = emptySet()
    private var homeRailOrder: List<String> = emptyList()
    private var savedRssChannels: List<RssChannel> = emptyList()
    private var pinnedCollections: List<FavoriteCollection> = emptyList()
    private var publicFavoritesUsername: String = ""
    private var showPublicFavoritesOnHome: Boolean = true
    private var archiveListsJob: Job? = null
    private var archiveListsUsername: String = ""
    private var hiddenArchiveListKeys: Set<String> = emptySet()

    init {
        observeContinueWatching()
        observeHomeRailOrder()
        observeHiddenCollections()
        observeLocalFavoritesRail()
        observePublicFavoritesRail()
        observePinnedFavoriteCollections()
        observeArchiveListRails()
        observeRssChannels()
    }

    private fun observeHomeRailOrder() {
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { it.homeRailOrder }
                .distinctUntilChanged()
                .collectLatest { order ->
                    homeRailOrder = order
                    _uiState.update { state ->
                        state.copy(
                            rails = sortHomeRailsByOrder(state.rails, order) { it.railKey }
                        )
                    }
                }
        }
    }

    private fun observeContinueWatching() {
        viewModelScope.launch {
            playbackHistoryRepository.observeContinueWatching().collectLatest { items ->
                _uiState.update { state ->
                    val continueLabel = if (isPortugueseLocale()) "CONTINUAR" else "RESUME"
                    val firstResumeSummary = items.firstOrNull()?.toSummary(continueLabel)
                    state.copy(
                        continueWatching = items,
                        focusedItem = state.focusedItem ?: firstResumeSummary
                    )
                }
            }
        }
    }

    fun onContinueItemFocused(item: PlaybackHistoryItem) {
        val continueLabel = if (isPortugueseLocale()) "CONTINUAR" else "RESUME"
        val summary = item.toSummary(continueLabel)
        if (_uiState.value.focusedItem == null) {
            _uiState.update { it.copy(focusedItem = summary) }
        } else {
            focusDebounceJob?.cancel()
            focusDebounceJob = viewModelScope.launch {
                delay(120L)
                _uiState.update { it.copy(focusedItem = summary) }
            }
        }
    }

    fun retryAll() {
        loadCuratedRails()
        refreshPinnedCollectionRails(pinnedCollections)
        refreshRssRails(savedRssChannels)
        if (showPublicFavoritesOnHome && publicFavoritesUsername.isNotBlank()) {
            loadPublicFavoritesRail(publicFavoritesUsername)
        }
        loadArchiveListRails(archiveListsUsername, hiddenArchiveListKeys)
    }

    fun retryRail(railKey: String) {
        val target = _uiState.value.rails.firstOrNull { it.railKey == railKey } ?: return
        _uiState.update { state ->
            state.copy(
                rails = state.rails.map {
                    if (it.railKey == railKey) it.copy(isLoading = true, hasError = false) else it
                }
            )
        }
        viewModelScope.launch {
            if (target.archiveList != null) {
                val res = userListsRepository.getListItems(target.archiveList, page = 1, rows = PAGE_SIZE)
                applyArchiveListPage(railKey, target.archiveList, page = 1, result = res)
            } else if (railKey == RAIL_KEY_PUBLIC_FAVORITES && publicFavoritesUsername.isNotBlank()) {
                val res = favoritesRepository.getPublicUserFavorites(publicFavoritesUsername)
                updateSingleRail(railKey, res, page = 1, isRss = true)
            } else if (target.isRss && target.rssChannel != null) {
                val res = rssChannelRepository.fetchChannelItems(target.rssChannel)
                updateSingleRail(railKey, res, page = 1, isRss = true)
            } else if (target.collectionId != null) {
                val res = catalogRepository.getCollectionItems(
                    collectionId = target.collectionId,
                    displayLabel = target.title,
                    page = 1,
                    rows = PAGE_SIZE
                )
                updateSingleRail(railKey, res, page = 1, isRss = false)
            }
        }
    }

    fun onCardFocused(item: ArchiveMediaSummary, railKey: String, indexInRail: Int) {
        if (_uiState.value.focusedItem == null) {
            _uiState.update { it.copy(focusedItem = item) }
        } else {
            focusDebounceJob?.cancel()
            focusDebounceJob = viewModelScope.launch {
                delay(120L)
                _uiState.update { it.copy(focusedItem = item) }
            }
        }

        val rail = _uiState.value.rails.firstOrNull { it.railKey == railKey } ?: return
        if (!rail.isRss &&
            !rail.isLoading &&
            !rail.isLoadingMore &&
            !rail.endReached &&
            indexInRail >= rail.items.size - 4
        ) {
            loadNextPage(rail)
        }
    }

    private fun observeHiddenCollections() {
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { it.hiddenHomeCollectionIds }
                .distinctUntilChanged()
                .collectLatest { hidden ->
                    hiddenCollectionIds = hidden
                    loadCuratedRails()
                }
        }
    }

    private fun observeLocalFavoritesRail() {
        viewModelScope.launch {
            combine(
                favoritesRepository.observeLocalFavorites(),
                preferencesRepository.userPreferences
                    .map { it.showLocalFavoritesOnHome }
                    .distinctUntilChanged()
            ) { items, visible -> items to visible }
                .collectLatest { (items, visible) ->
                    _uiState.update { state ->
                        val others = state.rails.filterNot { it.railKey == RAIL_KEY_LOCAL_FAVORITES }
                        val updated = if (visible && items.isNotEmpty()) {
                            others + HomeRailState(
                                railKey = RAIL_KEY_LOCAL_FAVORITES,
                                title = "My Favorites",
                                badge = "FAVORITES",
                                isRss = false,
                                isFavoriteItemsRail = true,
                                items = items,
                                isLoading = false,
                                endReached = true
                            )
                        } else {
                            others
                        }
                        state.copy(
                            rails = sortHomeRailsByOrder(updated, homeRailOrder) { it.railKey },
                            focusedItem = state.focusedItem ?: items.firstOrNull()
                        )
                    }
                }
        }
    }

    private fun observePublicFavoritesRail() {
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { it.iaUsername to it.showPublicFavoritesOnHome }
                .distinctUntilChanged()
                .collectLatest { (username, visible) ->
                    publicFavoritesUsername = username
                    showPublicFavoritesOnHome = visible
                    if (!visible || username.isBlank()) {
                        _uiState.update { state ->
                            state.copy(rails = state.rails.filterNot { it.railKey == RAIL_KEY_PUBLIC_FAVORITES })
                        }
                    } else {
                        loadPublicFavoritesRail(username)
                    }
                }
        }
    }

    private fun loadPublicFavoritesRail(username: String) {
        val placeholder = HomeRailState(
            railKey = RAIL_KEY_PUBLIC_FAVORITES,
            title = "Favorites of @$username",
            badge = "IA · FAV",
            isRss = false,
            isFavoriteItemsRail = true,
            isLoading = true
        )
        _uiState.update { state ->
            val others = state.rails.filterNot { it.railKey == RAIL_KEY_PUBLIC_FAVORITES }
            state.copy(
                rails = sortHomeRailsByOrder(others + placeholder, homeRailOrder) { it.railKey }
            )
        }
        viewModelScope.launch {
            val res = favoritesRepository.getPublicUserFavorites(username)
            val items = res.getOrNull().orEmpty()
            if (res.isSuccess && items.isEmpty()) {
                _uiState.update { state ->
                    state.copy(rails = state.rails.filterNot { it.railKey == RAIL_KEY_PUBLIC_FAVORITES })
                }
            } else {
                updateSingleRail(RAIL_KEY_PUBLIC_FAVORITES, res, page = 1, isRss = true)
            }
        }
    }

    private fun observePinnedFavoriteCollections() {
        viewModelScope.launch {
            favoritesRepository.observeHomePinnedCollections().collectLatest { pinned ->
                pinnedCollections = pinned
                refreshPinnedCollectionRails(pinned)
            }
        }
    }

    private fun loadCuratedRails() {
        curatedLoadJob?.cancel()
        val visibleSpecs = CURATED_SPECS.filterNot { it.collectionId in hiddenCollectionIds }
        val initialCurated = visibleSpecs.map { spec ->
            HomeRailState(
                railKey = "curated_${spec.collectionId}",
                title = spec.defaultTitle,
                badge = spec.codeBadge,
                isRss = false,
                collectionId = spec.collectionId,
                isLoading = true
            )
        }

        _uiState.update { prev ->
            val existingFavorites = prev.rails.filter { it.isFavoriteItemsRail }
            val existingPinned = prev.rails.filter { it.isPinnedFavoriteCollection }
            val existingLists = prev.rails.filter { it.isArchiveListRail }
            val existingRss = prev.rails.filter { it.isRss }
            prev.copy(
                rails = sortHomeRailsByOrder(
                    initialCurated + existingFavorites + existingPinned + existingLists + existingRss,
                    homeRailOrder
                ) { it.railKey },
                isInitialLoading = visibleSpecs.isNotEmpty(),
                isGlobalOffline = false
            )
        }

        if (visibleSpecs.isEmpty()) {
            return
        }

        curatedLoadJob = viewModelScope.launch {
            coroutineScope {
                visibleSpecs.forEach { spec ->
                    launch {
                        val result = catalogRepository.getCollectionItems(
                            collectionId = spec.collectionId,
                            displayLabel = spec.defaultTitle,
                            page = 1,
                            rows = PAGE_SIZE
                        )
                        val items = result.getOrNull().orEmpty()
                        val targetKey = "curated_${spec.collectionId}"
                        _uiState.update { prev ->
                            val updatedRails = prev.rails.map { rail ->
                                if (rail.railKey != targetKey) {
                                    rail
                                } else {
                                    rail.copy(
                                        items = items,
                                        isLoading = false,
                                        currentPage = 1,
                                        endReached = items.size < PAGE_SIZE,
                                        hasError = result.isFailure
                                    )
                                }
                            }
                            prev.copy(
                                rails = updatedRails,
                                focusedItem = prev.focusedItem ?: items.firstOrNull(),
                                isGlobalOffline = false
                            )
                        }
                    }
                }
            }

            _uiState.update { prev ->
                val anyHasItems = prev.rails.any { it.items.isNotEmpty() }
                val anyStillLoading = prev.rails.any { it.isLoading }
                prev.copy(
                    isInitialLoading = false,
                    isGlobalOffline = !anyHasItems && !anyStillLoading
                )
            }
        }
    }

    private fun refreshPinnedCollectionRails(pinned: List<FavoriteCollection>) {
        val placeholders = pinned.map { fav ->
            val key = "favcol_${fav.collectionId}"
            val existing = _uiState.value.rails.firstOrNull { it.railKey == key }
            existing ?: HomeRailState(
                railKey = key,
                title = fav.title,
                badge = "FAV · COL",
                isRss = false,
                isPinnedFavoriteCollection = true,
                collectionId = fav.collectionId,
                isLoading = true
            )
        }

        _uiState.update { state ->
            val curated = state.rails.filter { it.isCuratedRail() }
            val favorites = state.rails.filter { it.isFavoriteItemsRail }
            val lists = state.rails.filter { it.isArchiveListRail }
            val rss = state.rails.filter { it.isRss }
            state.copy(
                rails = sortHomeRailsByOrder(curated + favorites + placeholders + lists + rss, homeRailOrder) { it.railKey }
            )
        }

        pinned.forEach { fav ->
            val key = "favcol_${fav.collectionId}"
            val current = _uiState.value.rails.firstOrNull { it.railKey == key }
            if (current == null || (current.items.isEmpty() && current.isLoading)) {
                viewModelScope.launch {
                    val res = catalogRepository.getCollectionItems(
                        collectionId = fav.collectionId,
                        displayLabel = fav.title,
                        page = 1,
                        rows = PAGE_SIZE
                    )
                    updateSingleRail(key, res, page = 1, isRss = false)
                }
            }
        }
    }

    private fun observeArchiveListRails() {
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { prefs ->
                    prefs.iaUsername to prefs.hiddenHomeCollectionIds
                        .filter { it.startsWith(ArchiveUserList.HOME_RAIL_KEY_PREFIX) }
                        .toSet()
                }
                .distinctUntilChanged()
                .collectLatest { (username, hiddenKeys) ->
                    archiveListsUsername = username
                    hiddenArchiveListKeys = hiddenKeys
                    loadArchiveListRails(username, hiddenKeys)
                }
        }
    }

    private fun loadArchiveListRails(username: String, hiddenKeys: Set<String>) {
        archiveListsJob?.cancel()
        if (username.isBlank()) {
            replaceArchiveListRails(emptyList())
            return
        }
        archiveListsJob = viewModelScope.launch {
            val result = userListsRepository.fetchPublicLists(username)
            // Keep the rails already on screen when archive.org is unreachable.
            val lists = result.getOrNull() ?: return@launch
            val visible = lists.filterNot { it.homeRailKey in hiddenKeys }
            replaceArchiveListRails(visible.map { it.toPlaceholderRail() })
            visible.forEach { list ->
                launch {
                    val res = userListsRepository.getListItems(list, page = 1, rows = PAGE_SIZE)
                    applyArchiveListPage(list.homeRailKey, list, page = 1, result = res)
                }
            }
        }
    }

    private fun replaceArchiveListRails(listRails: List<HomeRailState>) {
        _uiState.update { state ->
            val others = state.rails.filterNot { it.isArchiveListRail }
            state.copy(rails = sortHomeRailsByOrder(others + listRails, homeRailOrder) { it.railKey })
        }
    }

    private fun loadNextArchiveListPage(rail: HomeRailState, list: ArchiveUserList) {
        val nextPage = rail.currentPage + 1
        markRailLoadingMore(rail.railKey)
        viewModelScope.launch {
            val res = userListsRepository.getListItems(list, page = nextPage, rows = PAGE_SIZE)
            applyArchiveListPage(rail.railKey, list, page = nextPage, result = res)
        }
    }

    /**
     * Applies one page of a list rail. Items that are gone from archive.org or not playable are
     * dropped by the repository, so the end is reached when the list's identifiers run out, not
     * when a page comes back short.
     */
    private fun applyArchiveListPage(
        railKey: String,
        list: ArchiveUserList,
        page: Int,
        result: Result<List<ArchiveMediaSummary>>
    ) {
        val added = result.getOrNull().orEmpty()
        val isLastPage = page * PAGE_SIZE >= list.identifiers.size
        _uiState.update { state ->
            state.copy(
                rails = state.rails.map { rail ->
                    if (rail.railKey != railKey) rail else rail.withArchiveListPage(page, added, result.isSuccess, isLastPage)
                },
                focusedItem = state.focusedItem ?: added.firstOrNull()
            )
        }
    }

    private fun HomeRailState.withArchiveListPage(
        page: Int,
        added: List<ArchiveMediaSummary>,
        succeeded: Boolean,
        isLastPage: Boolean
    ): HomeRailState {
        val baseItems = if (page == 1) emptyList() else items
        return copy(
            items = (baseItems + added).distinctBy { it.identifier },
            isLoading = false,
            isLoadingMore = false,
            currentPage = if (succeeded) page else currentPage,
            endReached = succeeded && isLastPage,
            hasError = !succeeded && page == 1
        )
    }

    private fun ArchiveUserList.toPlaceholderRail(): HomeRailState {
        val existing = _uiState.value.rails.firstOrNull { it.railKey == homeRailKey }
        return existing?.copy(title = name, archiveList = this) ?: HomeRailState(
            railKey = homeRailKey,
            title = name,
            badge = "IA · LIST",
            isRss = false,
            isArchiveListRail = true,
            archiveList = this,
            isLoading = true
        )
    }

    private fun HomeRailState.isCuratedRail(): Boolean =
        !isRss && !isPinnedFavoriteCollection && !isFavoriteItemsRail && !isArchiveListRail

    private fun observeRssChannels() {
        viewModelScope.launch {
            rssChannelRepository.observeSavedChannels().collectLatest { channels ->
                savedRssChannels = channels
                refreshRssRails(channels)
            }
        }
    }

    private fun refreshRssRails(channels: List<RssChannel>) {
        if (channels.isEmpty()) {
            _uiState.update { state ->
                state.copy(rails = state.rails.filterNot { it.isRss })
            }
            return
        }

        val placeholders = channels.map { channel ->
            val existing = _uiState.value.rails.firstOrNull { it.railKey == "rss_${channel.id}" }
            existing ?: HomeRailState(
                railKey = "rss_${channel.id}",
                title = channel.title,
                badge = "RSS",
                isRss = true,
                rssChannel = channel,
                isLoading = true
            )
        }

        _uiState.update { state ->
            state.copy(
                rails = sortHomeRailsByOrder(state.rails.filterNot { it.isRss } + placeholders, homeRailOrder) { it.railKey }
            )
        }

        channels.forEach { channel ->
            val key = "rss_${channel.id}"
            val current = _uiState.value.rails.firstOrNull { it.railKey == key }
            if (current == null || (current.items.isEmpty() && current.isLoading)) {
                viewModelScope.launch {
                    val res = rssChannelRepository.fetchChannelItems(channel)
                    updateSingleRail(key, res, page = 1, isRss = true)
                }
            }
        }
    }

    private fun loadNextPage(rail: HomeRailState) {
        if (rail.archiveList != null) {
            loadNextArchiveListPage(rail, rail.archiveList)
            return
        }
        val collectionId = rail.collectionId ?: return
        val nextPage = rail.currentPage + 1
        markRailLoadingMore(rail.railKey)

        viewModelScope.launch {
            val result = catalogRepository.getCollectionItems(
                collectionId = collectionId,
                displayLabel = rail.title,
                page = nextPage,
                rows = PAGE_SIZE
            )
            appendRailPageResult(rail.railKey, nextPage, result)
        }
    }

    private fun markRailLoadingMore(railKey: String) {
        _uiState.update { state ->
            state.copy(
                rails = state.rails.map {
                    if (it.railKey == railKey) it.copy(isLoadingMore = true) else it
                }
            )
        }
    }

    private fun appendRailPageResult(
        railKey: String,
        nextPage: Int,
        result: Result<List<ArchiveMediaSummary>>
    ) {
        _uiState.update { state ->
            state.copy(
                rails = state.rails.map { current ->
                    mergeRailPage(current, railKey, nextPage, result)
                }
            )
        }
    }

    private fun mergeRailPage(
        current: HomeRailState,
        railKey: String,
        nextPage: Int,
        result: Result<List<ArchiveMediaSummary>>
    ): HomeRailState {
        if (current.railKey != railKey) return current
        val added = result.getOrNull().orEmpty()
        val merged = (current.items + added).distinctBy { it.identifier }
        return current.copy(
            items = merged,
            currentPage = if (result.isSuccess) nextPage else current.currentPage,
            isLoadingMore = false,
            endReached = result.isSuccess && added.size < PAGE_SIZE
        )
    }

    private fun updateSingleRail(
        railKey: String,
        result: Result<List<ArchiveMediaSummary>>,
        page: Int,
        isRss: Boolean
    ) {
        _uiState.update { state ->
            val items = result.getOrNull().orEmpty()
            val updatedRails = state.rails.map { rail ->
                if (rail.railKey != railKey) {
                    rail
                } else {
                    rail.copy(
                        items = items,
                        isLoading = false,
                        currentPage = page,
                        endReached = isRss || items.size < PAGE_SIZE,
                        hasError = result.isFailure
                    )
                }
            }
            state.copy(
                rails = updatedRails,
                focusedItem = state.focusedItem ?: items.firstOrNull(),
                isGlobalOffline = false
            )
        }
    }

    companion object {
        private const val PAGE_SIZE = 20
        const val RAIL_KEY_LOCAL_FAVORITES = "favorites_local"
        const val RAIL_KEY_PUBLIC_FAVORITES = "favorites_ia"

        val CURATED_SPECS = listOf(
            CuratedCollectionSpec(
                collectionId = "vhsvault",
                codeBadge = "VHS VAULT",
                defaultTitle = "The VHS Vault"
            ),
            CuratedCollectionSpec(
                collectionId = "dvdtray",
                codeBadge = "DVD TRAY",
                defaultTitle = "The DVD Tray"
            ),
            CuratedCollectionSpec(
                collectionId = "musictelevision",
                codeBadge = "MUSIC TV",
                defaultTitle = "It Was Once Music Television"
            ),
            CuratedCollectionSpec(
                collectionId = "anime",
                codeBadge = "ANIME",
                defaultTitle = "Anime"
            ),
            CuratedCollectionSpec(
                collectionId = "saturdaymorningcartoons",
                codeBadge = "SAT · TOONS",
                defaultTitle = "Saturday Morning Cartoons"
            ),
            CuratedCollectionSpec(
                collectionId = "classic_tv_1990s",
                codeBadge = "TV · 90s",
                defaultTitle = "Classic TV — 1990s"
            ),
            CuratedCollectionSpec(
                collectionId = "classic_tv_1980s",
                codeBadge = "TV · 80s",
                defaultTitle = "Classic TV — 1980s"
            ),
            CuratedCollectionSpec(
                collectionId = "vhskids",
                codeBadge = "VHS · KIDS",
                defaultTitle = "VHS Cartoons & Kids"
            ),
            CuratedCollectionSpec(
                collectionId = "anime_miscellaneous",
                codeBadge = "ANIME · MISC",
                defaultTitle = "Anime Miscellaneous"
            ),
            CuratedCollectionSpec(
                collectionId = "vhsmovies",
                codeBadge = "VHS · MOVIES",
                defaultTitle = "VHS Movies"
            ),
            CuratedCollectionSpec(
                collectionId = "musicvideobin",
                codeBadge = "MUSIC VIDEOS",
                defaultTitle = "Music Video Bin"
            ),
            CuratedCollectionSpec(
                collectionId = "additional_collections_video",
                codeBadge = "VIDEO",
                defaultTitle = "Additional Collections (Video)"
            ),
            CuratedCollectionSpec(
                collectionId = "classic_cartoons",
                codeBadge = "CARTOONS",
                defaultTitle = "Classic Cartoons"
            ),
            CuratedCollectionSpec(
                collectionId = "etree",
                codeBadge = "LIVE AUDIO",
                defaultTitle = "Live Music Archive (Audio)"
            )
        )
    }
}
