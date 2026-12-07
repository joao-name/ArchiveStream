package com.archivestream.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme
import com.archivestream.tv.domain.model.AppTheme

private fun buildTvColorScheme(scheme: VaultColorScheme): ColorScheme =
    if (scheme.isLight) {
        lightColorScheme(
            primary = scheme.highlightYellow,
            onPrimary = scheme.manilaInk,
            primaryContainer = scheme.btnTop,
            onPrimaryContainer = scheme.manilaFocus,
            secondary = scheme.mistSecondary,
            onSecondary = scheme.manilaInk,
            secondaryContainer = scheme.panelBottom,
            onSecondaryContainer = scheme.manilaFocus,
            tertiary = scheme.osdGreenBright,
            onTertiary = scheme.manilaInk,
            tertiaryContainer = scheme.insetSurface,
            onTertiaryContainer = scheme.manilaFocus,
            background = scheme.slateBackground,
            onBackground = scheme.manilaFocus,
            surface = scheme.slateSurface,
            onSurface = scheme.manilaFocus,
            surfaceVariant = scheme.slateSurfaceElevated,
            onSurfaceVariant = scheme.mistSecondary,
            border = scheme.slateOutline,
            borderVariant = scheme.highlightYellow,
            error = scheme.alertCoral,
            onError = scheme.manilaInk,
            errorContainer = scheme.alertCoralContainer,
            onErrorContainer = scheme.manilaFocus
        )
    } else {
        darkColorScheme(
            primary = scheme.highlightYellow,
            onPrimary = scheme.manilaInk,
            primaryContainer = scheme.btnTop,
            onPrimaryContainer = scheme.manilaFocus,
            secondary = scheme.mistSecondary,
            onSecondary = scheme.manilaInk,
            secondaryContainer = scheme.panelBottom,
            onSecondaryContainer = scheme.manilaFocus,
            tertiary = scheme.osdGreenBright,
            onTertiary = scheme.manilaInk,
            tertiaryContainer = scheme.insetSurface,
            onTertiaryContainer = scheme.osdGreenBright,
            background = scheme.slateBackground,
            onBackground = scheme.manilaFocus,
            surface = scheme.slateSurface,
            onSurface = scheme.manilaFocus,
            surfaceVariant = scheme.slateSurfaceElevated,
            onSurfaceVariant = scheme.mistSecondary,
            border = scheme.slateOutline,
            borderVariant = scheme.highlightYellow,
            error = scheme.alertCoral,
            onError = scheme.manilaFocus,
            errorContainer = scheme.alertCoralContainer,
            onErrorContainer = scheme.manilaFocus
        )
    }

@Composable
fun ArchiveStreamTvTheme(
    appTheme: AppTheme = AppTheme.CABO_90S,
    content: @Composable () -> Unit
) {
    val scheme = remember(appTheme) { colorSchemeFor(appTheme) }
    val tvColorScheme = remember(appTheme) { buildTvColorScheme(scheme) }
    val tvTypography = remember(appTheme) { archiveTvTypographyFor(appTheme) }
    if (VaultPalette.activeScheme != scheme) {
        VaultPalette.activeScheme = scheme
    }
    SideEffect {
        VaultPalette.activeScheme = scheme
    }

    val base = LocalDensity.current
    val scaled = remember(base.density, base.fontScale) {
        Density(
            density = base.density * TvSpacing.UiScale,
            fontScale = base.fontScale
        )
    }

    CompositionLocalProvider(LocalDensity provides scaled) {
        MaterialTheme(
            colorScheme = tvColorScheme,
            typography = tvTypography,
            content = content
        )
    }
}
