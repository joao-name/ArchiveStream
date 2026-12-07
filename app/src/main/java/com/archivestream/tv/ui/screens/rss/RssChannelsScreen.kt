package com.archivestream.tv.ui.screens.rss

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.TvVaultTextField
import com.archivestream.tv.ui.components.VaultStateCard
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

@Composable
fun RssChannelsScreen(
    viewModel: RssChannelsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
        item { RssHeaderSection() }
        item {
            RssInputSection(
                inputValue = uiState.inputUrlOrCollection,
                hasError = uiState.errorMessage,
                onInputChanged = viewModel::onInputChanged,
                onSubmit = viewModel::addFromInput
            )
        }
        item {
            RssSuggestionsSection(
                savedChannels = uiState.savedChannels,
                onAddSuggested = viewModel::addSuggested
            )
        }
        item {
            Text(
                text = stringResource(R.string.rss_saved_section),
                style = MaterialTheme.typography.headlineMedium,
                color = VaultPalette.ManilaFocus
            )
        }
        if (uiState.savedChannels.isEmpty()) {
            item { VaultStateCard(text = stringResource(R.string.rss_saved_empty)) }
        } else {
            items(items = uiState.savedChannels, key = { it.id }) { channel ->
                RssSavedChannelRow(
                    channel = channel,
                    onRemove = { viewModel.removeChannel(channel.id) }
                )
            }
        }
    }
}

@Composable
private fun RssHeaderSection() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.rss_title),
            style = MaterialTheme.typography.headlineLarge,
            color = VaultPalette.ManilaFocus
        )
        Text(
            text = stringResource(R.string.rss_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = VaultPalette.MistSecondary
        )
    }
}

@Composable
private fun RssInputSection(
    inputValue: String,
    hasError: Boolean,
    onInputChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TvVaultTextField(
            value = inputValue,
            onValueChange = onInputChanged,
            placeholder = stringResource(R.string.rss_input_label),
            imeAction = ImeAction.Done,
            onSubmit = onSubmit,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onSubmit,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors()
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(TvSpacing.IconStandard))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.rss_add_button))
        }
    }
    if (hasError) {
        Text(
            text = stringResource(R.string.rss_invalid_error),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.AlertCoral,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun RssSuggestionsSection(
    savedChannels: List<RssChannel>,
    onAddSuggested: (SuggestedRssFeed) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.rss_suggestions_section),
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(RssChannelsViewModel.SUGGESTIONS, key = { it.feedUrl }) { suggestion ->
                val alreadyAdded = savedChannels.any { it.feedUrl == suggestion.feedUrl }
                RssSuggestionChip(
                    suggestion = suggestion,
                    alreadyAdded = alreadyAdded,
                    onClick = { if (!alreadyAdded) onAddSuggested(suggestion) }
                )
            }
        }
    }
}

@Composable
private fun RssSuggestionChip(
    suggestion: SuggestedRssFeed,
    alreadyAdded: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = ghostVaultButtonShape(),
        colors = if (alreadyAdded) ghostVaultButtonColors() else primaryVaultButtonColors()
    ) {
        Icon(
            imageVector = if (alreadyAdded) Icons.Rounded.Check else Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconStandard)
        )
        Spacer(modifier = Modifier.width(8.dp))
        val displayTitle = suggestion.titleRes?.let { stringResource(it) } ?: suggestion.title
        Text(text = displayTitle)
    }
}

@Composable
private fun RssSavedChannelRow(
    channel: RssChannel,
    onRemove: () -> Unit
) {
    val rowShape = RoundedCornerShape(vaultEffectiveRadius(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(VaultPalette.SlateSurface)
            .border(1.dp, vaultHairlineColor(), rowShape)
            .padding(horizontal = TvSpacing.RowPaddingH, vertical = TvSpacing.RowPaddingV),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ScrollingText(
                text = channel.title,
                style = MaterialTheme.typography.titleLarge,
                color = VaultPalette.ManilaFocus,
                focused = false,
                unfocusedMaxLines = 1
            )
            ScrollingText(
                text = channel.feedUrl,
                style = MaterialTheme.typography.labelMedium,
                color = VaultPalette.MistSecondary,
                focused = false,
                unfocusedMaxLines = 1
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(
            onClick = onRemove,
            shape = ghostVaultButtonShape(),
            colors = ghostVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.rss_remove_button), style = MaterialTheme.typography.labelMedium)
        }
    }
}
