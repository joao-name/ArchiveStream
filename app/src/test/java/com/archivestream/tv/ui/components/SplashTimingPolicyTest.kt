package com.archivestream.tv.ui.components

import com.archivestream.tv.BuildConfig
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.ThemeSplashArchetype
import com.archivestream.tv.domain.model.splashArchetype
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SplashTimingPolicyTest {

    private val policy = SplashTimingPolicy()

    @Test
    fun `default timing policy uses extended 2400ms min and 7500ms max window`() {
        assertEquals(2_400L, policy.minDurationMs)
        assertEquals(7_500L, policy.maxDurationMs)
        assertEquals(500L, policy.skipUnlockMs)
        assertEquals(4_800L, SplashPreviewTimingPolicy.minDurationMs)
        assertEquals(4_800L, SplashPreviewTimingPolicy.maxDurationMs)
        assertEquals(500L, SplashPreviewTimingPolicy.skipUnlockMs)
    }

    @Test
    fun `canSkip is blocked before skipUnlockMs and enabled from 500ms onward`() {
        assertFalse(policy.canSkip(0L))
        assertFalse(policy.canSkip(499L))
        assertTrue(policy.canSkip(500L))
        assertTrue(policy.canSkip(900L))
    }

    @Test
    fun `shouldDismiss respects minDurationMs even when content is ready early`() {
        assertFalse(policy.shouldDismiss(elapsedMs = 800L, isContentReady = true))
        assertFalse(policy.shouldDismiss(elapsedMs = 2_399L, isContentReady = true))
        assertTrue(policy.shouldDismiss(elapsedMs = 2_400L, isContentReady = true))
        assertTrue(policy.shouldDismiss(elapsedMs = 2_650L, isContentReady = true))
    }

    @Test
    fun `shouldDismiss waits up to maxDurationMs when content is still loading`() {
        assertFalse(policy.shouldDismiss(elapsedMs = 2_400L, isContentReady = false))
        assertFalse(policy.shouldDismiss(elapsedMs = 5_000L, isContentReady = false))
        assertTrue(policy.shouldDismiss(elapsedMs = 7_500L, isContentReady = false))
        assertTrue(policy.shouldDismiss(elapsedMs = 8_100L, isContentReady = false))
    }

    @Test
    fun `nextCheckDelayMs computes exact wait intervals for ready and loading states`() {
        assertEquals(1_600L, policy.nextCheckDelayMs(elapsedMs = 800L, isContentReady = true))
        assertEquals(5_100L, policy.nextCheckDelayMs(elapsedMs = 2_400L, isContentReady = false))
        assertEquals(0L, policy.nextCheckDelayMs(elapsedMs = 2_400L, isContentReady = true))
        assertEquals(0L, policy.nextCheckDelayMs(elapsedMs = 7_500L, isContentReady = false))
    }

    @Test
    fun `formatSplashVersion always reflects dynamic BuildConfig versionName without duplicate prefix`() {
        assertEquals("v5.4.0", formatSplashVersion("5.4.0"))
        assertEquals("v6.0.0", formatSplashVersion("v6.0.0"))
        assertEquals("v${BuildConfig.VERSION_NAME}", formatSplashVersion())
    }

    @Test
    fun `SplashStyle parses known keys and falls back to THEME_ADAPTIVE`() {
        assertEquals(SplashStyle.BRAND_SMPTE, SplashStyle.fromKey("brand-smpte"))
        assertEquals(SplashStyle.THEME_ADAPTIVE, SplashStyle.fromKey("theme-adaptive"))
        assertEquals(SplashStyle.THEME_ADAPTIVE, SplashStyle.fromKey("unknown"))
        assertEquals(SplashStyle.THEME_ADAPTIVE, SplashStyle.fromKey(null))
    }

    @Test
    fun `all 30 themes map exhaustively across the 6 consolidated splash archetypes`() {
        val grouped = AppTheme.entries.groupBy { it.splashArchetype() }
        assertEquals(6, grouped.size)
        assertEquals(14, grouped.getValue(ThemeSplashArchetype.DECODER_EPG).size)
        assertEquals(3, grouped.getValue(ThemeSplashArchetype.PHOSPHOR_VCR).size)
        assertEquals(5, grouped.getValue(ThemeSplashArchetype.DVR_CINEMA).size)
        assertEquals(2, grouped.getValue(ThemeSplashArchetype.CLASSIC_WIN32).size)
        assertEquals(4, grouped.getValue(ThemeSplashArchetype.AERO_AQUA).size)
        assertEquals(2, grouped.getValue(ThemeSplashArchetype.Y2K_SOFTCLUB).size)
        assertEquals(30, grouped.values.sumOf { it.size })
    }

    @Test
    fun `resolveSplashMessageBucket covers BRAND_SMPTE and all 30 themes across 10 unique buckets`() {
        assertEquals(
            SplashMessageBucket.BRAND_SMPTE,
            resolveSplashMessageBucket(AppTheme.TELETEXT_GREEN, SplashStyle.BRAND_SMPTE)
        )
        assertEquals(
            SplashMessageBucket.TELETEXT,
            resolveSplashMessageBucket(AppTheme.TELETEXT_GREEN, SplashStyle.THEME_ADAPTIVE)
        )
        assertEquals(
            SplashMessageBucket.VHS_BLUE,
            resolveSplashMessageBucket(AppTheme.VHS_BLUE, SplashStyle.THEME_ADAPTIVE)
        )
        assertEquals(
            SplashMessageBucket.AMBER_STUDIO,
            resolveSplashMessageBucket(AppTheme.AMBER_STUDIO, SplashStyle.THEME_ADAPTIVE)
        )
        assertEquals(
            SplashMessageBucket.MACOS_AQUA,
            resolveSplashMessageBucket(AppTheme.MACOS_AQUA, SplashStyle.THEME_ADAPTIVE)
        )
        assertEquals(
            SplashMessageBucket.AERO_MEDIA,
            resolveSplashMessageBucket(AppTheme.MEDIA_CENTER_AERO, SplashStyle.THEME_ADAPTIVE)
        )

        val resolvedAll = buildSet {
            add(resolveSplashMessageBucket(AppTheme.CABO_90S, SplashStyle.BRAND_SMPTE))
            AppTheme.entries.forEach { theme ->
                add(resolveSplashMessageBucket(theme, SplashStyle.THEME_ADAPTIVE))
            }
        }
        assertEquals(10, resolvedAll.size)
        assertEquals(SplashMessageBucket.entries.toSet(), resolvedAll)
        assertEquals(10, SplashMessageBucket.entries.map { it.messagesArrayRes }.distinct().size)
    }

    @Test
    fun `shuffleSplashMessages preserves all entries and changes order randomly`() {
        val original = listOf("Msg 1", "Msg 2", "Msg 3", "Msg 4", "Msg 5")
        val shuffled = shuffleSplashMessages(original + listOf("   ", ""), random = Random(42))
        assertEquals(5, shuffled.size)
        assertEquals(original.toSet(), shuffled.toSet())
        assertNotEquals(original, shuffled)
        assertEquals(listOf("…"), shuffleSplashMessages(emptyList()))
    }
}
