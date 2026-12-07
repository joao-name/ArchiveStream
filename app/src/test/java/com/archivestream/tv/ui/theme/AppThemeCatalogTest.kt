package com.archivestream.tv.ui.theme

import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.AppThemeGroup
import com.archivestream.tv.domain.model.VaultButtonShapeStyle
import com.archivestream.tv.domain.model.buttonShapeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppThemeCatalogTest {

    @Test
    fun `catalog contains all 30 unique themes with round-trip storageKey parsing`() {
        assertEquals(30, AppTheme.entries.size)
        val keys = AppTheme.entries.map { it.storageKey }
        assertEquals(30, keys.distinct().size)

        AppTheme.entries.forEach { theme ->
            assertEquals(theme, AppTheme.fromKey(theme.storageKey))
            assertEquals(theme, AppTheme.fromKey(theme.storageKey.uppercase()))
            val scheme = colorSchemeFor(theme)
            assertEquals(theme, scheme.theme)
            assertEquals(theme.isLight, scheme.isLight)
            assertTrue(scheme.firmwareBadge.isNotBlank())
        }
        assertEquals(AppTheme.CABO_90S, AppTheme.fromKey("unknown-theme"))
        assertEquals(AppTheme.CABO_90S, AppTheme.fromKey(null))
    }

    @Test
    fun `light polarity, monospace flat themes and 4 groups match Design System v5 spec`() {
        val lightThemes = AppTheme.entries.filter { it.isLight }.toSet()
        assertEquals(
            setOf(AppTheme.MPC_HC, AppTheme.MACOS_AQUA, AppTheme.WIN95, AppTheme.TVGUIDE_SILVER_2006),
            lightThemes
        )

        val monoThemes = AppTheme.entries.filter { it.isMonospace }.toSet()
        assertEquals(setOf(AppTheme.TELETEXT_GREEN, AppTheme.VHS_BLUE, AppTheme.AMBER_STUDIO), monoThemes)

        monoThemes.forEach { theme ->
            assertTrue(colorSchemeFor(theme).isFlatSharp)
        }
        assertFalse(colorSchemeFor(AppTheme.CABO_90S).isFlatSharp)

        assertEquals(12, AppTheme.entries.count { it.group == AppThemeGroup.CABLE_SATELLITE })
        assertEquals(6, AppTheme.entries.count { it.group == AppThemeGroup.DVR_PPV })
        assertEquals(3, AppTheme.entries.count { it.group == AppThemeGroup.CRT_BROADCAST })
        assertEquals(9, AppTheme.entries.count { it.group == AppThemeGroup.OS_RETRO_DIGITAL })
    }

    @Test
    fun `buttonShapeStyle maps all 30 themes across 5 SHARP, 19 SOFT_RECT and 6 PILL eras`() {
        val grouped = AppTheme.entries.groupBy { it.buttonShapeStyle() }
        assertEquals(
            setOf(
                AppTheme.TELETEXT_GREEN,
                AppTheme.VHS_BLUE,
                AppTheme.AMBER_STUDIO,
                AppTheme.WIN95,
                AppTheme.MPC_HC
            ),
            grouped.getValue(VaultButtonShapeStyle.SHARP).toSet()
        )
        assertEquals(
            setOf(
                AppTheme.MACOS_AQUA,
                AppTheme.FRUTIGER_AERO,
                AppTheme.MEDIA_CENTER_AERO,
                AppTheme.WMP_9,
                AppTheme.Y2K_CHROME,
                AppTheme.GENX_SOFT_CLUB
            ),
            grouped.getValue(VaultButtonShapeStyle.PILL).toSet()
        )
        assertEquals(19, grouped.getValue(VaultButtonShapeStyle.SOFT_RECT).size)
        assertEquals(30, grouped.values.sumOf { it.size })

        AppTheme.entries.forEach { theme ->
            assertEquals(theme.buttonShapeStyle(), colorSchemeFor(theme).buttonShapeStyle)
        }
    }
}
