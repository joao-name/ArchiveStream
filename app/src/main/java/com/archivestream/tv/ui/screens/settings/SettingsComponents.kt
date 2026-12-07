package com.archivestream.tv.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.AppThemeGroup
import com.archivestream.tv.ui.theme.VaultColorScheme
import com.archivestream.tv.ui.components.ScrollingText
import com.archivestream.tv.ui.components.primaryVaultButtonColors
import com.archivestream.tv.ui.components.secondaryVaultButtonColors
import com.archivestream.tv.ui.components.vaultButtonShape
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.components.vaultHairlineColor
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelInset
import com.archivestream.tv.ui.theme.bevelPanel
import com.archivestream.tv.ui.theme.colorSchemeFor

internal enum class SettingsTab {
    GENERAL,
    HOME,
    APPEARANCE,
    REMOTE,
    ABOUT
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun SettingsTabBar(
    selectedTab: SettingsTab,
    onSelectTab: (SettingsTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bevelInset(cornerRadius = VaultPalette.CardCornerRadius)
            .padding(4.dp)
            .focusRestorer(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsTab.entries.forEach { tab ->
            SettingsTabButton(
                tab = tab,
                selected = tab == selectedTab,
                onClick = { onSelectTab(tab) }
            )
        }
    }
}

@Composable
private fun RowScope.SettingsTabButton(
    tab: SettingsTab,
    selected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val tabShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.InsetCornerRadius))
    val (label, icon) = settingsTabMeta(tab)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .onFocusChanged { state -> isFocused = state.isFocused || state.hasFocus },
        shape = ClickableSurfaceDefaults.shape(shape = tabShape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f, pressedScale = 0.99f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) VaultPalette.BtnTop else VaultPalette.RowBottom,
            contentColor = if (selected) VaultPalette.HighlightYellowBright else VaultPalette.MistSecondary,
            focusedContainerColor = VaultPalette.HighlightYellow,
            focusedContentColor = VaultPalette.ManilaInk
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) VaultPalette.HighlightYellow else VaultPalette.SlateOutline
                ),
                shape = tabShape
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, VaultPalette.HighlightBorderLight),
                shape = tabShape
            )
        )
    ) {
        SettingsTabButtonContent(
            label = label,
            icon = icon,
            textColor = resolveTabTextColor(isFocused = isFocused, selected = selected),
            isFocused = isFocused
        )
    }
}

@Composable
private fun SettingsTabButtonContent(
    label: String,
    icon: ImageVector,
    textColor: Color,
    isFocused: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconStandard)
        )
        Spacer(modifier = Modifier.width(6.dp))
        ScrollingText(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = textColor,
            focused = isFocused,
            unfocusedMaxLines = 1
        )
    }
}

private fun resolveTabTextColor(isFocused: Boolean, selected: Boolean): Color = when {
    isFocused -> VaultPalette.ManilaInk
    selected -> VaultPalette.HighlightYellowBright
    else -> VaultPalette.MistSecondary
}

@Composable
private fun settingsTabMeta(tab: SettingsTab): Pair<String, ImageVector> = when (tab) {
    SettingsTab.GENERAL -> stringResource(R.string.settings_tab_general) to Icons.Rounded.Tune
    SettingsTab.HOME -> stringResource(R.string.settings_tab_home) to Icons.Rounded.Home
    SettingsTab.APPEARANCE -> stringResource(R.string.settings_tab_appearance) to Icons.Rounded.Palette
    SettingsTab.REMOTE -> stringResource(R.string.settings_tab_remote) to Icons.Rounded.SettingsRemote
    SettingsTab.ABOUT -> stringResource(R.string.settings_tab_about) to Icons.Rounded.Info
}

@Composable
internal fun themeGroupDisplayName(group: AppThemeGroup): String = when (group) {
    AppThemeGroup.CABLE_SATELLITE -> stringResource(R.string.theme_group_cable)
    AppThemeGroup.DVR_PPV -> stringResource(R.string.theme_group_dvr_ppv)
    AppThemeGroup.CRT_BROADCAST -> stringResource(R.string.theme_group_crt_broadcast)
    AppThemeGroup.OS_RETRO_DIGITAL -> stringResource(R.string.theme_group_os_retro)
}

@Composable
internal fun themeDisplayName(theme: AppTheme): String = when (theme) {
    AppTheme.CABO_90S -> stringResource(R.string.theme_cabo_90s)
    AppTheme.SATELLITE_2000 -> stringResource(R.string.theme_satellite_2000)
    AppTheme.TELETEXT_GREEN -> stringResource(R.string.theme_teletext_green)
    AppTheme.VHS_BLUE -> stringResource(R.string.theme_vhs_blue)
    AppTheme.CABLE_CRIMSON -> stringResource(R.string.theme_cable_crimson)
    AppTheme.PREVUE_CLASSIC -> stringResource(R.string.theme_prevue_classic)
    AppTheme.AMBER_STUDIO -> stringResource(R.string.theme_amber_studio)
    AppTheme.DIRECTV_HD_2008 -> stringResource(R.string.theme_directv_hd_2008)
    AppTheme.RCA_JADE_2004 -> stringResource(R.string.theme_rca_jade_2004)
    AppTheme.SAT_AQUA_2003 -> stringResource(R.string.theme_sat_aqua_2003)
    AppTheme.PROGRAM_GUIDE_2005 -> stringResource(R.string.theme_program_guide_2005)
    AppTheme.DTV_EMERALD_2000 -> stringResource(R.string.theme_dtv_emerald_2000)
    AppTheme.DTV_MIDNIGHT_2005 -> stringResource(R.string.theme_dtv_midnight_2005)
    AppTheme.TIVO_CLASSIC_2001 -> stringResource(R.string.theme_tivo_classic_2001)
    AppTheme.TIVO_STEEL_2001 -> stringResource(R.string.theme_tivo_steel_2001)
    AppTheme.SKY_BRASIL_2000 -> stringResource(R.string.theme_sky_brasil_2000)
    AppTheme.TVGUIDE_SILVER_2006 -> stringResource(R.string.theme_tvguide_silver_2006)
    AppTheme.WEBTV_DISH_2000 -> stringResource(R.string.theme_webtv_dish_2000)
    AppTheme.ULTIMATETV_SLATE_2002 -> stringResource(R.string.theme_ultimatetv_slate_2002)
    AppTheme.DTV_TIVO_PPV_2001 -> stringResource(R.string.theme_dtv_tivo_ppv_2001)
    AppTheme.MEDIA_CENTER_AERO -> stringResource(R.string.theme_media_center_aero)
    AppTheme.PPV_GOLD -> stringResource(R.string.theme_ppv_gold)
    AppTheme.FRUTIGER_AERO -> stringResource(R.string.theme_frutiger_aero)
    AppTheme.WMP_9 -> stringResource(R.string.theme_wmp_9)
    AppTheme.MPC_HC -> stringResource(R.string.theme_mpc_hc)
    AppTheme.GENX_SOFT_CLUB -> stringResource(R.string.theme_genx_soft_club)
    AppTheme.Y2K_CHROME -> stringResource(R.string.theme_y2k_chrome)
    AppTheme.MACOS_AQUA -> stringResource(R.string.theme_macos_aqua)
    AppTheme.WIN95 -> stringResource(R.string.theme_win95)
    AppTheme.SKEUOMORPHISM -> stringResource(R.string.theme_skeuomorphism)
}

@Composable
internal fun ThemeOptionCard(
    theme: AppTheme,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preview = colorSchemeFor(theme)
    val cardShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.CardCornerRadius))
    val hairline = vaultHairlineColor()

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape = cardShape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) VaultPalette.BtnTop else VaultPalette.RowBottom,
            contentColor = VaultPalette.ManilaFocus,
            focusedContainerColor = VaultPalette.HighlightYellow,
            focusedContentColor = VaultPalette.ManilaInk
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) VaultPalette.HighlightYellow else hairline
                ),
                shape = cardShape
            ),
            focusedBorder = Border(
                border = BorderStroke(2.dp, VaultPalette.HighlightBorderLight),
                shape = cardShape
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeCardHeaderRow(preview = preview, isLight = theme.isLight, selected = selected)
            ScrollingText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                focused = false,
                unfocusedMaxLines = 1
            )
            ScrollingText(
                text = theme.firmwareBadge,
                style = MaterialTheme.typography.labelMedium,
                focused = false,
                unfocusedMaxLines = 1
            )
        }
    }
}

@Composable
private fun ThemeCardHeaderRow(
    preview: VaultColorScheme,
    isLight: Boolean,
    selected: Boolean
) {
    val swatchShape = RoundedCornerShape(if (preview.isFlatTeletext) 0.dp else 4.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(preview.slateBackground, preview.panelTop, preview.highlightYellow).forEach { swatch ->
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(swatchShape)
                        .background(swatch)
                        .border(1.dp, preview.bevelLightTop, swatchShape)
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLight) {
                Text(
                    text = stringResource(R.string.theme_light_badge),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(TvSpacing.IconStandard)
                )
            }
        }
    }
}

@Composable
internal fun SettingsCardSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bevelPanel()
            .padding(TvSpacing.PanelPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = VaultPalette.ManilaFocus
        )
        content()
    }
}

@Composable
internal fun SelectableOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = vaultButtonShape(),
        colors = if (selected) primaryVaultButtonColors() else secondaryVaultButtonColors()
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = label)
    }
}

@Composable
internal fun HomeVisibilityToggleButton(
    label: String,
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = vaultButtonShape(),
        colors = if (visible) primaryVaultButtonColors() else secondaryVaultButtonColors()
    ) {
        Icon(
            imageVector = if (visible) Icons.Rounded.Check else Icons.Rounded.VisibilityOff,
            contentDescription = null,
            modifier = Modifier.size(TvSpacing.IconCompact)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label)
    }
}
