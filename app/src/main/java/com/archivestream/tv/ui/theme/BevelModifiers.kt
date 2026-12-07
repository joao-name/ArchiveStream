package com.archivestream.tv.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Painel elevado (.bevel-panel) adaptável ao tema ativo:
 * - Cabo 90s / Satélite 2000s: gradiente vertical + chanfro 3D iluminado topo/esquerda e sombra base/direita.
 * - Teletexto P100: bloco sólido com cantos estritamente retos (0 dp) e borda verde fósforo 2 dp.
 */
fun Modifier.bevelPanel(
    cornerRadius: Dp = VaultPalette.PanelCornerRadius
): Modifier {
    val scheme = VaultPalette.activeScheme
    val effectiveRadius = if (scheme.isFlatSharp || scheme.panelCornerRadius == 0.dp) 0.dp else cornerRadius
    val shape = RoundedCornerShape(effectiveRadius)

    if (scheme.isFlatSharp) {
        return this
            .clip(shape)
            .background(scheme.panelTop)
            .border(BorderStroke(2.dp, scheme.bevelLightTop), shape)
    }

    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(scheme.panelTop, scheme.panelBottom)
            )
        )
        .drawWithContent {
            drawContent()
            val stroke = 2.dp.toPx()
            val insetShine = 1.dp.toPx()
            drawLine(
                color = scheme.bevelLightTop,
                start = Offset(0f, stroke / 2f),
                end = Offset(size.width, stroke / 2f),
                strokeWidth = stroke
            )
            drawLine(
                color = Color.White.copy(alpha = 0.16f),
                start = Offset(stroke, stroke + insetShine / 2f),
                end = Offset(size.width - stroke, stroke + insetShine / 2f),
                strokeWidth = insetShine
            )
            drawLine(
                color = scheme.bevelLightLeft,
                start = Offset(stroke / 2f, 0f),
                end = Offset(stroke / 2f, size.height),
                strokeWidth = stroke
            )
            drawLine(
                color = scheme.bevelDark,
                start = Offset(0f, size.height - stroke / 2f),
                end = Offset(size.width, size.height - stroke / 2f),
                strokeWidth = stroke
            )
            drawLine(
                color = scheme.bevelDark,
                start = Offset(size.width - stroke / 2f, 0f),
                end = Offset(size.width - stroke / 2f, size.height),
                strokeWidth = stroke
            )
        }
        .border(BorderStroke(1.dp, scheme.rimOuter), shape)
}

/**
 * Área rebaixada (.bevel-inset) adaptável ao tema ativo.
 */
fun Modifier.bevelInset(
    cornerRadius: Dp = VaultPalette.InsetCornerRadius
): Modifier {
    val scheme = VaultPalette.activeScheme
    val effectiveRadius = if (scheme.isFlatSharp || scheme.panelCornerRadius == 0.dp) 0.dp else cornerRadius
    val shape = RoundedCornerShape(effectiveRadius)

    if (scheme.isFlatSharp) {
        return this
            .clip(shape)
            .background(scheme.insetSurface)
            .border(BorderStroke(2.dp, scheme.bevelInsetLight), shape)
    }

    return this
        .clip(shape)
        .background(scheme.insetSurface)
        .drawWithContent {
            drawContent()
            val stroke = 2.dp.toPx()
            drawLine(
                color = scheme.bevelInsetDark,
                start = Offset(0f, stroke / 2f),
                end = Offset(size.width, stroke / 2f),
                strokeWidth = stroke
            )
            drawLine(
                color = scheme.bevelInsetDark,
                start = Offset(stroke / 2f, 0f),
                end = Offset(stroke / 2f, size.height),
                strokeWidth = stroke
            )
            drawLine(
                color = scheme.bevelInsetLight,
                start = Offset(0f, size.height - stroke / 2f),
                end = Offset(size.width, size.height - stroke / 2f),
                strokeWidth = stroke
            )
            drawLine(
                color = scheme.bevelInsetLight,
                start = Offset(size.width - stroke / 2f, 0f),
                end = Offset(size.width - stroke / 2f, size.height),
                strokeWidth = stroke
            )
        }
        .border(BorderStroke(1.dp, scheme.rimOuter.copy(alpha = 0.8f)), shape)
}

/**
 * Barra/linha selecionada em destaque (.epg-row.selected / .nav-tab-active).
 */
fun Modifier.bevelHighlight(
    cornerRadius: Dp = VaultPalette.InsetCornerRadius
): Modifier {
    val scheme = VaultPalette.activeScheme
    val effectiveRadius = if (scheme.isFlatSharp || scheme.panelCornerRadius == 0.dp) 0.dp else cornerRadius
    val shape = RoundedCornerShape(effectiveRadius)

    if (scheme.isFlatSharp) {
        return this
            .clip(shape)
            .background(scheme.highlightYellow)
            .border(BorderStroke(2.dp, scheme.highlightBorderLight), shape)
    }

    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(scheme.highlightYellowBright, scheme.highlightYellowDeep)
            )
        )
        .drawWithContent {
            drawContent()
            val stroke = 2.dp.toPx()
            drawLine(
                color = scheme.highlightBorderLight,
                start = Offset(0f, stroke / 2f),
                end = Offset(size.width, stroke / 2f),
                strokeWidth = stroke
            )
            drawLine(
                color = scheme.highlightBorderDark,
                start = Offset(0f, size.height - stroke / 2f),
                end = Offset(size.width, size.height - stroke / 2f),
                strokeWidth = stroke
            )
        }
}
