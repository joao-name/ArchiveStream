package com.archivestream.tv.ui.components

import android.provider.Settings
import androidx.compose.foundation.basicMarquee
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.tv.material3.Text

/**
 * Texto otimizado para 10-Foot UI em Android TV:
 * - Quando focado (ou [alwaysScroll] = true) e sem "Remover animações" do sistema: rola via marquee.
 * - Quando sem foco: usa TextOverflow.Ellipsis nativo (zero framebuffers offscreen na GPU).
 */
@Composable
fun ScrollingText(
    text: String,
    style: TextStyle,
    color: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    focused: Boolean = false,
    alwaysScroll: Boolean = false,
    unfocusedMaxLines: Int = 1,
    textAlign: TextAlign? = null,
    fontFamily: FontFamily? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null
) {
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }

    val shouldMarquee = (focused || alwaysScroll) && !reduceMotion

    val effectiveModifier = if (shouldMarquee) {
        modifier.basicMarquee(
            iterations = Int.MAX_VALUE,
            initialDelayMillis = 600
        )
    } else {
        modifier
    }

    Text(
        text = text,
        style = style,
        color = color,
        fontFamily = fontFamily,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = if (shouldMarquee) 1 else unfocusedMaxLines,
        softWrap = !shouldMarquee && unfocusedMaxLines > 1,
        overflow = if (shouldMarquee) TextOverflow.Clip else TextOverflow.Ellipsis,
        modifier = effectiveModifier
    )
}
