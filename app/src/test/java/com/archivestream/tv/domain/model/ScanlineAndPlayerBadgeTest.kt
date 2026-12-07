package com.archivestream.tv.domain.model

import com.archivestream.tv.ui.screens.player.shouldKeepScreenOn
import com.archivestream.tv.ui.screens.player.shouldShowPlayPauseBadge
import com.archivestream.tv.ui.screens.player.shouldShowSubtitleBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanlineAndPlayerBadgeTest {

    @Test
    fun `scanlineMode cycles through all 13 presets in order, separates zero-GPU and GPU modes, and wraps to OFF`() {
        val entries = ScanlineMode.entries
        assertEquals(13, entries.size)
        val zeroGpuModes = entries.filterNot { it.usesGpuShader }
        assertEquals(
            listOf(
                ScanlineMode.OFF,
                ScanlineMode.SCANLINE_240P_PX,
                ScanlineMode.SCANLINE_480I_PX,
                ScanlineMode.SCANLINE_RGB_PX
            ),
            zeroGpuModes
        )
        val gpuModes = entries.filter { it.usesGpuShader }
        assertEquals((1..9).toSet(), gpuModes.map { it.shaderModeId }.toSet())
        entries.forEachIndexed { idx, mode ->
            val expectedNext = entries[(idx + 1) % entries.size]
            assertEquals(expectedNext, mode.next())
        }
    }

    @Test
    fun `scanlineMode fromKey parses current and legacy keys case-insensitively and falls back to OFF`() {
        assertEquals(ScanlineMode.OFF, ScanlineMode.fromKey(null))
        assertEquals(ScanlineMode.OFF, ScanlineMode.fromKey("unknown"))

        // Current keys
        assertEquals(ScanlineMode.SCANLINE_240P_PX, ScanlineMode.fromKey("scanline-240p-px"))
        assertEquals(ScanlineMode.SCANLINE_480I_PX, ScanlineMode.fromKey("scanline-480i-px"))
        assertEquals(ScanlineMode.SCANLINE_RGB_PX, ScanlineMode.fromKey("scanline-rgb-px"))
        assertEquals(ScanlineMode.CRT_TV_480I, ScanlineMode.fromKey("crt-480i"))
        assertEquals(ScanlineMode.ARCADE_CRT_80S, ScanlineMode.fromKey("arcade-80s"))
        assertEquals(ScanlineMode.VHS_TAPE, ScanlineMode.fromKey("vhs-tape"))
        assertEquals(ScanlineMode.RF_ANTENNA, ScanlineMode.fromKey("rf-antenna"))
        assertEquals(ScanlineMode.PHOSPHOR_GREEN, ScanlineMode.fromKey("phosphor-green"))
        assertEquals(ScanlineMode.PHOSPHOR_AMBER, ScanlineMode.fromKey("PHOSPHOR-AMBER"))
        assertEquals(ScanlineMode.CINEMA_16MM, ScanlineMode.fromKey("cinema-16mm"))
        assertEquals(ScanlineMode.FILM_70S_COLOR, ScanlineMode.fromKey("film-70s"))
        assertEquals(ScanlineMode.BROADCAST_PVM, ScanlineMode.fromKey("broadcast-pvm"))

        // Legacy keys migration
        assertEquals(ScanlineMode.SCANLINE_240P_PX, ScanlineMode.fromKey("240p"))
        assertEquals(ScanlineMode.CRT_TV_480I, ScanlineMode.fromKey("shadow-mask"))
        assertEquals(ScanlineMode.CRT_TV_480I, ScanlineMode.fromKey("slot-mask"))
        assertEquals(ScanlineMode.CRT_TV_480I, ScanlineMode.fromKey("480I"))
        assertEquals(ScanlineMode.VHS_TAPE, ScanlineMode.fromKey("vhs-warm"))
        assertEquals(ScanlineMode.BROADCAST_PVM, ScanlineMode.fromKey("SONY-PVM"))
        assertEquals(ScanlineMode.BROADCAST_PVM, ScanlineMode.fromKey("rgb"))
    }

    @Test
    fun `retroFilterIntensity fromKey parses valid keys and step clamps within bounds`() {
        assertEquals(RetroFilterIntensity.MEDIUM, RetroFilterIntensity.fromKey(null))
        assertEquals(RetroFilterIntensity.MEDIUM, RetroFilterIntensity.fromKey("invalid"))
        assertEquals(RetroFilterIntensity.SUBTLE, RetroFilterIntensity.fromKey("subtle"))
        assertEquals(RetroFilterIntensity.MEDIUM, RetroFilterIntensity.fromKey("MEDIUM"))
        assertEquals(RetroFilterIntensity.STRONG, RetroFilterIntensity.fromKey("strong"))

        assertEquals(RetroFilterIntensity.SUBTLE, RetroFilterIntensity.SUBTLE.step(-1))
        assertEquals(RetroFilterIntensity.MEDIUM, RetroFilterIntensity.SUBTLE.step(1))
        assertEquals(RetroFilterIntensity.STRONG, RetroFilterIntensity.MEDIUM.step(1))
        assertEquals(RetroFilterIntensity.SUBTLE, RetroFilterIntensity.MEDIUM.step(-1))
        assertEquals(RetroFilterIntensity.STRONG, RetroFilterIntensity.STRONG.step(1))
        assertEquals(RetroFilterIntensity.MEDIUM, RetroFilterIntensity.STRONG.step(-1))
    }

    @Test
    fun `playPause badge shows only when paused with OSD banner hidden`() {
        assertTrue(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = false,
                controlsVisible = false,
                isPlaying = false
            )
        )
        assertFalse(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = false,
                controlsVisible = false,
                isPlaying = true
            )
        )
        assertFalse(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = false,
                controlsVisible = true,
                isPlaying = false
            )
        )
        assertFalse(
            shouldShowPlayPauseBadge(
                isAudioMode = true,
                hasError = false,
                controlsVisible = false,
                isPlaying = false
            )
        )
        assertFalse(
            shouldShowPlayPauseBadge(
                isAudioMode = false,
                hasError = true,
                controlsVisible = false,
                isPlaying = false
            )
        )
    }

    @Test
    fun `top-right subtitle badge stays hidden because CC is integrated into the Cable OSD banner`() {
        assertFalse(shouldShowSubtitleBadge(isAudioMode = false, hasError = false, controlsVisible = true))
        assertFalse(shouldShowSubtitleBadge(isAudioMode = false, hasError = false, controlsVisible = false))
        assertFalse(shouldShowSubtitleBadge(isAudioMode = true, hasError = false, controlsVisible = true))
        assertFalse(shouldShowSubtitleBadge(isAudioMode = false, hasError = true, controlsVisible = true))
    }

    @Test
    fun `keepScreenOn stays active while playing or buffering without errors and clears when paused or failed`() {
        assertTrue(shouldKeepScreenOn(isPlaying = true, isBuffering = false, hasError = false))
        assertTrue(shouldKeepScreenOn(isPlaying = false, isBuffering = true, hasError = false))
        assertFalse(shouldKeepScreenOn(isPlaying = false, isBuffering = false, hasError = false))
        assertFalse(shouldKeepScreenOn(isPlaying = true, isBuffering = false, hasError = true))
    }
}
