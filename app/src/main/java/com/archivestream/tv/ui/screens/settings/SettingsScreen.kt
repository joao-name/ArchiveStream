package com.archivestream.tv.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.ui.components.VaultChipBadge
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(SettingsTab.GENERAL) }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedTab) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = 24.dp,
                end = TvSpacing.OverscanHorizontal,
                top = TvSpacing.OverscanVertical
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsHeaderRow(appTheme = uiState.preferences.appTheme)

        SettingsTabBar(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it }
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = TvSpacing.OverscanVertical),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            when (selectedTab) {
                SettingsTab.GENERAL -> settingsGeneralTabItems(uiState, viewModel)
                SettingsTab.HOME -> settingsHomeTabItems(uiState, viewModel)
                SettingsTab.APPEARANCE -> settingsAppearanceTabItems(uiState, viewModel)
                SettingsTab.REMOTE -> settingsRemoteTabItems(uiState, viewModel)
                SettingsTab.ABOUT -> settingsAboutTabItems(uiState, viewModel)
            }
        }
    }
}

@Composable
private fun SettingsHeaderRow(appTheme: AppTheme) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            color = VaultPalette.HighlightYellowBright
        )

        VaultChipBadge(
            text = "${themeDisplayName(appTheme)} · ${appTheme.firmwareBadge}",
            subtle = true
        )
    }
}
