package com.archivestream.tv.ui.screens.search

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRangePreset
import com.archivestream.tv.domain.util.ArchiveLinkParser
import com.archivestream.tv.ui.components.ActiveFiltersStrip
import com.archivestream.tv.ui.components.ArchiveMediaCard
import com.archivestream.tv.ui.components.LoadingScenario
import com.archivestream.tv.ui.components.MediaFiltersPanel
import com.archivestream.tv.ui.components.NostalgicLoadingMessage
import com.archivestream.tv.ui.components.TvVaultTextField
import com.archivestream.tv.ui.components.VaultStateCard
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.screens.player.PlayerQueueHolder
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onOpenDetails: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    pendingRemoteQuery: String? = null,
    onConsumePendingRemoteQuery: () -> Unit = {},
    pendingCreatorFilter: String? = null,
    onConsumePendingCreatorFilter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchFieldFocusRequester = remember { FocusRequester() }
    val filtersButtonFocusRequester = remember { FocusRequester() }
    val filtersPanelFirstFocusRequester = remember { FocusRequester() }
    var initialFocusSet by rememberSaveable { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var restoreFocusToFiltersButton by remember { mutableStateOf(false) }

    BackHandler(enabled = showFilters) {
        showFilters = false
        restoreFocusToFiltersButton = true
    }

    SearchScreenEffects(
        viewModel = viewModel,
        showFilters = showFilters,
        restoreFocusToFiltersButton = restoreFocusToFiltersButton,
        initialFocusSet = initialFocusSet,
        pendingRemoteQuery = pendingRemoteQuery,
        pendingCreatorFilter = pendingCreatorFilter,
        searchFieldFocusRequester = searchFieldFocusRequester,
        filtersButtonFocusRequester = filtersButtonFocusRequester,
        filtersPanelFirstFocusRequester = filtersPanelFirstFocusRequester,
        onClearRestoreFocusFlag = { restoreFocusToFiltersButton = false },
        onConsumePendingRemoteQuery = onConsumePendingRemoteQuery,
        onConsumePendingCreatorFilter = onConsumePendingCreatorFilter,
        onMarkInitialFocusSet = { initialFocusSet = true },
        onOpenCollection = onOpenCollection,
        onOpenDetails = onOpenDetails
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = 24.dp,
                end = TvSpacing.OverscanHorizontal,
                top = TvSpacing.OverscanVertical,
                bottom = 12.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SearchHeaderRow(
            collectionsOnly = uiState.collectionsOnly,
            showFilters = showFilters,
            isFiltersActive = uiState.filters.isActive,
            activeFilterCount = uiState.filters.activeCount,
            filtersButtonFocusRequester = filtersButtonFocusRequester,
            onSelectMediaMode = { viewModel.setCollectionsOnly(false) },
            onSelectCollectionsMode = { viewModel.setCollectionsOnly(true) },
            onToggleFilters = { showFilters = !showFilters }
        )

        SearchQueryInputRow(
            query = uiState.query,
            searchFieldFocusRequester = searchFieldFocusRequester,
            onQueryChanged = viewModel::onQueryChanged,
            onClearQuery = viewModel::clearQuery,
            onSubmit = { viewModel.submitImmediateSearch() }
        )

        AnimatedVisibility(visible = showFilters) {
            MediaFiltersPanel(
                filters = uiState.filters,
                selectedYearPreset = uiState.selectedPreset,
                showCollectionField = true,
                availableFacets = uiState.availableFacets,
                firstControlFocusRequester = filtersPanelFirstFocusRequester,
                onSelectMediaKind = viewModel::selectMediaKind,
                onSelectLanguage = viewModel::selectLanguage,
                onSelectYearPreset = viewModel::selectYearPreset,
                onApplyCustomYearRange = viewModel::applyCustomYearRange,
                onCollectionChanged = viewModel::onCollectionFilterChanged,
                onSubjectChanged = viewModel::onSubjectFilterChanged,
                onCreatorChanged = viewModel::onCreatorFilterChanged,
                onApply = { viewModel.submitImmediateSearch() },
                onClear = viewModel::clearFilters,
                onCollapseAfterApply = {
                    showFilters = false
                    restoreFocusToFiltersButton = true
                }
            )
        }

        if (uiState.filters.isActive) {
            ActiveFiltersStrip(
                filters = uiState.filters,
                selectedYearPreset = uiState.selectedPreset,
                onClearMediaKind = { viewModel.selectMediaKind(null) },
                onClearLanguage = { viewModel.selectLanguage("") },
                onClearYearRange = viewModel::clearYearRange,
                onClearCollection = viewModel::clearCollectionFilter,
                onClearSubject = viewModel::clearSubjectFilter,
                onClearCreator = viewModel::clearCreatorFilter,
                onClearAll = viewModel::clearFilters
            )
        }

        if (uiState.hasSearched && !uiState.isLoading && uiState.results.isNotEmpty()) {
            Text(
                text = stringResource(R.string.search_results_count, uiState.results.size),
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.MistSecondary
            )
        }

        SearchBodyContent(
            uiState = uiState,
            onRetry = { viewModel.submitImmediateSearch() },
            onQuickExplore = viewModel::applyQuickExplore,
            onOpenCollection = onOpenCollection,
            onOpenDetails = onOpenDetails,
            onItemFocused = viewModel::onItemFocused
        )
    }
}

@Composable
private fun SearchScreenEffects(
    viewModel: SearchViewModel,
    showFilters: Boolean,
    restoreFocusToFiltersButton: Boolean,
    initialFocusSet: Boolean,
    pendingRemoteQuery: String?,
    pendingCreatorFilter: String?,
    searchFieldFocusRequester: FocusRequester,
    filtersButtonFocusRequester: FocusRequester,
    filtersPanelFirstFocusRequester: FocusRequester,
    onClearRestoreFocusFlag: () -> Unit,
    onConsumePendingRemoteQuery: () -> Unit,
    onConsumePendingCreatorFilter: () -> Unit,
    onMarkInitialFocusSet: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    LaunchedEffect(showFilters) {
        if (!showFilters) return@LaunchedEffect
        delay(60L)
        runCatching { filtersPanelFirstFocusRequester.requestFocus() }
    }

    LaunchedEffect(restoreFocusToFiltersButton, showFilters) {
        if (!restoreFocusToFiltersButton || showFilters) return@LaunchedEffect
        runCatching { filtersButtonFocusRequester.requestFocus() }
        delay(80L)
        runCatching { filtersButtonFocusRequester.requestFocus() }
        onClearRestoreFocusFlag()
    }

    LaunchedEffect(pendingRemoteQuery) {
        val remoteQ = pendingRemoteQuery?.trim()
        if (remoteQ.isNullOrEmpty()) return@LaunchedEffect
        viewModel.submitImmediateSearch(remoteQ)
        onConsumePendingRemoteQuery()
    }

    LaunchedEffect(pendingCreatorFilter) {
        val creator = pendingCreatorFilter?.trim()
        if (creator.isNullOrEmpty()) return@LaunchedEffect
        viewModel.searchByCreator(creator)
        onConsumePendingCreatorFilter()
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is SearchNavigationEvent.OpenCollection -> onOpenCollection(event.collectionId)
                is SearchNavigationEvent.OpenDetails -> onOpenDetails(event.identifier)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (initialFocusSet) return@LaunchedEffect
        runCatching {
            searchFieldFocusRequester.requestFocus()
            onMarkInitialFocusSet()
        }
    }
}

@Composable
private fun SearchHeaderRow(
    collectionsOnly: Boolean,
    showFilters: Boolean,
    isFiltersActive: Boolean,
    activeFilterCount: Int,
    filtersButtonFocusRequester: FocusRequester,
    onSelectMediaMode: () -> Unit,
    onSelectCollectionsMode: () -> Unit,
    onToggleFilters: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.search_title),
            style = MaterialTheme.typography.headlineLarge,
            color = VaultPalette.HighlightYellowBright
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SearchModeChipButton(
                label = stringResource(R.string.search_mode_media),
                icon = Icons.Rounded.Movie,
                selected = !collectionsOnly,
                onClick = onSelectMediaMode
            )
            SearchModeChipButton(
                label = stringResource(R.string.search_mode_collections),
                icon = Icons.Rounded.FolderOpen,
                selected = collectionsOnly,
                onClick = onSelectCollectionsMode
            )
            SearchModeChipButton(
                label = if (activeFilterCount > 0) {
                    stringResource(R.string.collection_filters_count, activeFilterCount)
                } else {
                    stringResource(R.string.collection_filters)
                },
                icon = Icons.Rounded.FilterList,
                selected = showFilters || isFiltersActive,
                modifier = Modifier.focusRequester(filtersButtonFocusRequester),
                onClick = onToggleFilters
            )
        }
    }
}

@Composable
private fun SearchModeChipButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = vaultButtonShape(),
        colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(TvSpacing.IconCompact))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun SearchQueryInputRow(
    query: String,
    searchFieldFocusRequester: FocusRequester,
    onQueryChanged: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TvVaultTextField(
            value = query,
            onValueChange = onQueryChanged,
            placeholder = stringResource(R.string.search_placeholder),
            onSubmit = onSubmit,
            modifier = Modifier
                .weight(1f)
                .focusRequester(searchFieldFocusRequester)
        )

        if (query.isNotBlank()) {
            Button(
                onClick = onClearQuery,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(contentColor = VaultPalette.MistSecondary),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.search_clear_query), style = MaterialTheme.typography.labelMedium)
            }
        }

        if (ArchiveLinkParser.isArchiveUrl(query)) {
            Button(
                onClick = onSubmit,
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconStandard)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.search_open_link))
            }
        }
    }
}

@Composable
private fun SearchBodyContent(
    uiState: SearchUiState,
    onRetry: () -> Unit,
    onQuickExplore: (String, YearRangePreset?, String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onItemFocused: (Int) -> Unit
) {
    when {
        uiState.isLoading -> SearchLoadingState()
        uiState.errorMessage != null -> SearchErrorState(onRetry = onRetry)
        !uiState.hasSearched -> SearchEmptyQuickExplore(onQuickExplore = onQuickExplore)
        uiState.results.isEmpty() -> SearchNoResultsState(query = uiState.query)
        else -> SearchResultsGrid(
            uiState = uiState,
            onOpenCollection = onOpenCollection,
            onOpenDetails = onOpenDetails,
            onItemFocused = onItemFocused
        )
    }
}

@Composable
private fun SearchLoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NostalgicLoadingMessage(
            scenario = LoadingScenario.SEARCH,
            style = MaterialTheme.typography.titleLarge,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun SearchErrorState(onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        VaultStateCard(
            title = stringResource(R.string.home_offline_title),
            text = stringResource(R.string.home_offline_body),
            actionLabel = stringResource(R.string.action_retry),
            onAction = onRetry
        )
    }
}

@Composable
private fun SearchNoResultsState(query: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.search_no_results, query.trim()),
            style = MaterialTheme.typography.titleLarge,
            color = VaultPalette.MistSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchEmptyQuickExplore(
    onQuickExplore: (query: String, preset: YearRangePreset?, collection: String) -> Unit
) {
    val quickOptions = listOf(
        Triple(R.string.search_quick_saturday_cartoons, "", "saturdaymorningcartoons") to null,
        Triple(R.string.search_quick_dvd_tray, "", "dvdtray") to null,
        Triple(R.string.search_quick_80s, "", "") to YearRangePreset.EIGHTIES,
        Triple(R.string.search_quick_90s, "", "") to YearRangePreset.NINETIES,
        Triple(R.string.search_quick_scifi_horror, "sci-fi horror", "") to null,
        Triple(R.string.search_quick_commercials, "commercials", "") to null
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.search_empty_prompt),
            style = MaterialTheme.typography.bodyLarge,
            color = VaultPalette.MistSecondary
        )
        Text(
            text = stringResource(R.string.search_quick_title),
            style = MaterialTheme.typography.labelLarge,
            color = VaultPalette.HighlightYellowBright
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quickOptions.forEach { (triple, preset) ->
                val (labelRes, q, col) = triple
                Button(
                    onClick = { onQuickExplore(q, preset, col) },
                    shape = vaultButtonShape(),
                    colors = secondaryVaultButtonColors(),
                    scale = compactVaultButtonScale(),
                    contentPadding = compactVaultButtonPadding()
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SearchResultsGrid(
    uiState: SearchUiState,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onItemFocused: (Int) -> Unit
) {
    val defaultQueueTitle = stringResource(R.string.search_results_queue_title)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = TvSpacing.CardWidth),
        modifier = Modifier
            .fillMaxSize()
            .focusRestorer(),
        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = TvSpacing.OverscanVertical,
            start = 4.dp,
            end = 4.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap),
        verticalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
    ) {
        itemsIndexed(
            items = uiState.results,
            key = { _, item -> item.identifier }
        ) { index, item ->
            ArchiveMediaCard(
                item = item,
                onClick = {
                    if (item.mediaKind == MediaKind.COLLECTION || uiState.collectionsOnly) {
                        onOpenCollection(item.identifier)
                    } else {
                        val listTitle = uiState.query.trim().ifBlank { defaultQueueTitle }
                        PlayerQueueHolder.setActiveList(listTitle, uiState.results)
                        onOpenDetails(item.identifier)
                    }
                },
                onFocused = { onItemFocused(index) }
            )
        }
    }
}
