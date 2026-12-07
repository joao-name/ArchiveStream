package com.archivestream.tv.ui.components

import androidx.annotation.StringRes
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode

@StringRes
internal fun scanlineModeLabelRes(mode: ScanlineMode): Int = when (mode) {
    ScanlineMode.OFF -> R.string.scanline_off
    ScanlineMode.SCANLINE_240P_PX -> R.string.scanline_240p_px
    ScanlineMode.SCANLINE_480I_PX -> R.string.scanline_480i_px
    ScanlineMode.SCANLINE_RGB_PX -> R.string.scanline_rgb_px
    ScanlineMode.CRT_TV_480I -> R.string.scanline_crt_480i
    ScanlineMode.ARCADE_CRT_80S -> R.string.scanline_arcade_80s
    ScanlineMode.VHS_TAPE -> R.string.scanline_vhs_tape
    ScanlineMode.RF_ANTENNA -> R.string.scanline_rf_antenna
    ScanlineMode.PHOSPHOR_GREEN -> R.string.scanline_phosphor_green
    ScanlineMode.PHOSPHOR_AMBER -> R.string.scanline_phosphor_amber
    ScanlineMode.CINEMA_16MM -> R.string.scanline_cinema_16mm
    ScanlineMode.FILM_70S_COLOR -> R.string.scanline_film_70s
    ScanlineMode.BROADCAST_PVM -> R.string.scanline_broadcast_pvm
}

@StringRes
internal fun scanlineModeDescRes(mode: ScanlineMode): Int = when (mode) {
    ScanlineMode.OFF -> R.string.scanline_desc_off
    ScanlineMode.SCANLINE_240P_PX -> R.string.scanline_desc_240p_px
    ScanlineMode.SCANLINE_480I_PX -> R.string.scanline_desc_480i_px
    ScanlineMode.SCANLINE_RGB_PX -> R.string.scanline_desc_rgb_px
    ScanlineMode.CRT_TV_480I -> R.string.scanline_desc_crt_480i
    ScanlineMode.ARCADE_CRT_80S -> R.string.scanline_desc_arcade_80s
    ScanlineMode.VHS_TAPE -> R.string.scanline_desc_vhs_tape
    ScanlineMode.RF_ANTENNA -> R.string.scanline_desc_rf_antenna
    ScanlineMode.PHOSPHOR_GREEN -> R.string.scanline_desc_phosphor_green
    ScanlineMode.PHOSPHOR_AMBER -> R.string.scanline_desc_phosphor_amber
    ScanlineMode.CINEMA_16MM -> R.string.scanline_desc_cinema_16mm
    ScanlineMode.FILM_70S_COLOR -> R.string.scanline_desc_film_70s
    ScanlineMode.BROADCAST_PVM -> R.string.scanline_desc_broadcast_pvm
}

@StringRes
internal fun scanlineIntensityLabelRes(intensity: RetroFilterIntensity): Int = when (intensity) {
    RetroFilterIntensity.SUBTLE -> R.string.scanline_intensity_subtle
    RetroFilterIntensity.MEDIUM -> R.string.scanline_intensity_medium
    RetroFilterIntensity.STRONG -> R.string.scanline_intensity_strong
}
