package com.archivestream.tv.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.ArchiveUserList
import com.archivestream.tv.ui.screens.home.HomeViewModel

private val CURATED_TITLE_RES_BY_ID: Map<String, Int> = mapOf(
    "vhsvault" to R.string.curated_vhsvault_title,
    "dvdtray" to R.string.curated_dvdtray_title,
    "musictelevision" to R.string.curated_musictelevision_title,
    "anime" to R.string.curated_anime_title,
    "saturdaymorningcartoons" to R.string.curated_saturdaymorningcartoons_title,
    "classic_tv_1990s" to R.string.curated_classic_tv_1990s_title,
    "classic_tv_1980s" to R.string.curated_classic_tv_1980s_title,
    "vhskids" to R.string.curated_vhskids_title,
    "anime_miscellaneous" to R.string.curated_anime_miscellaneous_title,
    "vhsmovies" to R.string.curated_vhsmovies_title,
    "musicvideobin" to R.string.curated_musicvideobin_title,
    "additional_collections_video" to R.string.curated_additional_collections_video_title,
    "classic_cartoons" to R.string.curated_classic_cartoons_title,
    "etree" to R.string.curated_etree_title
)

private val CURATED_BADGE_RES_BY_ID: Map<String, Int> = mapOf(
    "vhsvault" to R.string.curated_vhsvault_badge,
    "dvdtray" to R.string.curated_dvdtray_badge,
    "musictelevision" to R.string.curated_musictelevision_badge,
    "anime" to R.string.curated_anime_badge,
    "saturdaymorningcartoons" to R.string.curated_saturdaymorningcartoons_badge,
    "classic_tv_1990s" to R.string.curated_classic_tv_1990s_badge,
    "classic_tv_1980s" to R.string.curated_classic_tv_1980s_badge,
    "vhskids" to R.string.curated_vhskids_badge,
    "anime_miscellaneous" to R.string.curated_anime_miscellaneous_badge,
    "vhsmovies" to R.string.curated_vhsmovies_badge,
    "musicvideobin" to R.string.curated_musicvideobin_badge,
    "additional_collections_video" to R.string.curated_additional_collections_video_badge,
    "classic_cartoons" to R.string.curated_classic_cartoons_badge,
    "etree" to R.string.curated_etree_badge
)

@Composable
internal fun resolveLocalizedCuratedTitle(collectionId: String, fallbackTitle: String): String {
    @StringRes val resId = CURATED_TITLE_RES_BY_ID[collectionId] ?: return fallbackTitle
    return stringResource(resId)
}

@Composable
internal fun resolveLocalizedRailTitle(railKey: String, fallbackTitle: String): String = when {
    railKey == HomeViewModel.RAIL_KEY_LOCAL_FAVORITES -> stringResource(R.string.favorites_title)
    railKey == HomeViewModel.RAIL_KEY_PUBLIC_FAVORITES && '@' in fallbackTitle -> {
        stringResource(R.string.settings_home_favorites_ia, fallbackTitle.substringAfter('@'))
    }
    railKey.startsWith("curated_") -> {
        resolveLocalizedCuratedTitle(railKey.removePrefix("curated_"), fallbackTitle)
    }
    else -> fallbackTitle
}

@Composable
internal fun resolveLocalizedRailBadge(railKey: String, fallbackBadge: String): String = when {
    railKey == HomeViewModel.RAIL_KEY_LOCAL_FAVORITES -> stringResource(R.string.home_badge_favorites)
    railKey == HomeViewModel.RAIL_KEY_PUBLIC_FAVORITES -> stringResource(R.string.home_badge_ia_fav)
    railKey.startsWith("favcol_") -> stringResource(R.string.home_badge_fav_col)
    railKey.startsWith(ArchiveUserList.HOME_RAIL_KEY_PREFIX) -> stringResource(R.string.home_badge_ia_list)
    railKey.startsWith("curated_") -> {
        val id = railKey.removePrefix("curated_")
        CURATED_BADGE_RES_BY_ID[id]?.let { stringResource(it) } ?: fallbackBadge
    }
    else -> fallbackBadge
}
