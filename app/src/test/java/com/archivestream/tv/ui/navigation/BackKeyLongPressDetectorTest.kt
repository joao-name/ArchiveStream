package com.archivestream.tv.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class BackKeyLongPressDetectorTest {

    @Test
    fun `short tap on BACK passes through without triggering home`() {
        val detector = BackKeyLongPressDetector(longPressThresholdMs = 450L)

        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(
                isActionDown = true,
                isActionUp = false,
                repeatCount = 0,
                downTime = 1000L,
                eventTime = 1000L
            )
        )
        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(
                isActionDown = false,
                isActionUp = true,
                repeatCount = 0,
                downTime = 1000L,
                eventTime = 1200L
            )
        )
    }

    @Test
    fun `holding BACK triggers home once via repeats and consumes remaining events`() {
        val detector = BackKeyLongPressDetector(longPressThresholdMs = 450L)

        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(true, false, repeatCount = 0, downTime = 1000L, eventTime = 1000L)
        )
        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(true, false, repeatCount = 1, downTime = 1000L, eventTime = 1300L)
        )
        assertEquals(
            BackKeyDecision.TRIGGER_HOME,
            detector.onBackKeyEvent(true, false, repeatCount = 2, downTime = 1000L, eventTime = 1460L)
        )
        assertEquals(
            BackKeyDecision.CONSUME_ONLY,
            detector.onBackKeyEvent(true, false, repeatCount = 3, downTime = 1000L, eventTime = 1550L)
        )
        assertEquals(
            BackKeyDecision.CONSUME_ONLY,
            detector.onBackKeyEvent(false, true, repeatCount = 0, downTime = 1000L, eventTime = 1600L)
        )

        // Next tap starts fresh
        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(true, false, repeatCount = 0, downTime = 2000L, eventTime = 2000L)
        )
        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(false, true, repeatCount = 0, downTime = 2000L, eventTime = 2150L)
        )
    }

    @Test
    fun `holding BACK without repeats triggers home on delayed ACTION_UP`() {
        val detector = BackKeyLongPressDetector(longPressThresholdMs = 450L)

        assertEquals(
            BackKeyDecision.PASS_THROUGH,
            detector.onBackKeyEvent(true, false, repeatCount = 0, downTime = 1000L, eventTime = 1000L)
        )
        assertEquals(
            BackKeyDecision.TRIGGER_HOME,
            detector.onBackKeyEvent(false, true, repeatCount = 0, downTime = 1000L, eventTime = 1500L)
        )
    }
}
