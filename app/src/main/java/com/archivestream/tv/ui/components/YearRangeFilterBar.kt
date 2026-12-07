package com.archivestream.tv.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.model.YearRangePreset
import com.archivestream.tv.ui.theme.VaultPalette

@Composable
fun YearRangeFilterBar(
    selectedPreset: YearRangePreset?,
    activeRange: YearRange,
    onSelectPreset: (YearRangePreset) -> Unit,
    onApplyCustomRange: (YearRange) -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
    onAfterSelect: () -> Unit = {}
) {
    var showCustomInputs by remember { mutableStateOf(false) }
    var fromText by remember(activeRange) { mutableStateOf(activeRange.startYear?.toString().orEmpty()) }
    var toText by remember(activeRange) { mutableStateOf(activeRange.endYear?.toString().orEmpty()) }

    val submitCustomRange = {
        onApplyCustomRange(YearRange(fromText.toIntOrNull(), toText.toIntOrNull()))
        showCustomInputs = false
        onAfterSelect()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showLabel) {
                Text(
                    text = stringResource(R.string.filter_section_period),
                    style = MaterialTheme.typography.labelMedium,
                    color = VaultPalette.MistSecondary
                )
            }
            YearPresetChipsRow(
                selectedPreset = selectedPreset,
                activeRange = activeRange,
                showCustomInputs = showCustomInputs,
                onSelectPreset = { preset ->
                    showCustomInputs = false
                    onSelectPreset(preset)
                    onAfterSelect()
                },
                onToggleCustom = { showCustomInputs = !showCustomInputs },
                modifier = Modifier.weight(1f)
            )
        }

        if (showCustomInputs) {
            YearCustomInputsRow(
                fromText = fromText,
                toText = toText,
                onFromChanged = { fromText = it.filter(Char::isDigit).take(4) },
                onToChanged = { toText = it.filter(Char::isDigit).take(4) },
                onSubmit = submitCustomRange
            )
        }
    }
}

@Composable
private fun YearPresetChipsRow(
    selectedPreset: YearRangePreset?,
    activeRange: YearRange,
    showCustomInputs: Boolean,
    onSelectPreset: (YearRangePreset) -> Unit,
    onToggleCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCustomActive = showCustomInputs || (selectedPreset == null && activeRange.isActive)
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(YearRangePreset.entries) { preset ->
            val isSelected = !showCustomInputs && selectedPreset == preset
            YearChipButton(
                label = presetLabel(preset),
                selected = isSelected,
                onClick = { onSelectPreset(preset) }
            )
        }
        item {
            YearChipButton(
                label = stringResource(R.string.filter_year_custom),
                selected = isCustomActive,
                onClick = onToggleCustom
            )
        }
    }
}

@Composable
private fun YearChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = vaultButtonShape(),
        colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun YearCustomInputsRow(
    fromText: String,
    toText: String,
    onFromChanged: (String) -> Unit,
    onToChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TvVaultTextField(
            value = fromText,
            onValueChange = onFromChanged,
            placeholder = stringResource(R.string.filter_year_from),
            imeAction = ImeAction.Next,
            modifier = Modifier.width(120.dp)
        )
        TvVaultTextField(
            value = toText,
            onValueChange = onToChanged,
            placeholder = stringResource(R.string.filter_year_to),
            imeAction = ImeAction.Done,
            onSubmit = onSubmit,
            modifier = Modifier.width(120.dp)
        )
        Button(
            onClick = onSubmit,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Text(
                text = stringResource(R.string.filter_year_apply),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun yearRangePresetLabel(preset: YearRangePreset): String = when (preset) {
    YearRangePreset.ALL -> stringResource(R.string.filter_year_all)
    YearRangePreset.PRE_1970 -> stringResource(R.string.filter_year_pre70)
    YearRangePreset.SEVENTIES -> stringResource(R.string.filter_year_70s)
    YearRangePreset.EIGHTIES -> stringResource(R.string.filter_year_80s)
    YearRangePreset.NINETIES -> stringResource(R.string.filter_year_90s)
    YearRangePreset.TWO_THOUSANDS_PLUS -> stringResource(R.string.filter_year_2000s)
}

@Composable
private fun presetLabel(preset: YearRangePreset): String = yearRangePresetLabel(preset)
