package com.archivestream.tv.ui.screens.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.ui.components.ArchiveMediaCard
import com.archivestream.tv.ui.components.LoadingScenario
import com.archivestream.tv.ui.components.NostalgicLoadingMessage
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.VaultStateCard
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.screens.player.PlayerQueueHolder
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onOpenDetails: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val localSectionTitle = stringResource(R.string.favorites_local_section)
    val firstFocusRequester = remember { FocusRequester() }
    var initialFocusDelivered by remember { mutableStateOf(false) }

    val hasAnyFocusable = hasFocusableFavoritesContent(uiState)
    LaunchedEffect(hasAnyFocusable) {
        if (initialFocusDelivered || !hasAnyFocusable) return@LaunchedEffect
        runCatching {
            firstFocusRequester.requestFocus()
            initialFocusDelivered = true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = 24.dp,
                end = TvSpacing.OverscanHorizontal,
                top = TvSpacing.OverscanVertical
            ),
        contentPadding = PaddingValues(bottom = TvSpacing.OverscanVertical),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.favorites_title),
                style = MaterialTheme.typography.headlineLarge,
                color = VaultPalette.ManilaFocus
            )
        }
        item {
            FavoriteCollectionsSection(
                collections = uiState.favoriteCollections,
                firstFocusRequester = firstFocusRequester,
                onOpenCollection = onOpenCollection,
                onTogglePin = viewModel::togglePinCollectionToHome
            )
        }
        item {
            LocalFavoritesSection(
                title = localSectionTitle,
                items = uiState.localFavorites,
                attachFirstFocus = uiState.favoriteCollections.isEmpty(),
                firstFocusRequester = firstFocusRequester,
                onOpenCollection = onOpenCollection,
                onOpenDetails = onOpenDetails
            )
        }
        item {
            PublicIaFavoritesSection(
                uiState = uiState,
                attachFirstFocus = uiState.favoriteCollections.isEmpty() && uiState.localFavorites.isEmpty(),
                firstFocusRequester = firstFocusRequester,
                onOpenSettings = onOpenSettings,
                onRetry = viewModel::refreshPublicFavorites,
                onOpenCollection = onOpenCollection,
                onOpenDetails = onOpenDetails
            )
        }
    }
}

private fun hasFocusableFavoritesContent(uiState: FavoritesUiState): Boolean =
    uiState.favoriteCollections.isNotEmpty() ||
        uiState.localFavorites.isNotEmpty() ||
        uiState.iaUsername.isBlank() ||
        uiState.publicIaFavorites.isNotEmpty()

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun FavoriteCollectionsSection(
    collections: List<FavoriteCollection>,
    firstFocusRequester: FocusRequester,
    onOpenCollection: (String) -> Unit,
    onTogglePin: (FavoriteCollection) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.favorites_collections_section),
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        if (collections.isEmpty()) {
            VaultStateCard(text = stringResource(R.string.favorites_collections_empty))
            return
        }
        val firstColId = collections.firstOrNull()?.collectionId
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .focusRestorer(),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
        ) {
            items(items = collections, key = { "fav_col_${it.collectionId}" }) { col ->
                FavoriteCollectionCard(
                    collection = col,
                    openFocusRequester = if (col.collectionId == firstColId) firstFocusRequester else null,
                    onOpen = { onOpenCollection(col.collectionId) },
                    onTogglePin = { onTogglePin(col) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteCollectionCard(
    collection: FavoriteCollection,
    openFocusRequester: FocusRequester?,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit
) {
    val colCardShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    val hairline = vaultHairlineColor()
    Column(
        modifier = Modifier
            .width(340.dp)
            .clip(colCardShape)
            .background(VaultPalette.SlateSurface)
            .border(1.dp, hairline, colCardShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScrollingText(
            text = collection.title,
            style = MaterialTheme.typography.titleLarge,
            color = VaultPalette.ManilaFocus,
            focused = false,
            unfocusedMaxLines = 1
        )
        Text(
            text = collection.collectionId,
            style = MaterialTheme.typography.labelMedium,
            color = VaultPalette.VaultCeladon
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onOpen,
                modifier = if (openFocusRequester != null) Modifier.focusRequester(openFocusRequester) else Modifier,
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.collection_open), style = MaterialTheme.typography.labelMedium)
            }

            Button(
                onClick = onTogglePin,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(
                    imageVector = if (collection.showOnHome) Icons.Rounded.Check else Icons.Rounded.Home,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (collection.showOnHome) R.string.favorites_unpin_home else R.string.favorites_pin_home
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LocalFavoritesSection(
    title: String,
    items: List<ArchiveMediaSummary>,
    attachFirstFocus: Boolean,
    firstFocusRequester: FocusRequester,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        if (items.isEmpty()) {
            VaultStateCard(text = stringResource(R.string.favorites_local_empty))
            return
        }
        val firstId = items.firstOrNull()?.identifier
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .focusRestorer(),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
        ) {
            items(items = items, key = { "local_${it.identifier}" }) { item ->
                val useFirstFocus = attachFirstFocus && item.identifier == firstId
                ArchiveMediaCard(
                    item = item,
                    modifier = if (useFirstFocus) Modifier.focusRequester(firstFocusRequester) else Modifier,
                    onClick = {
                        openFavoriteMediaItem(item, title, items, onOpenCollection, onOpenDetails)
                    }
                )
            }
        }
    }
}

@Composable
private fun PublicIaFavoritesSection(
    uiState: FavoritesUiState,
    attachFirstFocus: Boolean,
    firstFocusRequester: FocusRequester,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (uiState.iaUsername.isBlank()) {
            VaultStateCard(
                text = stringResource(R.string.favorites_ia_unconfigured),
                actionLabel = stringResource(R.string.action_open_settings),
                onAction = onOpenSettings,
                actionFocusRequester = if (attachFirstFocus) firstFocusRequester else null
            )
            return
        }
        val publicTitle = stringResource(R.string.favorites_ia_section, uiState.iaUsername)
        Text(
            text = publicTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        PublicIaFavoritesBody(
            uiState = uiState,
            publicTitle = publicTitle,
            onRetry = onRetry,
            onOpenCollection = onOpenCollection,
            onOpenDetails = onOpenDetails
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PublicIaFavoritesBody(
    uiState: FavoritesUiState,
    publicTitle: String,
    onRetry: () -> Unit,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    when {
        uiState.isLoadingPublic -> PublicFavoritesLoadingCard()
        uiState.publicError != null -> VaultStateCard(
            text = stringResource(R.string.home_rail_error),
            actionLabel = stringResource(R.string.action_retry),
            onAction = onRetry
        )
        uiState.publicIaFavorites.isEmpty() -> VaultStateCard(
            text = stringResource(R.string.favorites_ia_empty, uiState.iaUsername)
        )
        else -> LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .focusRestorer(),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
        ) {
            items(items = uiState.publicIaFavorites, key = { "ia_${it.identifier}" }) { item ->
                ArchiveMediaCard(
                    item = item,
                    onClick = {
                        openFavoriteMediaItem(
                            item = item,
                            sectionTitle = publicTitle,
                            queueItems = uiState.publicIaFavorites,
                            onOpenCollection = onOpenCollection,
                            onOpenDetails = onOpenDetails
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun PublicFavoritesLoadingCard() {
    val boxShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(boxShape)
            .background(VaultPalette.SlateSurface)
            .border(1.dp, vaultHairlineColor(), boxShape)
            .padding(20.dp)
    ) {
        NostalgicLoadingMessage(
            scenario = LoadingScenario.FAVORITES,
            style = MaterialTheme.typography.bodyLarge,
            color = VaultPalette.MistSecondary
        )
    }
}

private fun openFavoriteMediaItem(
    item: ArchiveMediaSummary,
    sectionTitle: String,
    queueItems: List<ArchiveMediaSummary>,
    onOpenCollection: (String) -> Unit,
    onOpenDetails: (String) -> Unit
) {
    if (item.mediaKind == MediaKind.COLLECTION || item.identifier.startsWith("@")) {
        onOpenCollection(item.identifier)
        return
    }
    PlayerQueueHolder.setActiveList(sectionTitle, queueItems)
    onOpenDetails(item.identifier)
}
