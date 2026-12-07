package com.archivestream.tv.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.OsdGreenGlowShadow
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private val CrtPhosphorGreenBright = Color(0xFF52FF68)
private val CrtPhosphorGreenBorder = Color(0xFF2BD94B)
private val CrtPhosphorGreenDim = Color(0xFF1A5A24)
private val CrtPhosphorBackdrop = Color(0xD9040B05)

val LocalRetroVolumePreviewTrigger = compositionLocalOf<() -> Unit> { {} }

data class RetroVolumeOsdState(
    val currentVolume: Int = 0,
    val maxVolume: Int = 15,
    val isMuted: Boolean = false,
    val eventTick: Long = 0L
)

internal fun calculateRetroVolumeBars(
    currentVolume: Int,
    maxVolume: Int,
    isMuted: Boolean,
    totalBars: Int = 20
): Int {
    if (isMuted || maxVolume <= 0 || totalBars <= 0) return 0
    val clamped = currentVolume.coerceIn(0, maxVolume)
    return ((clamped.toFloat() / maxVolume.toFloat()) * totalBars)
        .roundToInt()
        .coerceIn(0, totalBars)
}

internal fun calculateRetroVolumePercent(
    currentVolume: Int,
    maxVolume: Int,
    isMuted: Boolean
): Int {
    if (isMuted || maxVolume <= 0) return 0
    val clamped = currentVolume.coerceIn(0, maxVolume)
    return ((clamped.toFloat() / maxVolume.toFloat()) * 100f)
        .roundToInt()
        .coerceIn(0, 100)
}

@Composable
fun RetroVolumeOsd(
    state: RetroVolumeOsdState,
    modifier: Modifier = Modifier,
    autoHideDelayMs: Long = 2400L
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(state.eventTick) {
        if (state.eventTick > 0L) {
            visible = true
            delay(autoHideDelayMs)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 100)),
        exit = fadeOut(animationSpec = tween(durationMillis = 220)),
        modifier = modifier
    ) {
        RetroVolumeOsdPanel(
            currentVolume = state.currentVolume,
            maxVolume = state.maxVolume,
            isMuted = state.isMuted
        )
    }
}

@Composable
fun RetroVolumeOsdPreviewBar(
    modifier: Modifier = Modifier
) {
    RetroVolumeOsdPanel(
        currentVolume = 12,
        maxVolume = 20,
        isMuted = false,
        modifier = modifier
    )
}

@Composable
private fun RetroVolumeOsdPanel(
    currentVolume: Int,
    maxVolume: Int,
    isMuted: Boolean,
    modifier: Modifier = Modifier,
    totalBars: Int = 20
) {
    val filledBars = calculateRetroVolumeBars(currentVolume, maxVolume, isMuted, totalBars)
    val percent = calculateRetroVolumePercent(currentVolume, maxVolume, isMuted)
    val effectivelyMuted = isMuted || currentVolume <= 0
    val labelText = if (effectivelyMuted) "MUTE" else "VOLUME"
    val valueText = if (effectivelyMuted) "--" else String.format(Locale.ROOT, "%02d", percent)

    val textStyle = MaterialTheme.typography.headlineMedium.copy(
        fontFamily = ArchiveVtDisplayFontFamily,
        fontSize = 28.sp,
        letterSpacing = 1.2.sp,
        shadow = OsdGreenGlowShadow
    )
    val panelShape = RoundedCornerShape(4.dp)

    Row(
        modifier = modifier
            .clip(panelShape)
            .background(CrtPhosphorBackdrop)
            .border(width = 1.5.dp, color = CrtPhosphorGreenBorder, shape = panelShape)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = resolveVolumeIcon(effectivelyMuted, percent),
            contentDescription = null,
            tint = CrtPhosphorGreenBright,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = labelText,
            style = textStyle,
            color = CrtPhosphorGreenBright,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(86.dp)
        )
        RetroVolumeSegmentsBar(totalBars = totalBars, filledBars = filledBars)
        Text(
            text = valueText,
            style = textStyle,
            color = CrtPhosphorGreenBright,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(42.dp)
        )
    }
}

private fun resolveVolumeIcon(effectivelyMuted: Boolean, percent: Int) = when {
    effectivelyMuted -> Icons.AutoMirrored.Rounded.VolumeOff
    percent <= 35 -> Icons.AutoMirrored.Rounded.VolumeDown
    else -> Icons.AutoMirrored.Rounded.VolumeUp
}

@Composable
private fun RetroVolumeSegmentsBar(totalBars: Int, filledBars: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(totalBars) { idx ->
            val isFilled = idx < filledBars
            Box(
                modifier = Modifier
                    .width(9.dp)
                    .height(if (isFilled) 22.dp else 10.dp)
                    .background(if (isFilled) CrtPhosphorGreenBright else CrtPhosphorGreenDim)
            )
        }
    }
}
