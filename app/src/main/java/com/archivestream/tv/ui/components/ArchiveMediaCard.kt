package com.archivestream.tv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.OsdTextShadow
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette

@Composable
fun ArchiveMediaCard(
    item: ArchiveMediaSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressFraction: Float? = null,
    onFocused: (() -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(vaultEffectiveRadius(VaultPalette.CardCornerRadius))

    Card(
        onClick = onClick,
        modifier = modifier
            .width(TvSpacing.CardWidth)
            .height(TvSpacing.CardHeight)
            .onFocusChanged { state ->
                val nowFocused = state.isFocused || state.hasFocus
                if (nowFocused && !isFocused) {
                    onFocused?.invoke()
                }
                isFocused = nowFocused
            },
        shape = CardDefaults.shape(shape = cardShape),
        colors = CardDefaults.colors(
            containerColor = VaultPalette.CardBottom,
            focusedContainerColor = VaultPalette.CardTop
        ),
        scale = CardDefaults.scale(focusedScale = 1.05f),
        border = CardDefaults.border(
            border = Border(
                border = BorderStroke(1.5.dp, VaultPalette.RimOuter),
                shape = cardShape
            ),
            focusedBorder = Border(
                border = BorderStroke(TvSpacing.FocusBorderWidth, VaultPalette.HighlightYellow),
                shape = cardShape
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            MediaCardArtwork(
                item = item,
                isFocused = isFocused,
                progressFraction = progressFraction,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            CardTitleFooter(
                title = item.title,
                isFromRss = item.isFromRss,
                isFocused = isFocused
            )
        }
    }
}

@Composable
private fun MediaCardArtwork(
    item: ArchiveMediaSummary,
    isFocused: Boolean,
    progressFraction: Float?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(item.thumbnailUrl)
                .size(360, 220)
                .crossfade(false)
                .build(),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = { TypographicVaultCover(item = item, isLoading = true) },
            error = { TypographicVaultCover(item = item, isLoading = false) }
        )

        if (!item.year.isNullOrBlank() || item.isFromRss) {
            MediaCardRssYearBadge(
                year = item.year,
                isFromRss = item.isFromRss,
                isFocused = isFocused,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }

        if (progressFraction != null && progressFraction > 0f) {
            MediaCardProgressBar(
                progressFraction = progressFraction,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MediaCardRssYearBadge(
    year: String?,
    isFromRss: Boolean,
    isFocused: Boolean,
    modifier: Modifier = Modifier
) {
    val stampShape = RoundedCornerShape(vaultEffectiveRadius(4.dp))
    val stampBg = if (isFocused) VaultPalette.HighlightYellow else VaultPalette.MediaOverlayBg
    val stampFg = if (isFocused) VaultPalette.ManilaInk else VaultPalette.MediaOverlayFg

    Row(
        modifier = modifier
            .clip(stampShape)
            .background(stampBg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isFromRss) {
            Icon(
                imageVector = Icons.Rounded.RssFeed,
                contentDescription = null,
                tint = stampFg,
                modifier = Modifier.size(12.dp)
            )
        }
        if (!year.isNullOrBlank()) {
            Text(
                text = year,
                style = MaterialTheme.typography.labelMedium,
                color = stampFg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MediaCardProgressBar(
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(4.dp)
            .background(VaultPalette.InsetSurface.copy(alpha = 0.85f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progressFraction.coerceIn(0.03f, 1f))
                .height(4.dp)
                .background(VaultPalette.HighlightYellow)
        )
    }
}

@Composable
private fun CardTitleFooter(
    title: String,
    isFromRss: Boolean,
    isFocused: Boolean
) {
    val bgColor = when {
        isFocused -> VaultPalette.HighlightYellow
        isFromRss -> VaultPalette.OxideAmberContainer
        else -> VaultPalette.EpgHeaderBar
    }
    val contentColor = when {
        isFocused -> VaultPalette.ManilaInk
        VaultPalette.IsLight -> VaultPalette.MediaOverlayFg
        else -> VaultPalette.ManilaFocus
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        ScrollingText(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = contentColor,
            focused = isFocused,
            unfocusedMaxLines = 1
        )
    }
}

@Composable
fun TypographicVaultCover(
    item: ArchiveMediaSummary,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        VaultPalette.RowTop,
                        VaultPalette.PanelBottom,
                        VaultPalette.SlateBackground
                    )
                )
            )
            .padding(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Movie,
            contentDescription = null,
            tint = VaultPalette.MistSecondary.copy(alpha = if (isLoading) 0.12f else 0.16f),
            modifier = Modifier
                .size(24.dp)
                .align(Alignment.TopEnd)
        )

        if (!isLoading) {
            ScrollingText(
                text = item.title.take(24),
                fontFamily = ArchiveVtDisplayFontFamily,
                fontSize = 22.sp,
                color = VaultPalette.ManilaFocus.copy(alpha = 0.88f),
                style = MaterialTheme.typography.titleLarge.copy(shadow = OsdTextShadow),
                focused = false,
                unfocusedMaxLines = 2,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
    }
}
