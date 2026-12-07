package com.archivestream.tv.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.FilterFacetOptions
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.model.YearRangePreset
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelPanel

private data class LanguageChipOption(
    val solrValue: String,
    val shortLabelRes: Int
)

private val LANGUAGE_OPTIONS = listOf(
    LanguageChipOption("", R.string.filter_lang_short_all),
    LanguageChipOption("Portuguese", R.string.filter_lang_short_pt),
    LanguageChipOption("English", R.string.filter_lang_short_en),
    LanguageChipOption("Spanish", R.string.filter_lang_short_es),
    LanguageChipOption("French", R.string.filter_lang_short_fr),
    LanguageChipOption("Japanese", R.string.filter_lang_short_ja)
)

private enum class FacetTab {
    SUBJECTS,
    CREATORS,
    COLLECTIONS
}

private data class ActiveFilterChipItem(
    val key: String,
    val label: String,
    val onRemove: () -> Unit
)

/**
 * Faixa horizontal compacta exibindo filtros ativos e permitindo remoção em 1 clique
 * sem precisar reabrir o painel completo.
 */
@Composable
fun ActiveFiltersStrip(
    filters: MediaFilterCriteria,
    selectedYearPreset: YearRangePreset?,
    onClearMediaKind: () -> Unit,
    onClearLanguage: () -> Unit,
    onClearYearRange: () -> Unit,
    onClearCollection: () -> Unit,
    onClearSubject: () -> Unit,
    onClearCreator: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
    textFilter: String = "",
    onClearTextFilter: (() -> Unit)? = null
) {
    val chips = buildActiveFilterChips(
        filters = filters,
        selectedYearPreset = selectedYearPreset,
        textFilter = textFilter,
        onClearTextFilter = onClearTextFilter,
        onClearMediaKind = onClearMediaKind,
        onClearLanguage = onClearLanguage,
        onClearYearRange = onClearYearRange,
        onClearCollection = onClearCollection,
        onClearSubject = onClearSubject,
        onClearCreator = onClearCreator
    )
    if (chips.isEmpty()) return

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(chips, key = { it.key }) { chip ->
            ActiveFilterChipButton(chip = chip)
        }
        if (chips.size >= 2) {
            item(key = "active_clear_all") {
                ClearAllFiltersChipButton(onClick = onClearAll)
            }
        }
    }
}

@Composable
private fun buildActiveFilterChips(
    filters: MediaFilterCriteria,
    selectedYearPreset: YearRangePreset?,
    textFilter: String,
    onClearTextFilter: (() -> Unit)?,
    onClearMediaKind: () -> Unit,
    onClearLanguage: () -> Unit,
    onClearYearRange: () -> Unit,
    onClearCollection: () -> Unit,
    onClearSubject: () -> Unit,
    onClearCreator: () -> Unit
): List<ActiveFilterChipItem> {
    val chips = mutableListOf<ActiveFilterChipItem>()
    if (textFilter.isNotBlank() && onClearTextFilter != null) {
        chips += ActiveFilterChipItem(
            key = "active_text",
            label = stringResource(R.string.filter_active_text_chip, textFilter.trim()),
            onRemove = onClearTextFilter
        )
    }
    mediaKindChipOrNull(filters.mediaKind, onClearMediaKind)?.let(chips::add)
    languageChipOrNull(filters.language, onClearLanguage)?.let(chips::add)
    yearChipOrNull(filters.yearRange, selectedYearPreset, onClearYearRange)?.let(chips::add)
    if (filters.collection.isNotBlank()) {
        chips += ActiveFilterChipItem(
            key = "active_collection",
            label = stringResource(
                R.string.filter_active_collection_chip,
                ArchiveMetadataSanitizer.humanizeCollectionLabel(filters.collection)
            ),
            onRemove = onClearCollection
        )
    }
    if (filters.subject.isNotBlank()) {
        chips += ActiveFilterChipItem(
            key = "active_subject",
            label = stringResource(R.string.filter_active_subject_chip, filters.subject.trim()),
            onRemove = onClearSubject
        )
    }
    if (filters.creator.isNotBlank()) {
        chips += ActiveFilterChipItem(
            key = "active_creator",
            label = stringResource(R.string.filter_active_creator_chip, filters.creator.trim()),
            onRemove = onClearCreator
        )
    }
    return chips
}

@Composable
private fun mediaKindChipOrNull(
    mediaKind: MediaKind?,
    onClearMediaKind: () -> Unit
): ActiveFilterChipItem? = when (mediaKind) {
    MediaKind.VIDEO -> ActiveFilterChipItem(
        key = "active_kind",
        label = stringResource(R.string.filter_type_video),
        onRemove = onClearMediaKind
    )
    MediaKind.AUDIO -> ActiveFilterChipItem(
        key = "active_kind",
        label = stringResource(R.string.filter_type_audio),
        onRemove = onClearMediaKind
    )
    else -> null
}

@Composable
private fun languageChipOrNull(
    language: String,
    onClearLanguage: () -> Unit
): ActiveFilterChipItem? {
    if (language.isBlank()) return null
    val langShort = when (language.trim().lowercase()) {
        "portuguese" -> stringResource(R.string.filter_lang_short_pt)
        "english" -> stringResource(R.string.filter_lang_short_en)
        "spanish" -> stringResource(R.string.filter_lang_short_es)
        "french" -> stringResource(R.string.filter_lang_short_fr)
        "japanese" -> stringResource(R.string.filter_lang_short_ja)
        else -> language.trim()
    }
    return ActiveFilterChipItem(
        key = "active_lang",
        label = "${stringResource(R.string.filter_section_language)}: $langShort",
        onRemove = onClearLanguage
    )
}

@Composable
private fun yearChipOrNull(
    yearRange: YearRange,
    selectedYearPreset: YearRangePreset?,
    onClearYearRange: () -> Unit
): ActiveFilterChipItem? {
    if (!yearRange.isActive) return null
    val yearLabel = if (selectedYearPreset != null && selectedYearPreset != YearRangePreset.ALL) {
        yearRangePresetLabel(selectedYearPreset)
    } else {
        val from = yearRange.startYear?.toString() ?: "…"
        val to = yearRange.endYear?.toString() ?: "…"
        "$from–$to"
    }
    return ActiveFilterChipItem(key = "active_year", label = yearLabel, onRemove = onClearYearRange)
}

@Composable
private fun ActiveFilterChipButton(chip: ActiveFilterChipItem) {
    Button(
        onClick = chip.onRemove,
        shape = vaultButtonShape(),
        colors = secondaryVaultButtonColors(),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Text(text = chip.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(imageVector = Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun ClearAllFiltersChipButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = ghostVaultButtonShape(),
        colors = ghostVaultButtonColors(contentColor = VaultPalette.MistSecondary),
        scale = compactVaultButtonScale(),
        contentPadding = compactVaultButtonPadding()
    ) {
        Text(
            text = stringResource(R.string.filter_clear_all),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1
        )
    }
}

/**
 * Painel retrátil de filtros avançados otimizado para D-Pad (10-Foot UI):
 * - Opções de 1 clique visíveis imediatamente com rótulos claros (Tipo, Idioma, Período).
 * - Facetas dinâmicas unificadas em seletor por abas (Assuntos, Criadores, Coleções).
 * - Campos de texto avançados recolhidos atrás de "Mais filtros (texto)".
 * - Recolhe automaticamente após aplicar qualquer filtro.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaFiltersPanel(
    filters: MediaFilterCriteria,
    selectedYearPreset: YearRangePreset?,
    showCollectionField: Boolean,
    availableFacets: FilterFacetOptions = FilterFacetOptions(),
    onSelectMediaKind: (MediaKind?) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectYearPreset: (YearRangePreset) -> Unit,
    onApplyCustomYearRange: (YearRange) -> Unit,
    onCollectionChanged: (String) -> Unit,
    onSubjectChanged: (String) -> Unit,
    onCreatorChanged: (String) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    firstControlFocusRequester: FocusRequester? = null,
    onCollapseAfterApply: () -> Unit = {},
    onClose: () -> Unit = onCollapseAfterApply
) {
    val hasPrefilledText = hasPrefilledTextFilters(filters, showCollectionField)
    var showTextFilters by rememberSaveable(hasPrefilledText) { mutableStateOf(hasPrefilledText) }

    val availableTabs = remember(availableFacets, showCollectionField) {
        resolveAvailableFacetTabs(availableFacets, showCollectionField)
    }
    var selectedFacetTab by rememberSaveable { mutableStateOf(FacetTab.SUBJECTS) }
    val activeFacetTab = availableTabs.firstOrNull { it == selectedFacetTab } ?: availableTabs.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .bevelPanel(cornerRadius = 12.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MediaKindSelectorRow(
                selectedKind = filters.mediaKind,
                firstControlFocusRequester = firstControlFocusRequester,
                onSelect = { kind ->
                    onSelectMediaKind(kind)
                    onCollapseAfterApply()
                }
            )
            LanguageSelectorRow(
                selectedLanguage = filters.language,
                onSelect = { lang ->
                    onSelectLanguage(lang)
                    onCollapseAfterApply()
                }
            )
        }

        YearRangeFilterBar(
            selectedPreset = selectedYearPreset,
            activeRange = filters.yearRange,
            onSelectPreset = onSelectYearPreset,
            onApplyCustomRange = onApplyCustomYearRange,
            onAfterSelect = onCollapseAfterApply
        )

        if (activeFacetTab != null) {
            FacetSelectorSection(
                availableTabs = availableTabs,
                activeFacetTab = activeFacetTab,
                availableFacets = availableFacets,
                filters = filters,
                onSelectTab = { selectedFacetTab = it },
                onSelectFacetValue = { value ->
                    applyFacetSelection(
                        tab = activeFacetTab,
                        value = value,
                        filters = filters,
                        onSubjectChanged = onSubjectChanged,
                        onCreatorChanged = onCreatorChanged,
                        onCollectionChanged = onCollectionChanged
                    )
                    onApply()
                    onCollapseAfterApply()
                }
            )
        }

        AnimatedVisibility(visible = showTextFilters) {
            TextFiltersRow(
                filters = filters,
                showCollectionField = showCollectionField,
                onCollectionChanged = onCollectionChanged,
                onSubjectChanged = onSubjectChanged,
                onCreatorChanged = onCreatorChanged,
                onApplyAndCollapse = {
                    onApply()
                    onCollapseAfterApply()
                }
            )
        }

        FiltersFooterRow(
            showTextFilters = showTextFilters,
            isFiltersActive = filters.isActive,
            onToggleTextFilters = { showTextFilters = !showTextFilters },
            onClearAll = {
                onClear()
                onCollapseAfterApply()
            },
            onClose = onClose
        )
    }
}

private fun hasPrefilledTextFilters(filters: MediaFilterCriteria, showCollectionField: Boolean): Boolean =
    filters.subject.isNotBlank() ||
        filters.creator.isNotBlank() ||
        (showCollectionField && filters.collection.isNotBlank())

private fun resolveAvailableFacetTabs(
    availableFacets: FilterFacetOptions,
    showCollectionField: Boolean
): List<FacetTab> = buildList {
    if (availableFacets.subjects.isNotEmpty()) add(FacetTab.SUBJECTS)
    if (availableFacets.creators.isNotEmpty()) add(FacetTab.CREATORS)
    if (showCollectionField && availableFacets.collections.isNotEmpty()) add(FacetTab.COLLECTIONS)
}

private fun applyFacetSelection(
    tab: FacetTab,
    value: String,
    filters: MediaFilterCriteria,
    onSubjectChanged: (String) -> Unit,
    onCreatorChanged: (String) -> Unit,
    onCollectionChanged: (String) -> Unit
) {
    val current = when (tab) {
        FacetTab.SUBJECTS -> filters.subject
        FacetTab.CREATORS -> filters.creator
        FacetTab.COLLECTIONS -> filters.collection
    }
    val next = if (current.equals(value, ignoreCase = true)) "" else value
    when (tab) {
        FacetTab.SUBJECTS -> onSubjectChanged(next)
        FacetTab.CREATORS -> onCreatorChanged(next)
        FacetTab.COLLECTIONS -> onCollectionChanged(next)
    }
}

@Composable
private fun MediaKindSelectorRow(
    selectedKind: MediaKind?,
    firstControlFocusRequester: FocusRequester?,
    onSelect: (MediaKind?) -> Unit
) {
    val options = listOf(
        null to R.string.filter_type_all,
        MediaKind.VIDEO to R.string.filter_type_video,
        MediaKind.AUDIO to R.string.filter_type_audio
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.filter_section_type),
            style = MaterialTheme.typography.labelMedium,
            color = VaultPalette.MistSecondary
        )
        options.forEachIndexed { idx, (kind, labelRes) ->
            val selected = selectedKind == kind
            val buttonMod = if (idx == 0 && firstControlFocusRequester != null) {
                Modifier.focusRequester(firstControlFocusRequester)
            } else {
                Modifier
            }
            Button(
                onClick = { onSelect(kind) },
                modifier = buttonMod,
                shape = vaultButtonShape(),
                colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = stringResource(labelRes), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun LanguageSelectorRow(
    selectedLanguage: String,
    onSelect: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.filter_section_language),
            style = MaterialTheme.typography.labelMedium,
            color = VaultPalette.MistSecondary
        )
        LANGUAGE_OPTIONS.forEach { opt ->
            val selected = selectedLanguage.equals(opt.solrValue, ignoreCase = true)
            Button(
                onClick = { onSelect(opt.solrValue) },
                shape = vaultButtonShape(),
                colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(
                    text = stringResource(opt.shortLabelRes),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FacetSelectorSection(
    availableTabs: List<FacetTab>,
    activeFacetTab: FacetTab,
    availableFacets: FilterFacetOptions,
    filters: MediaFilterCriteria,
    onSelectTab: (FacetTab) -> Unit,
    onSelectFacetValue: (String) -> Unit
) {
    val facetOptions = when (activeFacetTab) {
        FacetTab.SUBJECTS -> availableFacets.subjects
        FacetTab.CREATORS -> availableFacets.creators
        FacetTab.COLLECTIONS -> availableFacets.collections
    }
    val selectedFacetValue = when (activeFacetTab) {
        FacetTab.SUBJECTS -> filters.subject
        FacetTab.CREATORS -> filters.creator
        FacetTab.COLLECTIONS -> filters.collection
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableTabs.forEach { tab ->
                val isTabSelected = tab == activeFacetTab
                Button(
                    onClick = { onSelectTab(tab) },
                    shape = vaultButtonShape(),
                    colors = if (isTabSelected) primaryVaultButtonColors() else ghostVaultButtonColors(),
                    scale = compactVaultButtonScale(),
                    contentPadding = compactVaultButtonPadding()
                ) {
                    Text(
                        text = facetTabLabel(tab, availableFacets),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
        FacetChipRow(
            tabKey = activeFacetTab.name,
            options = facetOptions,
            selectedValue = selectedFacetValue,
            onSelect = onSelectFacetValue
        )
    }
}

@Composable
private fun facetTabLabel(tab: FacetTab, availableFacets: FilterFacetOptions): String = when (tab) {
    FacetTab.SUBJECTS -> stringResource(R.string.filter_facet_tab_subjects, availableFacets.subjects.size)
    FacetTab.CREATORS -> stringResource(R.string.filter_facet_tab_creators, availableFacets.creators.size)
    FacetTab.COLLECTIONS -> stringResource(R.string.filter_facet_tab_collections, availableFacets.collections.size)
}

@Composable
private fun TextFiltersRow(
    filters: MediaFilterCriteria,
    showCollectionField: Boolean,
    onCollectionChanged: (String) -> Unit,
    onSubjectChanged: (String) -> Unit,
    onCreatorChanged: (String) -> Unit,
    onApplyAndCollapse: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showCollectionField) {
            TvVaultTextField(
                value = filters.collection,
                onValueChange = onCollectionChanged,
                placeholder = stringResource(R.string.filter_collection_hint),
                imeAction = ImeAction.Search,
                onSubmit = onApplyAndCollapse,
                modifier = Modifier.weight(1f)
            )
        }
        TvVaultTextField(
            value = filters.subject,
            onValueChange = onSubjectChanged,
            placeholder = stringResource(R.string.filter_subject_hint),
            imeAction = ImeAction.Search,
            onSubmit = onApplyAndCollapse,
            modifier = Modifier.weight(1f)
        )
        TvVaultTextField(
            value = filters.creator,
            onValueChange = onCreatorChanged,
            placeholder = stringResource(R.string.filter_creator_hint),
            imeAction = ImeAction.Search,
            onSubmit = onApplyAndCollapse,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onApplyAndCollapse,
            shape = vaultButtonShape(),
            colors = primaryVaultButtonColors(),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.filter_apply), style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun FiltersFooterRow(
    showTextFilters: Boolean,
    isFiltersActive: Boolean,
    onToggleTextFilters: () -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onToggleTextFilters,
            shape = ghostVaultButtonShape(),
            colors = ghostVaultButtonColors(contentColor = VaultPalette.MistSecondary),
            scale = compactVaultButtonScale(),
            contentPadding = compactVaultButtonPadding()
        ) {
            Text(
                text = stringResource(if (showTextFilters) R.string.filter_hide_text else R.string.filter_more_text),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isFiltersActive) {
                Button(
                    onClick = onClearAll,
                    shape = ghostVaultButtonShape(),
                    colors = ghostVaultButtonColors(),
                    scale = compactVaultButtonScale(),
                    contentPadding = compactVaultButtonPadding()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(TvSpacing.IconCompact)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.filter_clear_all),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
            Button(
                onClick = onClose,
                shape = vaultButtonShape(),
                colors = primaryVaultButtonColors(),
                scale = compactVaultButtonScale(),
                contentPadding = compactVaultButtonPadding()
            ) {
                Text(text = stringResource(R.string.filter_done), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun FacetChipRow(
    tabKey: String,
    options: List<String>,
    selectedValue: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .focusRestorer(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(options, key = { "${tabKey}_$it" }) { option ->
            FacetChipButton(
                option = option,
                selected = selectedValue.equals(option, ignoreCase = true),
                onClick = { onSelect(option) }
            )
        }
    }
}

@Composable
private fun FacetChipButton(
    option: String,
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
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconCompact)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(text = option, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}
