package com.archivestream.tv.ui.screens.collection

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.ui.components.ActiveFiltersStrip
import com.archivestream.tv.ui.components.ArchiveMediaCard
import com.archivestream.tv.ui.components.LoadingScenario
import com.archivestream.tv.ui.components.MediaFiltersPanel
import com.archivestream.tv.ui.components.NostalgicLoadingMessage
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.TvVaultTextField
import com.archivestream.tv.ui.components.TypographicVaultCover
import com.archivestream.tv.ui.components.VaultKeycap
import com.archivestream.tv.ui.components.VaultListRow
import com.archivestream.tv.ui.components.VaultStateCard
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.screens.player.PlayerQueueHolder
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelPanel
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun CollectionScreen(
    viewModel: CollectionViewModel,
    onBack: () -> Unit,
    onOpenSubCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onPlayPlaylist: (List<String>, Int) -> Unit,
    onPlayDirect: (String) -> Unit = onOpenDetails,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }
    var restoreFocusToFiltersButton by remember { mutableStateOf(false) }
    val filtersButtonFocusRequester = remember { FocusRequester() }
    val filtersPanelFirstFocusRequester = remember { FocusRequester() }
    val activeFiltersCount = resolveActiveFiltersCount(uiState)
    val displayedItems = resolveDisplayedCollectionItems(uiState)
    val displayedLoading = resolveDisplayedCollectionLoading(uiState)
    val playableDisplayed = displayedItems.filter { isPlayableCollectionItem(it) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VaultPalette.SlateBackground)
            .padding(
                start = 24.dp,
                end = TvSpacing.OverscanHorizontal,
                top = TvSpacing.OverscanVertical,
                bottom = TvSpacing.OverscanVertical
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CollectionHeaderSection(
            uiState = uiState,
            playableDisplayed = playableDisplayed,
            showFilters = showFilters,
            activeFiltersCount = activeFiltersCount,
            filtersButtonFocusRequester = filtersButtonFocusRequester,
            filtersPanelFirstFocusRequester = filtersPanelFirstFocusRequester,
            viewModel = viewModel,
            onBack = onBack,
            onOpenSubCollection = onOpenSubCollection,
            onPlayPlaylist = onPlayPlaylist,
            onToggleFilters = { showFilters = !showFilters },
            onCollapseFilters = {
                showFilters = false
                restoreFocusToFiltersButton = true
            }
        )

        CollectionMainBody(
            uiState = uiState,
            displayedItems = displayedItems,
            playableDisplayed = playableDisplayed,
            displayedLoading = displayedLoading,
            onRetry = viewModel::retry,
            onItemFocused = { index -> notifyCollectionFocus(uiState, viewModel, index) },
            onOpenSubCollection = onOpenSubCollection,
            onOpenDetails = { id ->
                PlayerQueueHolder.setActiveList(uiState.title, playableDisplayed)
                onOpenDetails(id)
            },
            onPlayDirect = { id ->
                PlayerQueueHolder.setActiveList(uiState.title, playableDisplayed)
                onPlayDirect(id)
            }
        )
    }
}

private fun resolveActiveFiltersCount(uiState: CollectionUiState): Int =
    uiState.filters.activeCount + if (uiState.textFilter.isNotBlank()) 1 else 0

private fun resolveDisplayedCollectionLoading(uiState: CollectionUiState): Boolean {
    val showingProfileFavorites = uiState.isUserProfile && uiState.activeProfileTab == ProfileTab.FAVORITES
    return if (showingProfileFavorites) uiState.isLoadingFavorites else uiState.isLoading
}

private fun notifyCollectionFocus(
    uiState: CollectionUiState,
    viewModel: CollectionViewModel,
    index: Int
) {
    if (!uiState.isUserProfile || uiState.activeProfileTab == ProfileTab.UPLOADS) {
        viewModel.onItemFocused(index)
    }
}

@Composable
private fun CollectionHeaderSection(
    uiState: CollectionUiState,
    playableDisplayed: List<ArchiveMediaSummary>,
    showFilters: Boolean,
    activeFiltersCount: Int,
    filtersButtonFocusRequester: FocusRequester,
    filtersPanelFirstFocusRequester: FocusRequester,
    viewModel: CollectionViewModel,
    onBack: () -> Unit,
    onOpenSubCollection: (String) -> Unit,
    onPlayPlaylist: (List<String>, Int) -> Unit,
    onToggleFilters: () -> Unit,
    onCollapseFilters: () -> Unit
) {
    CollectionHeaderRow(title = uiState.title, collectionId = uiState.collectionId, onBack = onBack)

    if (uiState.visibleParentCollections.isNotEmpty() && !uiState.isUserProfile) {
        CollectionParentChipsRow(
            parents = uiState.visibleParentCollections,
            onOpenParent = onOpenSubCollection
        )
    }

    if (uiState.isUserProfile) {
        CollectionProfileTabsRow(
            activeTab = uiState.activeProfileTab,
            onSelectTab = viewModel::selectProfileTab
        )
    }

    CollectionActionsBar(
        uiState = uiState,
        hasPlayable = playableDisplayed.isNotEmpty(),
        showFilters = showFilters,
        activeFiltersCount = activeFiltersCount,
        filtersButtonFocusRequester = filtersButtonFocusRequester,
        onPlayAll = {
            PlayerQueueHolder.setActiveList(uiState.title, playableDisplayed)
            onPlayPlaylist(playableDisplayed.map { it.identifier }, 0)
        },
        onToggleViewMode = viewModel::toggleViewMode,
        onToggleFavorite = viewModel::toggleFavoriteCollection,
        onOpenUploaderProfile = onOpenSubCollection,
        onToggleFilters = onToggleFilters
    )

    AnimatedVisibility(visible = showFilters) {
        CollectionFiltersPanelContent(
            uiState = uiState,
            viewModel = viewModel,
            firstFocusRequester = filtersPanelFirstFocusRequester,
            onCollapseAfterApply = onCollapseFilters
        )
    }

    if (activeFiltersCount > 0) {
        ActiveFiltersStrip(
            filters = uiState.filters,
            selectedYearPreset = uiState.selectedPreset,
            textFilter = uiState.textFilter,
            onClearTextFilter = viewModel::clearTextFilter,
            onClearMediaKind = { viewModel.selectMediaKind(null) },
            onClearLanguage = { viewModel.selectLanguage("") },
            onClearYearRange = viewModel::clearYearRange,
            onClearCollection = {},
            onClearSubject = viewModel::clearSubjectFilter,
            onClearCreator = viewModel::clearCreatorFilter,
            onClearAll = viewModel::clearFilters
        )
    }

    if (!uiState.isUserProfile && uiState.subCollections.isNotEmpty()) {
        CollectionSubCollectionsRow(
            subCollections = uiState.subCollections,
            onOpenSubCollection = onOpenSubCollection
        )
    }
}

private fun resolveDisplayedCollectionItems(uiState: CollectionUiState): List<ArchiveMediaSummary> = when {
    uiState.isUserProfile && uiState.activeProfileTab == ProfileTab.COLLECTIONS -> uiState.subCollections
    uiState.isUserProfile && uiState.activeProfileTab == ProfileTab.FAVORITES -> uiState.profileFavorites
    else -> uiState.items
}

private fun isPlayableCollectionItem(item: ArchiveMediaSummary): Boolean =
    item.mediaKind != MediaKind.COLLECTION && !item.identifier.startsWith("@")

@Composable
private fun CollectionFilterFocusEffects(
    showFilters: Boolean,
    restoreFocusToFiltersButton: Boolean,
    filtersPanelFirstFocusRequester: FocusRequester,
    filtersButtonFocusRequester: FocusRequester,
    onClearRestoreFlag: () -> Unit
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
        onClearRestoreFlag()
    }
}

@Composable
private fun CollectionHeaderRow(
    title: String,
    collectionId: String,
    onBack: () -> Unit
) {
    val subtitleLabel = resolveCollectionSubtitle(collectionId)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onBack,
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

        Column(modifier = Modifier.weight(1f)) {
            ScrollingText(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = VaultPalette.HighlightYellowBright,
                alwaysScroll = true,
                unfocusedMaxLines = 1
            )
            ScrollingText(
                text = subtitleLabel,
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.MistSecondary,
                focused = false,
                unfocusedMaxLines = 1
            )
        }
    }
}

@Composable
private fun resolveCollectionSubtitle(collectionId: String): String = when {
    collectionId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true) -> {
        val handle = ArchiveMediaDetails.formatUploaderDisplayName(collectionId) ?: collectionId
        stringResource(R.string.collection_subtitle_uploader, handle)
    }
    collectionId.startsWith("@") -> stringResource(R.string.collection_subtitle_profile, collectionId)
    else -> stringResource(R.string.collection_subtitle_collection, collectionId)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollectionParentChipsRow(
    parents: List<String>,
    onOpenParent: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.collection_parent_label),
            style = MaterialTheme.typography.labelMedium,
            color = VaultPalette.MutedCeladon,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
        parents.forEach { parentId ->
            Button(
                onClick = { onOpenParent(parentId) },
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(contentColor = VaultPalette.MistSecondary),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ArchiveMetadataSanitizer.humanizeCollectionLabel(parentId),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CollectionProfileTabsRow(
    activeTab: ProfileTab,
    onSelectTab: (ProfileTab) -> Unit
) {
    val tabs = listOf(
        ProfileTab.UPLOADS to stringResource(R.string.profile_tab_uploads),
        ProfileTab.COLLECTIONS to stringResource(R.string.profile_tab_collections),
        ProfileTab.FAVORITES to stringResource(R.string.profile_tab_favorites)
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (tab, label) ->
            val selected = activeTab == tab
            Button(
                onClick = { onSelectTab(tab) },
                shape = ghostVaultButtonShape(),
                colors = if (selected) primaryVaultButtonColors() else ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CollectionActionsBar(
    uiState: CollectionUiState,
    hasPlayable: Boolean,
    showFilters: Boolean,
    activeFiltersCount: Int,
    filtersButtonFocusRequester: FocusRequester,
    onPlayAll: () -> Unit,
    onToggleViewMode: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenUploaderProfile: (String) -> Unit,
    onToggleFilters: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hasPlayable) {
            CollectionPlayAllButton(onClick = onPlayAll)
        }

        CollectionViewModeButton(viewMode = uiState.viewMode, onClick = onToggleViewMode)
        CollectionFavoriteButton(isFavorite = uiState.isFavorite, onClick = onToggleFavorite)
        CollectionUploaderShortcutButton(uiState = uiState, onOpenUploaderProfile = onOpenUploaderProfile)
        CollectionFiltersToggleButton(
            showFilters = showFilters,
            activeFiltersCount = activeFiltersCount,
            focusRequester = filtersButtonFocusRequester,
            onClick = onToggleFilters
        )
    }
}

@Composable
private fun CollectionPlayAllButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = vaultButtonShape(),
        colors = primaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconCompact)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.collection_play_playlist), style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun CollectionViewModeButton(viewMode: CollectionViewMode, onClick: () -> Unit) {
    val isGrid = viewMode == CollectionViewMode.GRID
    CollectionGhostActionButton(
        label = stringResource(if (isGrid) R.string.collection_view_list else R.string.collection_view_grid),
        icon = if (isGrid) Icons.AutoMirrored.Rounded.PlaylistPlay else Icons.Rounded.GridView,
        onClick = onClick
    )
}

@Composable
private fun CollectionFavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    CollectionGhostActionButton(
        label = stringResource(if (isFavorite) R.string.collection_favorite_remove else R.string.collection_favorite_add),
        icon = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
        onClick = onClick
    )
}

@Composable
private fun CollectionUploaderShortcutButton(
    uiState: CollectionUiState,
    onOpenUploaderProfile: (String) -> Unit
) {
    val uploaderProfileId = resolveCollectionUploaderShortcutId(uiState) ?: return
    val uploaderName = uiState.uploaderDisplayName?.takeIf { it.isNotBlank() } ?: return
    CollectionGhostActionButton(
        label = stringResource(R.string.action_uploader_profile, uploaderName),
        icon = Icons.Rounded.Person,
        onClick = { onOpenUploaderProfile(uploaderProfileId) }
    )
}

@Composable
private fun CollectionFiltersToggleButton(
    showFilters: Boolean,
    activeFiltersCount: Int,
    focusRequester: FocusRequester,
    onClick: () -> Unit
) {
    val filtersActive = showFilters || activeFiltersCount > 0
    val label = if (activeFiltersCount > 0) {
        stringResource(R.string.collection_filters_count, activeFiltersCount)
    } else {
        stringResource(R.string.collection_filters)
    }
    Button(
        onClick = onClick,
        modifier = Modifier.focusRequester(focusRequester),
        shape = ghostVaultButtonShape(),
        colors = if (filtersActive) primaryVaultButtonColors() else ghostVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(imageVector = Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(TvSpacing.IconCompact))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

private fun resolveCollectionUploaderShortcutId(uiState: CollectionUiState): String? {
    val isAlreadyProfile = uiState.collectionId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true) ||
        uiState.collectionId.startsWith("@")
    if (isAlreadyProfile) return null
    return uiState.uploaderProfileId?.takeIf { it.isNotBlank() }
}

@Composable
private fun CollectionGhostActionButton(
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
private fun CollectionFiltersPanelContent(
    uiState: CollectionUiState,
    viewModel: CollectionViewModel,
    firstFocusRequester: FocusRequester,
    onCollapseAfterApply: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TvVaultTextField(
            value = uiState.textFilter,
            onValueChange = viewModel::onTextFilterChanged,
            placeholder = stringResource(R.string.collection_filter_hint),
            imeAction = ImeAction.Search,
            onSubmit = {
                viewModel.applyFilters()
                onCollapseAfterApply()
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(firstFocusRequester)
        )
        MediaFiltersPanel(
            filters = uiState.filters,
            selectedYearPreset = uiState.selectedPreset,
            showCollectionField = false,
            availableFacets = uiState.availableFacets,
            onSelectMediaKind = viewModel::selectMediaKind,
            onSelectLanguage = viewModel::selectLanguage,
            onSelectYearPreset = viewModel::selectYearPreset,
            onApplyCustomYearRange = viewModel::applyCustomYearRange,
            onCollectionChanged = {},
            onSubjectChanged = viewModel::onSubjectFilterChanged,
            onCreatorChanged = viewModel::onCreatorFilterChanged,
            onApply = viewModel::applyFilters,
            onClear = viewModel::clearFilters,
            onCollapseAfterApply = onCollapseAfterApply
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CollectionSubCollectionsRow(
    subCollections: List<ArchiveMediaSummary>,
    onOpenSubCollection: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.collection_subcollections),
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.VaultCeladon
        )
        LazyRow(
            modifier = Modifier.focusRestorer(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            itemsIndexed(items = subCollections, key = { _, sub -> "sub_${sub.identifier}" }) { _, sub ->
                SubCollectionChipButton(
                    title = sub.title,
                    onClick = { onOpenSubCollection(sub.identifier) }
                )
            }
        }
    }
}

@Composable
private fun SubCollectionChipButton(title: String, onClick: () -> Unit) {
    var subFocused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        modifier = Modifier.onFocusChanged { subFocused = it.isFocused || it.hasFocus },
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(imageVector = Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(TvSpacing.IconCompact))
        Spacer(modifier = Modifier.width(8.dp))
        ScrollingText(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = if (subFocused) VaultPalette.ManilaInk else VaultPalette.ManilaFocus,
            focused = subFocused,
            unfocusedMaxLines = 1
        )
    }
}

@Composable
private fun CollectionMainBody(
    uiState: CollectionUiState,
    displayedItems: List<ArchiveMediaSummary>,
    playableDisplayed: List<ArchiveMediaSummary>,
    displayedLoading: Boolean,
    onRetry: () -> Unit,
    onItemFocused: (Int) -> Unit,
    onOpenSubCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onPlayDirect: (String) -> Unit
) {
    when {
        displayedLoading -> CollectionLoadingState()
        uiState.errorMessage != null && displayedItems.isEmpty() -> CollectionErrorState(onRetry = onRetry)
        displayedItems.isEmpty() -> CollectionEmptyState(
            isProfileFavorites = uiState.isUserProfile && uiState.activeProfileTab == ProfileTab.FAVORITES
        )
        uiState.viewMode == CollectionViewMode.GRID -> CollectionItemsGrid(
            items = displayedItems,
            onItemFocused = onItemFocused,
            onOpenSubCollection = onOpenSubCollection,
            onOpenDetails = onOpenDetails
        )
        else -> CollectionPlaylistView(
            collectionId = "${uiState.collectionId}:${uiState.activeProfileTab.name}",
            items = displayedItems,
            onItemFocused = onItemFocused,
            onOpenDetails = onOpenDetails,
            onPlayDirect = onPlayDirect,
            onOpenSubCollection = onOpenSubCollection
        )
    }
}

@Composable
private fun CollectionLoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NostalgicLoadingMessage(
            scenario = LoadingScenario.COLLECTION,
            style = MaterialTheme.typography.titleLarge,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun CollectionErrorState(onRetry: () -> Unit) {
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
private fun CollectionEmptyState(isProfileFavorites: Boolean) {
    val emptyText = stringResource(
        if (isProfileFavorites) R.string.profile_favorites_empty else R.string.collection_empty
    )
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        VaultStateCard(text = emptyText)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CollectionItemsGrid(
    items: List<ArchiveMediaSummary>,
    onItemFocused: (Int) -> Unit,
    onOpenSubCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = TvSpacing.CardWidth),
        modifier = Modifier
            .fillMaxSize()
            .focusRestorer(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp, start = 4.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap),
        verticalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
    ) {
        itemsIndexed(items = items, key = { _, item -> "col_grid_${item.identifier}" }) { index, item ->
            ArchiveMediaCard(
                item = item,
                onClick = {
                    if (isPlayableCollectionItem(item)) onOpenDetails(item.identifier)
                    else onOpenSubCollection(item.identifier)
                },
                onFocused = { onItemFocused(index) }
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CollectionPlaylistView(
    collectionId: String,
    items: List<ArchiveMediaSummary>,
    onItemFocused: (Int) -> Unit,
    onOpenDetails: (String) -> Unit,
    onPlayDirect: (String) -> Unit,
    onOpenSubCollection: (String) -> Unit
) {
    var previewIndex by rememberSaveable(collectionId) { mutableIntStateOf(0) }
    val safeIndex = previewIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val previewItem = items.getOrNull(safeIndex) ?: items.firstOrNull()

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        PlaylistTracksColumn(
            items = items,
            previewItem = previewItem,
            onFocusItem = { idx ->
                previewIndex = idx
                onItemFocused(idx)
            },
            onOpenDetails = onOpenDetails,
            onOpenSubCollection = onOpenSubCollection,
            onPlayDirect = onPlayDirect,
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
        )

        if (previewItem != null) {
            PlaylistPreviewPane(
                previewItem = previewItem,
                onPlayDirect = { onPlayDirect(previewItem.identifier) },
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PlaylistTracksColumn(
    items: List<ArchiveMediaSummary>,
    previewItem: ArchiveMediaSummary?,
    onFocusItem: (Int) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenSubCollection: (String) -> Unit,
    onPlayDirect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .focusRestorer()
            .onPreviewKeyEvent { keyEvent ->
                handlePlaylistPlayShortcut(keyEvent, previewItem, onPlayDirect)
            },
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        itemsIndexed(items = items, key = { _, item -> "pl_${item.identifier}" }) { index, item ->
            val metaText = listOfNotNull(item.year, mediaKindLabel(item.mediaKind)).joinToString(" · ")
            VaultListRow(
                indexLabel = String.format(Locale.ROOT, "%02d", index + 1),
                title = item.title,
                metadataLine = metaText,
                onFocused = { onFocusItem(index) },
                onClick = {
                    if (isPlayableCollectionItem(item)) onOpenDetails(item.identifier)
                    else onOpenSubCollection(item.identifier)
                }
            )
        }
    }
}

private fun handlePlaylistPlayShortcut(
    keyEvent: androidx.compose.ui.input.key.KeyEvent,
    previewItem: ArchiveMediaSummary?,
    onPlayDirect: (String) -> Unit
): Boolean {
    if (keyEvent.nativeKeyEvent.action != KeyEvent.ACTION_DOWN) return false
    val code = keyEvent.nativeKeyEvent.keyCode
    val isPlayKey = code == KeyEvent.KEYCODE_MEDIA_PLAY || code == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
    if (!isPlayKey) return false
    val target = previewItem ?: return false
    if (!isPlayableCollectionItem(target)) return false
    onPlayDirect(target.identifier)
    return true
}

@Composable
private fun PlaylistPreviewPane(
    previewItem: ArchiveMediaSummary,
    onPlayDirect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coverShape = RoundedCornerShape(vaultEffectiveRadius(8.dp))
    val isPlayablePreview = isPlayableCollectionItem(previewItem)

    Column(
        modifier = modifier
            .bevelPanel(cornerRadius = 12.dp)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(coverShape)
                .background(VaultPalette.SlateBackground)
                .border(1.dp, vaultHairlineColor(), coverShape)
        ) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(previewItem.thumbnailUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = previewItem.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { TypographicVaultCover(item = previewItem, isLoading = true) },
                error = { TypographicVaultCover(item = previewItem, isLoading = false) }
            )
        }

        ScrollingText(
            text = previewItem.title,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus,
            alwaysScroll = true,
            unfocusedMaxLines = 2
        )

        val metaBadge = listOfNotNull(previewItem.year, mediaKindLabel(previewItem.mediaKind)).joinToString(" · ")
        if (metaBadge.isNotBlank()) {
            Text(text = metaBadge, style = MaterialTheme.typography.labelLarge, color = VaultPalette.HighlightYellowBright)
        }

        ScrollingText(
            text = previewItem.cleanSynopsis.ifBlank { stringResource(R.string.home_stage_default_synopsis) },
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary,
            focused = false,
            unfocusedMaxLines = 5
        )

        Spacer(modifier = Modifier.weight(1f))

        PlaylistPreviewFooter(isPlayablePreview = isPlayablePreview, onPlayDirect = onPlayDirect)
    }
}

@Composable
private fun PlaylistPreviewFooter(
    isPlayablePreview: Boolean,
    onPlayDirect: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VaultKeycap(keyLabel = "OK")
            Text(
                text = stringResource(R.string.home_stage_hint),
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.VaultCeladon
            )
        }

        if (isPlayablePreview) {
            Button(
                onClick = onPlayDirect,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(contentColor = VaultPalette.HighlightYellowBright),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(TvSpacing.IconCompact))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.collection_quick_play), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun mediaKindLabel(kind: MediaKind): String = when (kind) {
    MediaKind.VIDEO -> stringResource(R.string.media_kind_video)
    MediaKind.AUDIO -> stringResource(R.string.media_kind_audio)
    MediaKind.COLLECTION -> stringResource(R.string.media_kind_collection)
}
