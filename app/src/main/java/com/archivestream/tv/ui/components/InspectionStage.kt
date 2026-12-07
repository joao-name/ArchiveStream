package com.archivestream.tv.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import com.archivestream.tv.ui.theme.bevelInset
import com.archivestream.tv.ui.theme.bevelPanel

@Composable
fun InspectionStage(
    focusedItem: ArchiveMediaSummary?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(212.dp)
            .bevelPanel(cornerRadius = 8.dp)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        AnimatedContent(
            targetState = focusedItem,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
            },
            label = "InspectionStageCrossfade"
        ) { item ->
            if (item == null) {
                StageSkeleton()
            } else {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.45f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            InspectionSlipRow(item = item)

                            ScrollingText(
                                text = item.title,
                                style = MaterialTheme.typography.displaySmall,
                                color = VaultPalette.HighlightYellowBright,
                                alwaysScroll = true,
                                unfocusedMaxLines = 1
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bevelInset(cornerRadius = 6.dp)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                ScrollingText(
                                    text = item.cleanSynopsis.ifBlank {
                                        stringResource(R.string.home_stage_default_synopsis)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VaultPalette.ManilaFocus,
                                    focused = false,
                                    unfocusedMaxLines = 2
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = null,
                                tint = VaultPalette.OsdGreenBright,
                                modifier = Modifier.size(TvSpacing.IconStandard)
                            )
                            VaultKeycap(keyLabel = "OK")
                            Text(
                                text = stringResource(R.string.home_stage_hint),
                                style = MaterialTheme.typography.labelLarge,
                                color = VaultPalette.MistSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                            .bevelInset(cornerRadius = 8.dp)
                    ) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(item.thumbnailUrl)
                                .size(480, 280)
                                .crossfade(true)
                                .build(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                TypographicVaultCover(item = item, isLoading = true)
                            },
                            error = {
                                TypographicVaultCover(item = item, isLoading = false)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectionSlipRow(item: ArchiveMediaSummary) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (item.primaryCollection.isNotBlank()) {
            VaultChipBadge(
                text = if (item.isFromRss) "RSS · ${item.primaryCollection}" else item.primaryCollection,
                emphasized = true
            )
        }

        if (!item.year.isNullOrBlank()) {
            VaultChipBadge(
                text = item.year,
                isCeladon = true
            )
        }
    }
}

@Composable
private fun StageSkeleton() {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            modifier = Modifier.weight(1.45f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(24.dp)
                    .clip(RoundedCornerShape(vaultEffectiveRadius(4.dp)))
                    .background(VaultPalette.SlateSurfaceElevated)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(vaultEffectiveRadius(8.dp)))
                    .background(VaultPalette.SlateSurfaceElevated)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(vaultEffectiveRadius(8.dp)))
                    .background(VaultPalette.SlateSurfaceElevated)
            )
        }
        Box(
            modifier = Modifier
                .weight(0.85f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(vaultEffectiveRadius(8.dp)))
                .background(VaultPalette.SlateSurfaceElevated)
        )
    }
}
