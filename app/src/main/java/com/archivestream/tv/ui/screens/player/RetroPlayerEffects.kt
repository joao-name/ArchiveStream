package com.archivestream.tv.ui.screens.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.OsdTextShadow
import kotlinx.coroutines.delay

/**
 * Carimbo OSD clássico estilo TV/VCR no canto superior esquerdo (ex.: "AV1 · 480i", "PLAY ▶ SP · VHS").
 */
@Composable
internal fun RetroChannelOsdStamp(
    mode: ScanlineMode,
    triggerKey: Any?,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(mode, triggerKey) {
        if (mode == ScanlineMode.OFF || triggerKey == null) {
            visible = false
            return@LaunchedEffect
        }
        visible = true
        delay(2_200L)
        visible = false
    }

    AnimatedVisibility(
        visible = visible && mode != ScanlineMode.OFF,
        enter = fadeIn(animationSpec = tween(durationMillis = 120)),
        exit = fadeOut(animationSpec = tween(durationMillis = 400)),
        modifier = modifier
    ) {
        Text(
            text = mode.osdStampText,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = ArchiveVtDisplayFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal,
                shadow = OsdTextShadow
            ),
            color = resolveOsdStampColor(mode),
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Pulso rápido (~220 ms) de sintonia/estática CRT ao iniciar ou trocar de vídeo com filtro ativo.
 */
@Composable
internal fun RetroTuningFlashOverlay(
    triggerKey: Any?,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    var active by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey, enabled) {
        if (!enabled || triggerKey == null) {
            active = false
            return@LaunchedEffect
        }
        active = true
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 220)
        )
        active = false
    }

    if (!active) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val p = progress.value
        val fade = (1f - p).coerceIn(0f, 1f)
        if (fade <= 0.01f) return@Canvas

        // Faixa horizontal rápida de feixe CRT descendo na sintonia inicial
        val beamY = size.height * (0.20f + 0.60f * p)
        drawRect(
            color = Color.White.copy(alpha = 0.24f * fade),
            topLeft = Offset(0f, (beamY - 12f).coerceAtLeast(0f)),
            size = Size(size.width, 24f)
        )

        // Faixas discretas de estática analógica que somem imediatamente
        val bandHeights = floatArrayOf(0.14f, 0.42f, 0.74f)
        bandHeights.forEachIndexed { idx, ratio ->
            val yPos = size.height * ((ratio + p * 0.15f) % 1f)
            val bandAlpha = (0.14f - idx * 0.02f) * fade
            drawRect(
                color = Color(0xFFDDE8FF).copy(alpha = bandAlpha),
                topLeft = Offset(0f, yPos),
                size = Size(size.width, 6f)
            )
        }
    }
}

private fun resolveOsdStampColor(mode: ScanlineMode): Color = when (mode) {
    ScanlineMode.PHOSPHOR_AMBER -> Color(0xFFFFB340)
    ScanlineMode.CINEMA_16MM,
    ScanlineMode.FILM_70S_COLOR -> Color(0xFFF3EBD8)
    else -> Color(0xFF3BFF6F)
}
