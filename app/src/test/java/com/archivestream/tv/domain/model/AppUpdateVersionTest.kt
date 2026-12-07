package com.archivestream.tv.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateVersionTest {

    @Test
    fun `normalizeSemanticVersion parses v prefix and pre-release suffixes`() {
        assertEquals(listOf(5, 10, 0), normalizeSemanticVersion("v5.10.0"))
        assertEquals(listOf(5, 10, 1), normalizeSemanticVersion("V5.10.1-beta.1+61"))
        assertEquals(listOf(6, 0), normalizeSemanticVersion("6.0"))
        assertEquals(null, normalizeSemanticVersion(""))
        assertEquals(null, normalizeSemanticVersion("vNext"))
    }

    @Test
    fun `isNewerSemanticVersion detects newer patch, minor, major and rejects equal or older`() {
        assertTrue(isNewerSemanticVersion("5.10.0", "5.10.1"))
        assertTrue(isNewerSemanticVersion("5.10.0", "v5.11.0"))
        assertTrue(isNewerSemanticVersion("5.10.0", "6.0.0"))
        assertTrue(isNewerSemanticVersion("5.10", "5.10.1"))

        assertFalse(isNewerSemanticVersion("5.10.0", "v5.10.0"))
        assertFalse(isNewerSemanticVersion("5.10.0", "5.9.9"))
        assertFalse(isNewerSemanticVersion("5.10.0", "4.99.0"))
        assertFalse(isNewerSemanticVersion("5.10.0", "invalid"))
    }
}
