package com.archivestream.tv.ui.components

import android.provider.Settings
import androidx.annotation.ArrayRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.ThemeSplashArchetype
import com.archivestream.tv.domain.model.splashArchetype
import com.archivestream.tv.ui.theme.ArchiveTabularFontFamily
import kotlin.random.Random
import kotlinx.coroutines.delay

const val SPLASH_MESSAGE_INTERVAL_MS: Long = 2_100L

enum class SplashMessageBucket(@ArrayRes val messagesArrayRes: Int) {
    BRAND_SMPTE(R.array.splash_messages_brand_smpte),
    DECODER_EPG(R.array.splash_messages_decoder_epg),
    TELETEXT(R.array.splash_messages_teletext),
    VHS_BLUE(R.array.splash_messages_vhs_blue),
    AMBER_STUDIO(R.array.splash_messages_amber_studio),
    DVR_CINEMA(R.array.splash_messages_dvr_cinema),
    CLASSIC_WIN32(R.array.splash_messages_classic_win32),
    MACOS_AQUA(R.array.splash_messages_macos_aqua),
    AERO_MEDIA(R.array.splash_messages_aero_media),
    Y2K_SOFTCLUB(R.array.splash_messages_y2k_softclub)
}

fun resolveSplashMessageBucket(
    appTheme: AppTheme,
    splashStyle: SplashStyle
): SplashMessageBucket {
    if (splashStyle == SplashStyle.BRAND_SMPTE) {
        return SplashMessageBucket.BRAND_SMPTE
    }
    return when (appTheme.splashArchetype()) {
        ThemeSplashArchetype.DECODER_EPG -> SplashMessageBucket.DECODER_EPG
        ThemeSplashArchetype.PHOSPHOR_VCR -> when (appTheme) {
            AppTheme.TELETEXT_GREEN -> SplashMessageBucket.TELETEXT
            AppTheme.VHS_BLUE -> SplashMessageBucket.VHS_BLUE
            else -> SplashMessageBucket.AMBER_STUDIO
        }
        ThemeSplashArchetype.DVR_CINEMA -> SplashMessageBucket.DVR_CINEMA
        ThemeSplashArchetype.CLASSIC_WIN32 -> SplashMessageBucket.CLASSIC_WIN32
        ThemeSplashArchetype.AERO_AQUA -> if (appTheme == AppTheme.MACOS_AQUA) {
            SplashMessageBucket.MACOS_AQUA
        } else {
            SplashMessageBucket.AERO_MEDIA
        }
        ThemeSplashArchetype.Y2K_SOFTCLUB -> SplashMessageBucket.Y2K_SOFTCLUB
    }
}

fun shuffleSplashMessages(
    messages: List<String>,
    random: Random = Random.Default
): List<String> {
    val clean = messages.map { it.trim() }.filter { it.isNotEmpty() }
    return if (clean.isEmpty()) listOf("…") else clean.shuffled(random)
}

@Composable
fun SplashRotatingMessage(
    bucket: SplashMessageBucket,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = ArchiveTabularFontFamily,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    intervalMs: Long = SPLASH_MESSAGE_INTERVAL_MS
) {
    val rawMessages = stringArrayResource(bucket.messagesArrayRes)
    val shuffledMessages = remember(bucket, rawMessages.contentHashCode()) {
        shuffleSplashMessages(rawMessages.toList())
    }
    var currentIndex by remember(bucket) { mutableIntStateOf(0) }

    LaunchedEffect(bucket, shuffledMessages, intervalMs) {
        if (shuffledMessages.size <= 1) return@LaunchedEffect
        while (true) {
            delay(intervalMs)
            currentIndex = (currentIndex + 1) % shuffledMessages.size
        }
    }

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

    val currentText = shuffledMessages[currentIndex.coerceIn(0, shuffledMessages.lastIndex)]

    if (reduceMotion) {
        Text(
            text = currentText,
            fontFamily = fontFamily,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            color = color,
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
    } else {
        AnimatedContent(
            targetState = currentText,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "SplashRotatingMessage",
            modifier = modifier
        ) { message ->
            Text(
                text = message,
                fontFamily = fontFamily,
                fontSize = fontSize,
                letterSpacing = letterSpacing,
                color = color,
                textAlign = textAlign,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
