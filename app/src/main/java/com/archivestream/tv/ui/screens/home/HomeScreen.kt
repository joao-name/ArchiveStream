package com.archivestream.tv.ui.screens.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.ui.components.ArchiveMediaCard
import com.archivestream.tv.ui.components.InspectionStage
import com.archivestream.tv.ui.components.LoadingScenario
import com.archivestream.tv.ui.components.NostalgicLoadingMessage
import com.archivestream.tv.ui.components.VaultChipBadge
import com.archivestream.tv.ui.components.VaultStateCard
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.resolveLocalizedRailBadge
import com.archivestream.tv.ui.components.resolveLocalizedRailTitle
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.screens.player.PlayerQueueHolder
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

@OptIn(ExperimentalFoundationApi::class)
private object LockedVerticalBringIntoViewSpec : BringIntoViewSpec {
    override fun calculateScrollDistance(
        offset: Float,
        size: Float,
        containerSize: Float
    ): Float = 0f
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenDetails: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onContinueWatching: (String) -> Unit,
    isSplashActive: Boolean = false,
    onFirstContentReady: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val firstCardFocusRequester = remember { FocusRequester() }
    val retryFocusRequester = remember { FocusRequester() }
    val loadingFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    var initialFocusDelivered by remember { mutableStateOf(false) }
    var focusedSectionIndex by rememberSaveable { mutableIntStateOf(-1) }
    val attachedCardRequesters = remember { linkedMapOf<String, FocusRequester>() }
    var lastFocusedCardKey by rememberSaveable { mutableStateOf<String?>(null) }

    val firstLoadedRailIndex = uiState.rails.indexOfFirst { it.items.isNotEmpty() }
    val hasContinueWatching = uiState.continueWatching.isNotEmpty()
    val firstAvailableCardKey = remember(uiState.continueWatching, uiState.rails, firstLoadedRailIndex, hasContinueWatching) {
        resolveFirstAvailableCardKey(uiState, firstLoadedRailIndex, hasContinueWatching)
    }

    val isPartiallyReady = isHomePartiallyReadyForSplash(uiState)
    LaunchedEffect(isPartiallyReady) {
        if (isPartiallyReady) onFirstContentReady()
    }

    HomeInitialFocusEffect(
        isSplashActive = isSplashActive,
        firstLoadedRailIndex = firstLoadedRailIndex,
        hasContinueWatching = hasContinueWatching,
        isGlobalOffline = uiState.isGlobalOffline,
        initialFocusDelivered = initialFocusDelivered,
        retryFocusRequester = retryFocusRequester,
        firstCardFocusRequester = firstCardFocusRequester,
        loadingFocusRequester = loadingFocusRequester,
        onMarkInitialFocusDelivered = { initialFocusDelivered = true }
    )

    LaunchedEffect(focusedSectionIndex) {
        if (focusedSectionIndex >= 0) {
            listState.animateScrollToItem(index = focusedSectionIndex, scrollOffset = 0)
        }
    }

    if (uiState.isGlobalOffline && !hasContinueWatching) {
        OfflineVaultState(
            retryFocusRequester = retryFocusRequester,
            onRetry = viewModel::retryAll,
            modifier = modifier
        )
        return
    }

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
        InspectionStage(focusedItem = uiState.focusedItem)

        if (uiState.isInitialLoading && !hasContinueWatching && firstLoadedRailIndex < 0) {
            HomeInitialLoadingIndicator(loadingFocusRequester = loadingFocusRequester)
        }

        HomeRailsContainer(
            uiState = uiState,
            listState = listState,
            hasContinueWatching = hasContinueWatching,
            firstLoadedRailIndex = firstLoadedRailIndex,
            firstAvailableCardKey = firstAvailableCardKey,
            lastFocusedCardKey = lastFocusedCardKey,
            attachedCardRequesters = attachedCardRequesters,
            firstCardFocusRequester = firstCardFocusRequester,
            onSectionFocused = { focusedSectionIndex = it },
            onCardFocusedKey = { lastFocusedCardKey = it },
            onContinueItemFocused = viewModel::onContinueItemFocused,
            onContinueWatching = onContinueWatching,
            onCardFocused = viewModel::onCardFocused,
            onOpenDetails = onOpenDetails,
            onOpenCollection = onOpenCollection,
            onRetryRail = viewModel::retryRail
        )
    }
}

private fun resolveFirstAvailableCardKey(
    uiState: HomeUiState,
    firstLoadedRailIndex: Int,
    hasContinueWatching: Boolean
): String? = when {
    hasContinueWatching -> "cw_${uiState.continueWatching.first().identifier}"
    firstLoadedRailIndex >= 0 -> {
        val rail = uiState.rails[firstLoadedRailIndex]
        "${rail.railKey}_${rail.items.first().identifier}"
    }
    else -> null
}

@Composable
private fun HomeInitialFocusEffect(
    isSplashActive: Boolean,
    firstLoadedRailIndex: Int,
    hasContinueWatching: Boolean,
    isGlobalOffline: Boolean,
    initialFocusDelivered: Boolean,
    retryFocusRequester: FocusRequester,
    firstCardFocusRequester: FocusRequester,
    loadingFocusRequester: FocusRequester,
    onMarkInitialFocusDelivered: () -> Unit
) {
    LaunchedEffect(isSplashActive, firstLoadedRailIndex, hasContinueWatching, isGlobalOffline) {
        if (isSplashActive) return@LaunchedEffect
        if (isGlobalOffline && !hasContinueWatching) {
            runCatching { retryFocusRequester.requestFocus() }
            return@LaunchedEffect
        }
        if (initialFocusDelivered) return@LaunchedEffect
        if (hasContinueWatching || firstLoadedRailIndex >= 0) {
            runCatching {
                firstCardFocusRequester.requestFocus()
                onMarkInitialFocusDelivered()
            }
        } else {
            runCatching { loadingFocusRequester.requestFocus() }
        }
    }
}

@Composable
private fun HomeInitialLoadingIndicator(loadingFocusRequester: FocusRequester) {
    Box(
        modifier = Modifier
            .focusRequester(loadingFocusRequester)
            .focusable()
    ) {
        NostalgicLoadingMessage(
            scenario = LoadingScenario.HOME,
            style = MaterialTheme.typography.titleMedium,
            color = VaultPalette.HighlightYellowBright
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun HomeRailsContainer(
    uiState: HomeUiState,
    listState: androidx.compose.foundation.lazy.LazyListState,
    hasContinueWatching: Boolean,
    firstLoadedRailIndex: Int,
    firstAvailableCardKey: String?,
    lastFocusedCardKey: String?,
    attachedCardRequesters: MutableMap<String, FocusRequester>,
    firstCardFocusRequester: FocusRequester,
    onSectionFocused: (Int) -> Unit,
    onCardFocusedKey: (String) -> Unit,
    onContinueItemFocused: (com.archivestream.tv.domain.model.PlaybackHistoryItem) -> Unit,
    onContinueWatching: (String) -> Unit,
    onCardFocused: (ArchiveMediaSummary, String, Int) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onRetryRail: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val bottomAnchorPadding = (maxHeight - 240.dp).coerceAtLeast(TvSpacing.OverscanVertical)
        val defaultBringIntoViewSpec = LocalBringIntoViewSpec.current
        CompositionLocalProvider(LocalBringIntoViewSpec provides LockedVerticalBringIntoViewSpec) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .focusGroup()
                    .focusProperties {
                        enter = { direction ->
                            resolveHomeSidebarReturnRequester(
                                direction = direction,
                                lastFocusedKey = lastFocusedCardKey,
                                attachedCardRequesters = attachedCardRequesters,
                                fallbackKey = firstAvailableCardKey
                            )
                        }
                    },
                contentPadding = PaddingValues(bottom = bottomAnchorPadding),
                verticalArrangement = Arrangement.spacedBy(TvSpacing.SectionGap)
            ) {
                if (hasContinueWatching) {
                    item(key = "continue_watching_rail") {
                        ContinueWatchingRailSection(
                            items = uiState.continueWatching,
                            firstCardFocusRequester = firstCardFocusRequester,
                            horizontalBringIntoViewSpec = defaultBringIntoViewSpec,
                            attachedCardRequesters = attachedCardRequesters,
                            onSectionFocused = { onSectionFocused(0) },
                            onCardFocusedKey = onCardFocusedKey,
                            onContinueItemFocused = onContinueItemFocused,
                            onContinueWatching = onContinueWatching
                        )
                    }
                }

                itemsIndexed(
                    items = uiState.rails,
                    key = { _, rail -> rail.railKey }
                ) { railIndex, rail ->
                    val sectionIndex = resolveHomeSectionIndex(hasContinueWatching, railIndex)
                    val localizedRailTitle = resolveLocalizedRailTitle(rail.railKey, rail.title)
                    CatalogRailSection(
                        rail = rail,
                        isFirstPopulatedRail = !hasContinueWatching && railIndex == firstLoadedRailIndex,
                        firstCardFocusRequester = firstCardFocusRequester,
                        horizontalBringIntoViewSpec = defaultBringIntoViewSpec,
                        onRegisterCardRequester = { key, req -> attachedCardRequesters[key] = req },
                        onUnregisterCardRequester = { key, req ->
                            if (attachedCardRequesters[key] === req) attachedCardRequesters.remove(key)
                        },
                        isCardRequesterAttached = { key -> key in attachedCardRequesters },
                        onCardFocusedKey = onCardFocusedKey,
                        onSectionFocused = { onSectionFocused(sectionIndex) },
                        onCardFocused = { item, itemIndex -> onCardFocused(item, rail.railKey, itemIndex) },
                        onCardClicked = { item ->
                            handleHomeCardClick(
                                item = item,
                                railTitle = localizedRailTitle,
                                railItems = rail.items,
                                onOpenCollection = onOpenCollection,
                                onOpenDetails = onOpenDetails
                            )
                        },
                        onOpenCollection = { rail.collectionId?.let(onOpenCollection) },
                        onRetryRail = { onRetryRail(rail.railKey) }
                    )
                }
            }
        }
    }
}

private fun resolveHomeSidebarReturnRequester(
    direction: FocusDirection,
    lastFocusedKey: String?,
    attachedCardRequesters: Map<String, FocusRequester>,
    fallbackKey: String?
): FocusRequester {
    if (direction != FocusDirection.Right) return FocusRequester.Default
    val targetKey = resolveHomeReturnFocusKey(
        lastFocusedKey = lastFocusedKey,
        attachedKeys = attachedCardRequesters.keys,
        fallbackKey = fallbackKey
    )
    return targetKey?.let { attachedCardRequesters[it] } ?: FocusRequester.Default
}

private fun handleHomeCardClick(
    item: ArchiveMediaSummary,
    railTitle: String,
    railItems: List<ArchiveMediaSummary>,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    if (item.mediaKind == MediaKind.COLLECTION) {
        onOpenCollection(item.identifier)
        return
    }
    PlayerQueueHolder.setActiveList(railTitle, railItems)
    onOpenDetails(item.identifier)
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ContinueWatchingRailSection(
    items: List<com.archivestream.tv.domain.model.PlaybackHistoryItem>,
    firstCardFocusRequester: FocusRequester,
    horizontalBringIntoViewSpec: BringIntoViewSpec,
    attachedCardRequesters: MutableMap<String, FocusRequester>,
    onSectionFocused: () -> Unit,
    onCardFocusedKey: (String) -> Unit,
    onContinueItemFocused: (com.archivestream.tv.domain.model.PlaybackHistoryItem) -> Unit,
    onContinueWatching: (String) -> Unit
) {
    val label = stringResource(R.string.home_continue_watching)
    Column(
        modifier = Modifier.onFocusChanged { if (it.hasFocus) onSectionFocused() },
        verticalArrangement = Arrangement.spacedBy(TvSpacing.RailHeadingBottom)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )

        CompositionLocalProvider(LocalBringIntoViewSpec provides horizontalBringIntoViewSpec) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRestorer {
                        val firstKey = items.firstOrNull()?.let { "cw_${it.identifier}" }
                        firstKey?.let { attachedCardRequesters[it] } ?: FocusRequester.Default
                    },
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
            ) {
                itemsIndexed(
                    items = items,
                    key = { _, item -> "cw_${item.identifier}" }
                ) { index, historyItem ->
                    val cardKey = "cw_${historyItem.identifier}"
                    val cardRequester = if (index == 0) {
                        firstCardFocusRequester
                    } else {
                        remember(cardKey) { FocusRequester() }
                    }
                    DisposableEffect(cardKey, cardRequester) {
                        attachedCardRequesters[cardKey] = cardRequester
                        onDispose {
                            if (attachedCardRequesters[cardKey] === cardRequester) {
                                attachedCardRequesters.remove(cardKey)
                            }
                        }
                    }
                    ArchiveMediaCard(
                        item = historyItem.toSummary(label),
                        progressFraction = historyItem.progressFraction,
                        onClick = { onContinueWatching(historyItem.identifier) },
                        onFocused = {
                            onCardFocusedKey(cardKey)
                            onContinueItemFocused(historyItem)
                        },
                        modifier = Modifier.focusRequester(cardRequester)
                    )
                }
            }
        }
    }
}

internal fun resolveHomeSectionIndex(hasContinueWatching: Boolean, railIndex: Int): Int =
    if (hasContinueWatching) railIndex + 1 else railIndex

internal fun resolveHomeReturnFocusKey(
    lastFocusedKey: String?,
    attachedKeys: Set<String>,
    fallbackKey: String?
): String? {
    if (lastFocusedKey != null && lastFocusedKey in attachedKeys) return lastFocusedKey
    if (fallbackKey != null && fallbackKey in attachedKeys) return fallbackKey
    return attachedKeys.firstOrNull()
}

internal fun isHomePartiallyReadyForSplash(uiState: HomeUiState): Boolean {
    if (uiState.isGlobalOffline) return true
    val networkRails = uiState.rails.filterNot { it.railKey == HomeViewModel.RAIL_KEY_LOCAL_FAVORITES }
    val loadedNetworkRailsCount = networkRails.count { it.items.isNotEmpty() }
    if (loadedNetworkRailsCount >= 2) return true
    val hasPendingNetworkRails = networkRails.any { it.isLoading }
    return !uiState.isInitialLoading && !hasPendingNetworkRails
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun CatalogRailSection(
    rail: HomeRailState,
    isFirstPopulatedRail: Boolean,
    firstCardFocusRequester: FocusRequester,
    horizontalBringIntoViewSpec: BringIntoViewSpec,
    onRegisterCardRequester: (String, FocusRequester) -> Unit,
    onUnregisterCardRequester: (String, FocusRequester) -> Unit,
    isCardRequesterAttached: (String) -> Boolean,
    onCardFocusedKey: (String) -> Unit,
    onSectionFocused: () -> Unit,
    onCardFocused: (ArchiveMediaSummary, Int) -> Unit,
    onCardClicked: (ArchiveMediaSummary) -> Unit,
    onOpenCollection: () -> Unit,
    onRetryRail: () -> Unit
) {
    Column(
        modifier = Modifier.onFocusChanged { if (it.hasFocus) onSectionFocused() },
        verticalArrangement = Arrangement.spacedBy(TvSpacing.RailHeadingBottom)
    ) {
        CatalogRailHeaderRow(rail = rail, onOpenCollection = onOpenCollection)

        when {
            rail.isLoading -> CatalogRailLoadingRow()
            rail.hasError && rail.items.isEmpty() -> CatalogRailErrorBanner(onRetryRail = onRetryRail)
            else -> CatalogRailCardsRow(
                rail = rail,
                isFirstPopulatedRail = isFirstPopulatedRail,
                firstCardFocusRequester = firstCardFocusRequester,
                horizontalBringIntoViewSpec = horizontalBringIntoViewSpec,
                onRegisterCardRequester = onRegisterCardRequester,
                onUnregisterCardRequester = onUnregisterCardRequester,
                isCardRequesterAttached = isCardRequesterAttached,
                onCardFocusedKey = onCardFocusedKey,
                onCardFocused = onCardFocused,
                onCardClicked = onCardClicked
            )
        }
    }
}

@Composable
private fun CatalogRailHeaderRow(
    rail: HomeRailState,
    onOpenCollection: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = resolveLocalizedRailTitle(rail.railKey, rail.title),
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.HighlightYellowBright
            )
            VaultChipBadge(
                text = resolveLocalizedRailBadge(rail.railKey, rail.badge),
                emphasized = rail.isRss
            )
        }

        if (rail.collectionId != null) {
            Button(
                onClick = onOpenCollection,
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
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.collection_open),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun CatalogRailLoadingRow() {
    val skeletonShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.CardCornerRadius))
    val hairline = vaultHairlineColor()
    Row(horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)) {
        repeat(5) {
            Box(
                modifier = Modifier
                    .width(TvSpacing.CardWidth)
                    .height(TvSpacing.CardHeight)
                    .clip(skeletonShape)
                    .background(VaultPalette.SlateSurface)
                    .border(1.dp, hairline, skeletonShape)
            )
        }
    }
}

@Composable
private fun CatalogRailErrorBanner(onRetryRail: () -> Unit) {
    val errorShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(errorShape)
            .background(VaultPalette.SlateSurface)
            .border(1.dp, vaultHairlineColor(), errorShape)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_rail_error),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        Button(
            onClick = onRetryRail,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors()
        ) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
private fun CatalogRailCardsRow(
    rail: HomeRailState,
    isFirstPopulatedRail: Boolean,
    firstCardFocusRequester: FocusRequester,
    horizontalBringIntoViewSpec: BringIntoViewSpec,
    onRegisterCardRequester: (String, FocusRequester) -> Unit,
    onUnregisterCardRequester: (String, FocusRequester) -> Unit,
    isCardRequesterAttached: (String) -> Boolean,
    onCardFocusedKey: (String) -> Unit,
    onCardFocused: (ArchiveMediaSummary, Int) -> Unit,
    onCardClicked: (ArchiveMediaSummary) -> Unit
) {
    val railFirstCardRequester = remember(rail.railKey) { FocusRequester() }
    val firstRowCardKey = rail.items.firstOrNull()?.let { "${rail.railKey}_${it.identifier}" }
    val rowFallbackRequester = if (isFirstPopulatedRail) firstCardFocusRequester else railFirstCardRequester

    CompositionLocalProvider(LocalBringIntoViewSpec provides horizontalBringIntoViewSpec) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .focusRestorer {
                    if (firstRowCardKey != null && isCardRequesterAttached(firstRowCardKey)) {
                        rowFallbackRequester
                    } else {
                        FocusRequester.Default
                    }
                },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
        ) {
            itemsIndexed(
                items = rail.items,
                key = { _, item -> "${rail.railKey}_${item.identifier}" }
            ) { itemIndex, item ->
                val cardKey = "${rail.railKey}_${item.identifier}"
                val cardRequester = if (itemIndex == 0) {
                    rowFallbackRequester
                } else {
                    remember(cardKey) { FocusRequester() }
                }
                DisposableEffect(cardKey, cardRequester) {
                    onRegisterCardRequester(cardKey, cardRequester)
                    onDispose { onUnregisterCardRequester(cardKey, cardRequester) }
                }
                ArchiveMediaCard(
                    item = item,
                    onClick = { onCardClicked(item) },
                    onFocused = {
                        onCardFocusedKey(cardKey)
                        onCardFocused(item, itemIndex)
                    },
                    modifier = Modifier.focusRequester(cardRequester)
                )
            }
        }
    }
}

@Composable
private fun OfflineVaultState(
    retryFocusRequester: FocusRequester,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(TvSpacing.OverscanHorizontal),
        contentAlignment = Alignment.Center
    ) {
        VaultStateCard(
            title = stringResource(R.string.home_offline_title),
            text = stringResource(R.string.home_offline_body),
            actionLabel = stringResource(R.string.action_retry),
            onAction = onRetry,
            actionFocusRequester = retryFocusRequester
        )
    }
}
