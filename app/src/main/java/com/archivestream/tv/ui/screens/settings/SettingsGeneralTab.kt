package com.archivestream.tv.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.ui.components.TvVaultTextField
import com.archivestream.tv.ui.components.compactVaultButtonPadding
import com.archivestream.tv.ui.components.compactVaultButtonScale
import com.archivestream.tv.ui.components.ghostVaultButtonColors
import com.archivestream.tv.ui.components.ghostVaultButtonShape
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.theme.VaultPalette

internal fun LazyListScope.settingsGeneralTabItems(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    item(key = "username_section") {
        SettingsUsernameSection(
            usernameDraft = uiState.usernameDraft,
            savedUsername = uiState.preferences.iaUsername,
            onUsernameDraftChanged = viewModel::onUsernameDraftChanged,
            onSaveUsername = viewModel::saveUsername,
            onClearUsername = viewModel::clearUsername
        )
    }

    item(key = "app_language_section") {
        SettingsAppLanguageSection(
            selectedLanguage = uiState.preferences.appLanguage,
            onSelectLanguage = viewModel::selectAppLanguage
        )
    }

    item(key = "autoplay_next_section") {
        SettingsAutoPlayNextSection(
            autoPlayNextEnabled = uiState.preferences.autoPlayNextEnabled,
            onSetAutoPlayNextEnabled = viewModel::setAutoPlayNextEnabled
        )
    }
}

@Composable
private fun SettingsUsernameSection(
    usernameDraft: String,
    savedUsername: String,
    onUsernameDraftChanged: (String) -> Unit,
    onSaveUsername: () -> Unit,
    onClearUsername: () -> Unit
) {
    val saveUsernameFocusRequester = remember { FocusRequester() }
    val showClearButton = savedUsername.isNotEmpty() || usernameDraft.isNotEmpty()

    SettingsCardSection(title = stringResource(R.string.settings_username_section)) {
        Text(
            text = stringResource(R.string.settings_username_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TvVaultTextField(
                value = usernameDraft,
                onValueChange = onUsernameDraftChanged,
                placeholder = "archive_user",
                imeAction = ImeAction.Done,
                onSubmit = onSaveUsername,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = onSaveUsername,
                modifier = Modifier.focusRequester(saveUsernameFocusRequester),
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors()
            ) {
                Text(text = stringResource(R.string.settings_save_username))
            }

            if (showClearButton) {
                Button(
                    onClick = {
                        runCatching { saveUsernameFocusRequester.requestFocus() }
                        onClearUsername()
                    },
                    shape = ghostVaultButtonShape(),
                    colors = ghostVaultButtonColors(),
                    scale = compactVaultButtonScale(),
                    contentPadding = compactVaultButtonPadding()
                ) {
                    Text(text = stringResource(R.string.settings_clear_username))
                }
            }
        }
    }
}

@Composable
private fun SettingsAppLanguageSection(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    SettingsCardSection(title = stringResource(R.string.settings_language_section)) {
        Text(
            text = stringResource(R.string.settings_language_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectableOptionButton(
                label = stringResource(R.string.settings_lang_system),
                selected = selectedLanguage == AppLanguage.SYSTEM,
                onClick = { onSelectLanguage(AppLanguage.SYSTEM) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_lang_en),
                selected = selectedLanguage == AppLanguage.ENGLISH,
                onClick = { onSelectLanguage(AppLanguage.ENGLISH) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_lang_pt),
                selected = selectedLanguage == AppLanguage.PORTUGUESE,
                onClick = { onSelectLanguage(AppLanguage.PORTUGUESE) }
            )
        }
    }
}

@Composable
private fun SettingsAutoPlayNextSection(
    autoPlayNextEnabled: Boolean,
    onSetAutoPlayNextEnabled: (Boolean) -> Unit
) {
    SettingsCardSection(title = stringResource(R.string.settings_autoplay_next_section)) {
        Text(
            text = stringResource(R.string.settings_autoplay_next_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = VaultPalette.MistSecondary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SelectableOptionButton(
                label = stringResource(R.string.settings_autoplay_next_on),
                selected = autoPlayNextEnabled,
                onClick = { onSetAutoPlayNextEnabled(true) }
            )
            SelectableOptionButton(
                label = stringResource(R.string.settings_autoplay_next_off),
                selected = !autoPlayNextEnabled,
                onClick = { onSetAutoPlayNextEnabled(false) }
            )
        }
    }
}
