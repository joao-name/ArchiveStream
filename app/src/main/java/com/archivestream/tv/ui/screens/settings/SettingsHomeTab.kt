package com.archivestream.tv.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.resolveLocalizedCuratedTitle
import com.archivestream.tv.ui.components.resolveLocalizedRailBadge
import com.archivestream.tv.ui.components.resolveLocalizedRailTitle
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.screens.home.HomeViewModel
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

internal fun LazyListScope.settingsHomeTabItems(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    item(key = "home_section") {
        SettingsHomeSection(uiState = uiState, viewModel = viewModel)
    }
}

@Composable
private fun SettingsHomeSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    val firstToggleFocusRequester = remember { FocusRequester() }

    SettingsCardSection(title = stringResource(R.string.settings_home_section)) {
        Text(
            text = stringResource(R.string.settings_home_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        HomeVisibilityChipsGrid(
            uiState = uiState,
            firstToggleFocusRequester = firstToggleFocusRequester,
            viewModel = viewModel
        )

        val orderedRails = uiState.orderedHomeRails
        if (orderedRails.size > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            HomeRailOrderSection(
                orderedRails = orderedRails,
                hasCustomOrder = uiState.preferences.homeRailOrder.isNotEmpty(),
                onResetOrder = {
                    runCatching { firstToggleFocusRequester.requestFocus() }
                    viewModel.resetHomeRailOrder()
                },
                onMoveUp = viewModel::moveHomeRailUp,
                onMoveDown = viewModel::moveHomeRailDown
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeVisibilityChipsGrid(
    uiState: SettingsUiState,
    firstToggleFocusRequester: FocusRequester,
    viewModel: SettingsViewModel
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HomeVisibilityToggleButton(
            label = stringResource(R.string.settings_home_favorites_local),
            visible = uiState.preferences.showLocalFavoritesOnHome,
            onClick = viewModel::toggleLocalFavoritesOnHome,
            modifier = Modifier.focusRequester(firstToggleFocusRequester)
        )

        if (uiState.preferences.iaUsername.isNotBlank()) {
            HomeVisibilityToggleButton(
                label = stringResource(R.string.settings_home_favorites_ia, uiState.preferences.iaUsername),
                visible = uiState.preferences.showPublicFavoritesOnHome,
                onClick = viewModel::togglePublicFavoritesOnHome
            )
        }

        HomeViewModel.CURATED_SPECS.forEach { spec ->
            val isVisible = spec.collectionId !in uiState.preferences.hiddenHomeCollectionIds
            HomeVisibilityToggleButton(
                label = resolveLocalizedCuratedTitle(spec.collectionId, spec.defaultTitle),
                visible = isVisible,
                onClick = { viewModel.toggleCuratedHomeCollection(spec.collectionId) }
            )
        }

        uiState.favoriteCollections.forEach { fav ->
            HomeVisibilityToggleButton(
                label = fav.title,
                visible = fav.showOnHome,
                onClick = { viewModel.toggleFavoriteCollectionOnHome(fav) }
            )
        }

        uiState.archiveLists.forEach { list ->
            HomeVisibilityToggleButton(
                label = stringResource(R.string.settings_home_ia_list, list.name),
                visible = list.homeRailKey !in uiState.preferences.hiddenHomeCollectionIds,
                onClick = { viewModel.toggleArchiveListOnHome(list) }
            )
        }
    }
}

@Composable
private fun HomeRailOrderSection(
    orderedRails: List<OrderedHomeRailOption>,
    hasCustomOrder: Boolean,
    onResetOrder: () -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit
) {
    HomeRailOrderHeader(hasCustomOrder = hasCustomOrder, onResetOrder = onResetOrder)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        orderedRails.forEachIndexed { idx, rail ->
            HomeRailOrderRow(
                position = idx + 1,
                rail = rail,
                canMoveUp = idx > 0,
                canMoveDown = idx < orderedRails.lastIndex,
                onMoveUp = { onMoveUp(rail.railKey) },
                onMoveDown = { onMoveDown(rail.railKey) }
            )
        }
    }
}

@Composable
private fun HomeRailOrderHeader(
    hasCustomOrder: Boolean,
    onResetOrder: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_home_order_title),
                style = MaterialTheme.typography.titleMedium,
                color = VaultPalette.ManilaFocus
            )
            Text(
                text = stringResource(R.string.settings_home_order_hint),
                style = MaterialTheme.typography.bodySmall,
                color = VaultPalette.MistSecondary
            )
        }
        if (hasCustomOrder) {
            Button(
                onClick = onResetOrder,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(
                    text = stringResource(R.string.settings_home_order_reset),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun HomeRailOrderRow(
    position: Int,
    rail: OrderedHomeRailOption,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val rowShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.InsetCornerRadius))
    val hairline = vaultHairlineColor()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(VaultPalette.RowBottom)
            .border(1.dp, hairline, rowShape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format("%02d", position),
                style = MaterialTheme.typography.labelLarge,
                color = VaultPalette.HighlightYellowBright
            )
            ScrollingText(
                text = resolveLocalizedRailTitle(rail.railKey, rail.title),
                style = MaterialTheme.typography.titleMedium,
                color = VaultPalette.ManilaFocus,
                focused = false,
                unfocusedMaxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = resolveLocalizedRailBadge(rail.railKey, rail.sourceBadge),
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.MistSecondary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeRailMoveButton(
                enabled = canMoveUp,
                icon = Icons.Rounded.ArrowUpward,
                contentDescription = stringResource(R.string.settings_home_order_up),
                onClick = onMoveUp
            )
            HomeRailMoveButton(
                enabled = canMoveDown,
                icon = Icons.Rounded.ArrowDownward,
                contentDescription = stringResource(R.string.settings_home_order_down),
                onClick = onMoveDown
            )
        }
    }
}

@Composable
private fun HomeRailMoveButton(
    enabled: Boolean,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Button(
        onClick = { if (enabled) onClick() },
        modifier = Modifier.alpha(if (enabled) 1f else 0.42f),
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(TvSpacing.IconCompact)
        )
    }
}
