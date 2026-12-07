package com.archivestream.tv.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackHistoryLogicTest {

    @Test
    fun `calculates progress fraction and resume eligibility accurately`() {
        val inProgress = PlaybackHistoryItem(
            identifier = "vhs_show",
            title = "VHS Show",
            thumbnailUrl = "",
            mediaKind = MediaKind.VIDEO,
            positionMs = 30_000L,
            durationMs = 120_000L,
            isCompleted = false
        )
        assertEquals(0.25f, inProgress.progressFraction, 0.001f)
        assertTrue(inProgress.isResumeCandidate)

        val tooShort = inProgress.copy(positionMs = 4_000L)
        assertFalse(tooShort.isResumeCandidate)

        assertFalse(PlaybackHistoryItem.shouldMarkCompleted(80_000L, 100_000L))
        assertTrue(PlaybackHistoryItem.shouldMarkCompleted(93_000L, 100_000L))
    }
}
