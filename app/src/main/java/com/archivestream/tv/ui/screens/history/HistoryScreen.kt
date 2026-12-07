package com.archivestream.tv.ui.screens.history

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.ui.components.ArchiveMediaCard
import com.archivestream.tv.ui.components.VaultStateCard
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onContinueWatching: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val completedBadge = stringResource(R.string.history_completed_badge)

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
            HistoryHeaderRow(
                hasItems = uiState.allPlayed.isNotEmpty(),
                onClearHistory = viewModel::clearHistory
            )
        }

        if (uiState.allPlayed.isEmpty()) {
            item { VaultStateCard(text = stringResource(R.string.history_empty)) }
            return@LazyColumn
        }
        if (uiState.inProgress.isNotEmpty()) {
            item {
                HistoryRailSection(
                    title = stringResource(R.string.history_in_progress),
                    items = uiState.inProgress,
                    keyPrefix = "hist_prog_",
                    badgeSelector = { item -> formatClock(item.positionMs) },
                    progressSelector = { item -> item.progressFraction },
                    onCardClick = onContinueWatching
                )
            }
        }
        item {
            HistoryRailSection(
                title = stringResource(R.string.history_played),
                items = uiState.allPlayed,
                keyPrefix = "hist_all_",
                badgeSelector = { item -> resolveHistoryBadge(item, completedBadge) },
                progressSelector = { item -> resolveHistoryProgress(item) },
                onCardClick = onOpenDetails
            )
        }
    }
}

private fun resolveHistoryBadge(item: PlaybackHistoryItem, completedBadge: String): String =
    if (item.isCompleted) completedBadge else formatClock(item.positionMs)

private fun resolveHistoryProgress(item: PlaybackHistoryItem): Float =
    if (item.isCompleted) 1f else item.progressFraction

@Composable
private fun HistoryHeaderRow(
    hasItems: Boolean,
    onClearHistory: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.history_title),
            style = MaterialTheme.typography.headlineLarge,
            color = VaultPalette.ManilaFocus
        )
        if (hasItems) {
            Button(
                onClick = onClearHistory,
                shape = ghostVaultButtonShape(),
                colors = ghostVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconCompact)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.history_clear), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun HistoryRailSection(
    title: String,
    items: List<PlaybackHistoryItem>,
    keyPrefix: String,
    badgeSelector: (PlaybackHistoryItem) -> String,
    progressSelector: (PlaybackHistoryItem) -> Float,
    onCardClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .focusRestorer(),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(TvSpacing.CardGap)
        ) {
            items(items = items, key = { "$keyPrefix${it.identifier}" }) { item ->
                ArchiveMediaCard(
                    item = item.toSummary(badgeSelector(item)),
                    progressFraction = progressSelector(item),
                    onClick = { onCardClick(item.identifier) }
                )
            }
        }
    }
}

private fun formatClock(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L)) / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format("%02d:%02d", min, sec)
}
