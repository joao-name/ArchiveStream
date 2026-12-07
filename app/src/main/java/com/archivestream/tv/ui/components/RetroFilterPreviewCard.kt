package com.archivestream.tv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.OsdTextShadow
import com.archivestream.tv.ui.theme.VaultPalette

private val SMPTE_TOP_BARS = listOf(
    Color(0xFFC0C0C0),
    Color(0xFFC0C000),
    Color(0xFF00C0C0),
    Color(0xFF00C000),
    Color(0xFFC000C0),
    Color(0xFFC00000),
    Color(0xFF0000C0)
)

private val SMPTE_MID_BARS = listOf(
    Color(0xFF0000C0),
    Color(0xFF131313),
    Color(0xFFC000C0),
    Color(0xFF131313),
    Color(0xFF00C0C0),
    Color(0xFF131313),
    Color(0xFFC0C0C0)
)

private val SMPTE_BOTTOM_BARS = listOf(
    Color(0xFF00214C),
    Color(0xFFFFFFFF),
    Color(0xFF32006A),
    Color(0xFF131313),
    Color(0xFF080808),
    Color(0xFF1D1D1D),
    Color(0xFF131313)
)

/**
 * Mini monitor 16:9 com barras SMPTE simulando ao vivo o modo de filtro e intensidade escolhidos.
 */
@Composable
fun RetroFilterPreviewCard(
    mode: ScanlineMode,
    intensity: RetroFilterIntensity,
    modifier: Modifier = Modifier
) {
    val frameShape = RoundedCornerShape(vaultEffectiveRadius(8.dp))
    val screenCorner = resolvePreviewScreenCorner(mode)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(frameShape)
            .background(VaultPalette.InsetSurface)
            .border(BorderStroke(1.dp, vaultHairlineColor()), frameShape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .width(220.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(screenCorner))
                .background(Color.Black)
                .border(BorderStroke(2.dp, VaultPalette.RimOuter), RoundedCornerShape(screenCorner))
        ) {
            SmptePreviewCanvas(mode = mode, intensity = intensity, modifier = Modifier.fillMaxSize())
            if (mode != ScanlineMode.OFF) {
                Text(
                    text = mode.osdStampText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = ArchiveVtDisplayFontFamily,
                        fontSize = 13.sp,
                        shadow = OsdTextShadow
                    ),
                    color = resolvePreviewStampColor(mode),
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(scanlineModeLabelRes(mode)),
                style = MaterialTheme.typography.titleMedium,
                color = VaultPalette.ManilaFocus,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(scanlineModeDescRes(mode)),
                style = MaterialTheme.typography.bodyMedium,
                color = VaultPalette.MistSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (mode != ScanlineMode.OFF) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${mode.shortBadge} · ${stringResource(scanlineIntensityLabelRes(intensity))}",
                    style = MaterialTheme.typography.labelMedium,
                    color = VaultPalette.HighlightYellowBright
                )
            }
        }
    }
}

@Composable
private fun SmptePreviewCanvas(
    mode: ScanlineMode,
    intensity: RetroFilterIntensity,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val mult = intensity.multiplier
        val barWidth = size.width / 7f
        val topH = size.height * 0.67f
        val midH = size.height * 0.08f
        val botH = size.height - topH - midH

        drawSmpteBand(SMPTE_TOP_BARS, 0f, topH, barWidth, mode, mult)
        drawSmpteBand(SMPTE_MID_BARS, topH, midH, barWidth, mode, mult)
        drawSmpteBand(SMPTE_BOTTOM_BARS, topH + midH, botH, barWidth, mode, mult)

        drawPreviewModeOverlay(mode, mult)
    }
}

private fun DrawScope.drawSmpteBand(
    colors: List<Color>,
    topY: Float,
    height: Float,
    barWidth: Float,
    mode: ScanlineMode,
    multiplier: Float
) {
    colors.forEachIndexed { idx, base ->
        val mapped = remapPreviewColor(base, mode, multiplier)
        val x = idx * barWidth
        drawRect(
            color = mapped,
            topLeft = Offset(x, topY),
            size = Size(barWidth + 1f, height)
        )
        if (mode == ScanlineMode.VHS_TAPE && idx < colors.lastIndex) {
            drawRect(
                color = Color(0xFFFF2D20).copy(alpha = (0.28f * multiplier).coerceAtMost(0.45f)),
                topLeft = Offset((x + barWidth - 3f).coerceAtLeast(0f), topY),
                size = Size(5f, height)
            )
        }
        if (mode == ScanlineMode.RF_ANTENNA && idx < colors.lastIndex) {
            drawRect(
                color = mapped.copy(alpha = (0.24f * multiplier).coerceAtMost(0.36f)),
                topLeft = Offset(x + 9f, topY),
                size = Size(barWidth * 0.4f, height)
            )
        }
    }
}

private fun DrawScope.drawPreviewModeOverlay(mode: ScanlineMode, multiplier: Float) {
    if (mode == ScanlineMode.OFF) return
    drawPreviewScanlines(mode, multiplier)
    drawPreviewVignette(mode, multiplier)
}

private fun DrawScope.drawPreviewScanlines(mode: ScanlineMode, multiplier: Float) {
    if (mode == ScanlineMode.CINEMA_16MM || mode == ScanlineMode.FILM_70S_COLOR) {
        drawPreviewFilmSpecks(mode, multiplier)
        return
    }
    val step = when (mode) {
        ScanlineMode.SCANLINE_240P_PX,
        ScanlineMode.ARCADE_CRT_80S -> 6f
        ScanlineMode.SCANLINE_480I_PX -> 5f
        else -> 4f
    }
    val stroke = when (mode) {
        ScanlineMode.SCANLINE_240P_PX,
        ScanlineMode.ARCADE_CRT_80S -> 3f
        ScanlineMode.SCANLINE_480I_PX -> 1.2f
        else -> 1.5f
    }
    val lineAlpha = (0.34f * multiplier).coerceIn(0.14f, 0.62f)
    var y = 0f
    while (y < size.height) {
        drawRect(
            color = Color.Black.copy(alpha = lineAlpha),
            topLeft = Offset(0f, y),
            size = Size(size.width, stroke)
        )
        y += step
    }
    if (mode == ScanlineMode.SCANLINE_RGB_PX || mode == ScanlineMode.BROADCAST_PVM) {
        drawPreviewRgbGrille(multiplier)
    }
}

private fun DrawScope.drawPreviewRgbGrille(multiplier: Float) {
    val grilleAlpha = (0.14f * multiplier).coerceIn(0.06f, 0.24f)
    val colors = arrayOf(
        Color(0xFFFF3B30).copy(alpha = grilleAlpha),
        Color(0xFF34C759).copy(alpha = grilleAlpha),
        Color(0xFF007AFF).copy(alpha = grilleAlpha)
    )
    var x = 0f
    var idx = 0
    while (x < size.width) {
        drawRect(
            color = colors[idx % 3],
            topLeft = Offset(x, 0f),
            size = Size(2f, size.height)
        )
        x += 2f
        idx++
    }
}

private fun DrawScope.drawPreviewFilmSpecks(mode: ScanlineMode, multiplier: Float) {
    val is16mm = mode == ScanlineMode.CINEMA_16MM
    val speckColor = if (is16mm) Color.White.copy(alpha = 0.25f) else Color(0xFFFFD89B).copy(alpha = 0.14f)
    for (i in 0 until 24) {
        val px = ((i * 53 + 17) % 100) / 100f * size.width
        val py = ((i * 37 + 11) % 100) / 100f * size.height
        drawRect(
            color = speckColor,
            topLeft = Offset(px, py),
            size = Size(if (is16mm && i % 7 == 0) 1.5f else 2f, if (is16mm && i % 7 == 0) size.height else 2f)
        )
    }
    if (is16mm) {
        drawRect(color = Color.Black.copy(alpha = (0.08f * multiplier).coerceAtMost(0.16f)))
    }
}

private fun DrawScope.drawPreviewVignette(mode: ScanlineMode, multiplier: Float) {
    val vigAlpha = (mode.vignetteAlpha * multiplier).coerceIn(0f, 0.70f)
    if (vigAlpha <= 0f) return
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.50f to Color.Transparent,
                1.00f to Color.Black.copy(alpha = vigAlpha)
            ),
            radius = size.maxDimension * 0.72f
        )
    )
}

private fun remapPreviewColor(base: Color, mode: ScanlineMode, multiplier: Float): Color {
    val luma = (0.299f * base.red + 0.587f * base.green + 0.114f * base.blue).coerceIn(0f, 1f)
    return when (mode) {
        ScanlineMode.PHOSPHOR_GREEN -> Color(
            red = luma * 0.18f,
            green = (0.10f + luma * 0.90f).coerceIn(0f, 1f),
            blue = luma * 0.34f
        )
        ScanlineMode.PHOSPHOR_AMBER -> Color(
            red = (0.14f + luma * 0.86f).coerceIn(0f, 1f),
            green = luma * 0.62f,
            blue = luma * 0.10f
        )
        ScanlineMode.CINEMA_16MM -> Color(
            red = (luma * 0.96f + 0.02f).coerceIn(0f, 1f),
            green = (luma * 0.92f + 0.015f).coerceIn(0f, 1f),
            blue = (luma * 0.84f).coerceIn(0f, 1f)
        )
        ScanlineMode.FILM_70S_COLOR -> Color(
            red = (base.red * 1.12f).coerceIn(0f, 1f),
            green = (base.green * 1.02f).coerceIn(0f, 1f),
            blue = (base.blue * 0.82f).coerceIn(0f, 1f)
        )
        ScanlineMode.ARCADE_CRT_80S -> Color(
            red = (luma + (base.red - luma) * (1f + 0.25f * multiplier)).coerceIn(0f, 1f),
            green = (luma + (base.green - luma) * (1f + 0.25f * multiplier)).coerceIn(0f, 1f),
            blue = (luma + (base.blue - luma) * (1f + 0.25f * multiplier)).coerceIn(0f, 1f)
        )
        else -> base
    }
}

private fun resolvePreviewScreenCorner(mode: ScanlineMode) = when (mode) {
    ScanlineMode.CRT_TV_480I,
    ScanlineMode.PHOSPHOR_GREEN,
    ScanlineMode.PHOSPHOR_AMBER -> 14.dp
    ScanlineMode.ARCADE_CRT_80S,
    ScanlineMode.RF_ANTENNA -> 10.dp
    else -> 4.dp
}

private fun resolvePreviewStampColor(mode: ScanlineMode): Color = when (mode) {
    ScanlineMode.PHOSPHOR_AMBER -> Color(0xFFFFB340)
    ScanlineMode.CINEMA_16MM,
    ScanlineMode.FILM_70S_COLOR -> Color(0xFFF3EBD8)
    else -> Color(0xFF3BFF6F)
}
