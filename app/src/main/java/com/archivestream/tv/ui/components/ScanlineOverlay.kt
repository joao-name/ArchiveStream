package com.archivestream.tv.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode

/**
 * Overlay Compose estático em pixels físicos (px) inteiros usando BitmapShader repetido.
 *
 * Utilizado no Modo Compatibilidade (sem GPU), como fallback automático caso o shader OpenGL falhe,
 * e na vinheta da Splash Screen. Escala o pitch e opacidade pela intensidade selecionada.
 */
@Composable
fun ScanlineOverlay(
    mode: ScanlineMode,
    modifier: Modifier = Modifier,
    intensity: RetroFilterIntensity = RetroFilterIntensity.MEDIUM
) {
    if (mode == ScanlineMode.OFF) return

    val tile = remember(mode, intensity) { buildScanlineTile(mode, intensity) }
    val showTubeCorners = remember(mode) { isTubeCornerMode(mode) }

    Spacer(
        modifier = modifier.drawWithCache {
            val patternBrush = ShaderBrush(
                ImageShader(
                    image = tile,
                    tileModeX = TileMode.Repeated,
                    tileModeY = TileMode.Repeated
                )
            )
            val tintColor = resolveOverlayTintColor(mode, intensity.multiplier)
            val vignetteBrush = resolveVignetteBrush(mode, intensity.multiplier, size.maxDimension)

            onDrawBehind {
                if (tintColor != null) {
                    drawRect(color = tintColor)
                }
                drawRect(brush = patternBrush)
                if (vignetteBrush != null) {
                    drawRect(brush = vignetteBrush)
                }
                if (showTubeCorners) {
                    val bezelRadius = size.minDimension * 0.045f
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.65f),
                        cornerRadius = CornerRadius(bezelRadius, bezelRadius),
                        style = Stroke(width = size.minDimension * 0.025f)
                    )
                }
            }
        }
    )
}

private fun isTubeCornerMode(mode: ScanlineMode): Boolean = when (mode) {
    ScanlineMode.CRT_TV_480I,
    ScanlineMode.ARCADE_CRT_80S,
    ScanlineMode.RF_ANTENNA,
    ScanlineMode.PHOSPHOR_GREEN,
    ScanlineMode.PHOSPHOR_AMBER -> true
    else -> false
}

private fun resolveOverlayTintColor(mode: ScanlineMode, multiplier: Float): Color? {
    val raw = mode.tintColorArgb
    if (raw == 0L) return null
    val base = Color(raw)
    return base.copy(alpha = (base.alpha * multiplier).coerceIn(0f, 0.48f))
}

private fun resolveVignetteBrush(
    mode: ScanlineMode,
    multiplier: Float,
    maxDim: Float
): Brush? {
    val scaledAlpha = (mode.vignetteAlpha * multiplier).coerceIn(0f, 0.70f)
    if (scaledAlpha <= 0f) return null
    return Brush.radialGradient(
        colorStops = arrayOf(
            0.52f to Color.Transparent,
            1.00f to Color.Black.copy(alpha = scaledAlpha)
        ),
        radius = maxDim * 0.72f
    )
}

private fun buildScanlineTile(mode: ScanlineMode, intensity: RetroFilterIntensity): ImageBitmap {
    val multiplier = intensity.multiplier
    return when (mode) {
        ScanlineMode.OFF -> Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).asImageBitmap()
        ScanlineMode.SCANLINE_240P_PX -> buildPixelPerfect240pTile(intensity)
        ScanlineMode.SCANLINE_480I_PX -> buildPixelPerfect480iTile(intensity)
        ScanlineMode.SCANLINE_RGB_PX -> buildPixelPerfectRgbTile(intensity)
        ScanlineMode.CRT_TV_480I -> buildCrt480iTile(multiplier)
        ScanlineMode.ARCADE_CRT_80S -> buildArcadeCrtTile(multiplier)
        ScanlineMode.VHS_TAPE -> buildVhsTapeTile(multiplier)
        ScanlineMode.RF_ANTENNA -> buildRfAntennaTile(multiplier)
        ScanlineMode.PHOSPHOR_GREEN -> buildPhosphorTile(0xFF_28FF5C, multiplier)
        ScanlineMode.PHOSPHOR_AMBER -> buildPhosphorTile(0xFF_FF9E22, multiplier)
        ScanlineMode.CINEMA_16MM -> buildFilmGrainTile(isWarm = false, multiplier = multiplier)
        ScanlineMode.FILM_70S_COLOR -> buildFilmGrainTile(isWarm = true, multiplier = multiplier)
        ScanlineMode.BROADCAST_PVM -> buildBroadcastPvmTile(multiplier)
    }
}

// Scanline 240p Pixel-Perfect: faixas inteiras 2px/2px (ou 3px/3px no modo Forte), sem alterar cores
private fun buildPixelPerfect240pTile(intensity: RetroFilterIntensity): ImageBitmap {
    val height = if (intensity == RetroFilterIntensity.STRONG) 6 else 4
    val darkRows = height / 2
    val alpha = when (intensity) {
        RetroFilterIntensity.SUBTLE -> 0.34f
        RetroFilterIntensity.MEDIUM -> 0.48f
        RetroFilterIntensity.STRONG -> 0.58f
    }
    val bmp = Bitmap.createBitmap(1, height, Bitmap.Config.ARGB_8888)
    val dark = Color.Black.copy(alpha = alpha).toArgb()
    for (y in 0 until height) {
        bmp.setPixel(0, y, if (y < darkRows) dark else android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

// Scanline 480i Limpo: linhas finas e espaçadas mantendo máximo brilho da cena
private fun buildPixelPerfect480iTile(intensity: RetroFilterIntensity): ImageBitmap {
    val height = if (intensity == RetroFilterIntensity.STRONG) 5 else 4
    val darkRows = if (intensity == RetroFilterIntensity.STRONG) 2 else 1
    val alpha = when (intensity) {
        RetroFilterIntensity.SUBTLE -> 0.22f
        RetroFilterIntensity.MEDIUM -> 0.32f
        RetroFilterIntensity.STRONG -> 0.36f
    }
    val bmp = Bitmap.createBitmap(1, height, Bitmap.Config.ARGB_8888)
    val dark = Color.Black.copy(alpha = alpha).toArgb()
    for (y in 0 until height) {
        bmp.setPixel(0, y, if (y < darkRows) dark else android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

// Grade RGB Pixel-Perfect: scanlines finas + micro-grade vertical RGB em pixels físicos inteiros
private fun buildPixelPerfectRgbTile(intensity: RetroFilterIntensity): ImageBitmap {
    val height = if (intensity == RetroFilterIntensity.STRONG) 6 else 4
    val darkRows = if (intensity == RetroFilterIntensity.STRONG) 2 else 1
    val scanAlpha = when (intensity) {
        RetroFilterIntensity.SUBTLE -> 0.28f
        RetroFilterIntensity.MEDIUM -> 0.38f
        RetroFilterIntensity.STRONG -> 0.44f
    }
    val rgbAlpha = when (intensity) {
        RetroFilterIntensity.SUBTLE -> 0.11f
        RetroFilterIntensity.MEDIUM -> 0.16f
        RetroFilterIntensity.STRONG -> 0.20f
    }
    val bmp = Bitmap.createBitmap(6, height, Bitmap.Config.ARGB_8888)
    val scan = Color.Black.copy(alpha = scanAlpha).toArgb()
    val r = Color(0xFF_FF3B30).copy(alpha = rgbAlpha).toArgb()
    val g = Color(0xFF_34C759).copy(alpha = rgbAlpha).toArgb()
    val b = Color(0xFF_007AFF).copy(alpha = rgbAlpha).toArgb()
    val rgbRow = intArrayOf(r, r, g, g, b, b)
    for (y in 0 until height) {
        fillRgbRow(bmp, y, darkRows, height - 1, scan, rgbRow)
    }
    return bmp.asImageBitmap()
}

private fun fillRgbRow(
    bmp: Bitmap,
    y: Int,
    darkRows: Int,
    lastRow: Int,
    scanColor: Int,
    rgbRow: IntArray
) {
    for (x in 0 until 6) {
        val px = when {
            y < darkRows -> scanColor
            y == lastRow -> android.graphics.Color.TRANSPARENT
            else -> rgbRow[x]
        }
        bmp.setPixel(x, y, px)
    }
}

// TV de Tubo 480i: grade 6x6 bem visível a 3m com tríades RGB suaves + scanline marcada
private fun buildCrt480iTile(multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(6, 6, Bitmap.Config.ARGB_8888)
    val dark = scaledBlack(0.30f, multiplier)
    val soft = scaledBlack(0.16f, multiplier)
    val r = scaledTint(0xFF_FF453A, 0.14f, multiplier)
    val g = scaledTint(0xFF_32D74B, 0.14f, multiplier)
    val b = scaledTint(0xFF_0A84FF, 0.14f, multiplier)
    val rowA = intArrayOf(r, soft, g, soft, b, soft)
    val rowB = intArrayOf(soft, b, soft, r, soft, g)
    for (x in 0 until 6) {
        bmp.setPixel(x, 0, dark)
        bmp.setPixel(x, 1, rowA[x])
        bmp.setPixel(x, 2, rowA[x])
        bmp.setPixel(x, 3, dark)
        bmp.setPixel(x, 4, rowB[x])
        bmp.setPixel(x, 5, rowB[x])
    }
    return bmp.asImageBitmap()
}

// Arcade CRT 240p: scanlines grossas e marcantes (3 px escuros em pitch de 6 px) + micro-grade RGB
private fun buildArcadeCrtTile(multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(6, 6, Bitmap.Config.ARGB_8888)
    val heavy = scaledBlack(0.48f, multiplier)
    val mid = scaledBlack(0.26f, multiplier)
    val r = scaledTint(0xFF_FF3B30, 0.12f, multiplier)
    val g = scaledTint(0xFF_34C759, 0.12f, multiplier)
    val b = scaledTint(0xFF_007AFF, 0.12f, multiplier)
    val rgbRow = intArrayOf(r, r, g, g, b, b)
    for (x in 0 until 6) {
        bmp.setPixel(x, 0, heavy)
        bmp.setPixel(x, 1, heavy)
        bmp.setPixel(x, 2, mid)
        bmp.setPixel(x, 3, rgbRow[x])
        bmp.setPixel(x, 4, android.graphics.Color.TRANSPARENT)
        bmp.setPixel(x, 5, android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

// Fita VHS: linhas analógicas espaçadas + sangramento horizontal R/B + calor NTSC
private fun buildVhsTapeTile(multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(6, 4, Bitmap.Config.ARGB_8888)
    val dark = scaledBlack(0.26f, multiplier)
    val warm = scaledTint(0xFF_FFB347, 0.12f, multiplier)
    val bleedR = scaledTint(0xFF_FF3B30, 0.10f, multiplier)
    val bleedB = scaledTint(0xFF_007AFF, 0.10f, multiplier)
    val chromaRow = intArrayOf(bleedR, warm, warm, warm, bleedB, warm)
    for (x in 0 until 6) {
        bmp.setPixel(x, 0, dark)
        bmp.setPixel(x, 1, chromaRow[x])
        bmp.setPixel(x, 2, warm)
        bmp.setPixel(x, 3, android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

// Sinal RF / Antena VHF: micro-chuvisco pontilhado + scanline suave
private fun buildRfAntennaTile(multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(8, 6, Bitmap.Config.ARGB_8888)
    val dark = scaledBlack(0.28f, multiplier)
    val fleck = scaledTint(0xFF_FFFFFF, 0.16f, multiplier)
    val shadow = scaledBlack(0.12f, multiplier)
    for (x in 0 until 8) {
        bmp.setPixel(x, 0, dark)
        bmp.setPixel(x, 1, if (x % 3 == 0) fleck else android.graphics.Color.TRANSPARENT)
        bmp.setPixel(x, 2, shadow)
        bmp.setPixel(x, 3, dark)
        bmp.setPixel(x, 4, if (x == 5) fleck else android.graphics.Color.TRANSPARENT)
        bmp.setPixel(x, 5, android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

// Monitores P39 (Verde) / P3 (Âmbar): scanlines nítidas + brilho de fósforo
private fun buildPhosphorTile(phosphorHex: Long, multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(2, 6, Bitmap.Config.ARGB_8888)
    val dark = scaledBlack(0.46f, multiplier)
    val mid = scaledBlack(0.22f, multiplier)
    val glow = scaledTint(phosphorHex, 0.22f, multiplier)
    for (x in 0 until 2) {
        bmp.setPixel(x, 0, dark)
        bmp.setPixel(x, 1, dark)
        bmp.setPixel(x, 2, mid)
        bmp.setPixel(x, 3, glow)
        bmp.setPixel(x, 4, glow)
        bmp.setPixel(x, 5, android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

// Película 16mm / 70s: micro-textura orgânica de grão sem linhas horizontais de TV
private fun buildFilmGrainTile(isWarm: Boolean, multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
    val grainDark = scaledBlack(0.14f, multiplier)
    val grainLight = scaledTint(if (isWarm) 0xFF_FFD89B else 0xFF_E6E0D4, 0.10f, multiplier)
    for (y in 0 until 8) {
        for (x in 0 until 8) {
            bmp.setPixel(x, y, filmGrainPixelColor(x, y, grainDark, grainLight))
        }
    }
    return bmp.asImageBitmap()
}

private fun filmGrainPixelColor(x: Int, y: Int, grainDark: Int, grainLight: Int): Int =
    when ((x * 13 + y * 29) % 11) {
        0 -> grainDark
        4 -> grainLight
        else -> android.graphics.Color.TRANSPARENT
    }

// Estúdio PVM: scanlines finas e precisas + Aperture Grille vertical RGB nítido
private fun buildBroadcastPvmTile(multiplier: Float): ImageBitmap {
    val bmp = Bitmap.createBitmap(6, 4, Bitmap.Config.ARGB_8888)
    val sharp = scaledBlack(0.38f, multiplier)
    val r = scaledTint(0xFF_FF3B30, 0.14f, multiplier)
    val g = scaledTint(0xFF_34C759, 0.14f, multiplier)
    val b = scaledTint(0xFF_007AFF, 0.14f, multiplier)
    val grille = intArrayOf(r, r, g, g, b, b)
    for (x in 0 until 6) {
        bmp.setPixel(x, 0, sharp)
        bmp.setPixel(x, 1, grille[x])
        bmp.setPixel(x, 2, grille[x])
        bmp.setPixel(x, 3, android.graphics.Color.TRANSPARENT)
    }
    return bmp.asImageBitmap()
}

private fun scaledBlack(baseAlpha: Float, multiplier: Float): Int =
    Color.Black.copy(alpha = (baseAlpha * multiplier).coerceIn(0.05f, 0.72f)).toArgb()

private fun scaledTint(hexArgb: Long, baseAlpha: Float, multiplier: Float): Int =
    Color(hexArgb).copy(alpha = (baseAlpha * multiplier).coerceIn(0.03f, 0.45f)).toArgb()
