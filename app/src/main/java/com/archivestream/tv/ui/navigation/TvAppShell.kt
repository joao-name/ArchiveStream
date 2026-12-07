package com.archivestream.tv.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.ui.components.vaultEffectiveRadius
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelPanel
import kotlinx.coroutines.delay

enum class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home),
    SEARCH("search", R.string.nav_search, Icons.Rounded.Search),
    FAVORITES("favorites", R.string.nav_favorites, Icons.Rounded.Bookmark),
    HISTORY("history", R.string.nav_history, Icons.Rounded.History),
    RSS("rss", R.string.nav_rss, Icons.Rounded.RssFeed),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Settings)
}

@Composable
fun TvAppShell(
    currentRoute: String?,
    showSideRail: Boolean,
    isSplashActive: Boolean = false,
    onSelectDestination: (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit
) {
    var railCanFocus by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    var pendingMoveFocusTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(isSplashActive) {
        if (isSplashActive) {
            railCanFocus = false
            return@LaunchedEffect
        }
        delay(250L)
        railCanFocus = true
    }

    LaunchedEffect(pendingMoveFocusTick) {
        if (pendingMoveFocusTick <= 0) return@LaunchedEffect
        delay(100L)
        runCatching { focusManager.moveFocus(FocusDirection.Right) }
        pendingMoveFocusTick = 0
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(VaultPalette.SlateBackground)
    ) {
        if (showSideRail) {
            TvNavigationSidebar(
                currentRoute = currentRoute,
                railCanFocus = railCanFocus,
                onSelectDestination = { destination ->
                    onSelectDestination(destination)
                    pendingMoveFocusTick++
                }
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            content()
        }
    }
}

@Composable
private fun TvNavigationSidebar(
    currentRoute: String?,
    railCanFocus: Boolean,
    onSelectDestination: (TopLevelDestination) -> Unit
) {
    val itemShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.InsetCornerRadius))
    Column(
        modifier = Modifier
            .width(72.dp)
            .fillMaxHeight()
            .bevelPanel(cornerRadius = 0.dp)
            .focusGroup()
            .padding(
                top = TvSpacing.OverscanVertical,
                bottom = TvSpacing.OverscanVertical,
                start = 12.dp,
                end = 12.dp
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TvSidebarBrandBadge()
        Spacer(modifier = Modifier.height(4.dp))
        TopLevelDestination.entries.forEach { destination ->
            TvSidebarNavItem(
                destination = destination,
                isSelected = currentRoute == destination.route,
                railCanFocus = railCanFocus,
                itemShape = itemShape,
                onClick = { onSelectDestination(destination) }
            )
        }
    }
    Box(
        modifier = Modifier
            .width(2.dp)
            .fillMaxHeight()
            .background(VaultPalette.SlateOutline)
    )
}

@Composable
private fun TvSidebarBrandBadge() {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(vaultEffectiveRadius(6.dp)))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        VaultPalette.HighlightYellow,
                        VaultPalette.BrandAmber,
                        VaultPalette.BrandOrange
                    )
                )
            )
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(vaultEffectiveRadius(4.dp)))
                .background(VaultPalette.CardBottom),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "AS",
                fontFamily = ArchiveVtDisplayFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = VaultPalette.HighlightYellow
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TvSidebarNavItem(
    destination: TopLevelDestination,
    isSelected: Boolean,
    railCanFocus: Boolean,
    itemShape: RoundedCornerShape,
    onClick: () -> Unit
) {
    val border = if (isSelected) {
        Border(border = BorderStroke(2.dp, VaultPalette.HighlightBorderLight), shape = itemShape)
    } else {
        Border(border = BorderStroke(1.dp, VaultPalette.BevelLightLeft), shape = itemShape)
    }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .focusProperties { canFocus = railCanFocus },
        shape = ClickableSurfaceDefaults.shape(shape = itemShape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isSelected) VaultPalette.HighlightYellow else VaultPalette.RowBottom,
            contentColor = if (isSelected) VaultPalette.ManilaInk else VaultPalette.ManilaFocus,
            focusedContainerColor = VaultPalette.HighlightYellowBright,
            focusedContentColor = VaultPalette.ManilaInk
        ),
        border = ClickableSurfaceDefaults.border(
            border = border,
            focusedBorder = Border(
                border = BorderStroke(2.dp, VaultPalette.HighlightBorderLight),
                shape = itemShape
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = stringResource(destination.labelRes),
                modifier = Modifier.size(TvSpacing.IconStandard)
            )
        }
    }
}
