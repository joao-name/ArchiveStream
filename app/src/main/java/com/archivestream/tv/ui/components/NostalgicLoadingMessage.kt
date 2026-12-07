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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.archivestream.tv.R
import com.archivestream.tv.ui.theme.VaultPalette
import kotlinx.coroutines.delay

enum class LoadingScenario(@ArrayRes val messagesArrayRes: Int) {
    HOME(R.array.loading_messages_home),
    DETAILS(R.array.loading_messages_details),
    PLAYER_BUFFERING(R.array.loading_messages_player),
    COLLECTION(R.array.loading_messages_collection),
    SEARCH(R.array.loading_messages_search),
    FAVORITES(R.array.loading_messages_favorites)
}

/**
 * Exibe mensagens nostálgicas de carregamento em ordem aleatória,
 * trocando automaticamente a cada 5 segundos se o carregamento demorar.
 */
@Composable
fun NostalgicLoadingMessage(
    scenario: LoadingScenario,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    color: Color = VaultPalette.MistSecondary,
    textAlign: TextAlign? = null,
    intervalMs: Long = 5_000L
) {
    val rawMessages = stringArrayResource(scenario.messagesArrayRes)
    val shuffledMessages = remember(scenario, rawMessages.contentHashCode()) {
        rawMessages.toList().shuffled().ifEmpty { listOf("...") }
    }
    var currentIndex by remember(scenario) { mutableIntStateOf(0) }

    LaunchedEffect(scenario, shuffledMessages, intervalMs) {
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
            style = style,
            color = color,
            textAlign = textAlign,
            modifier = modifier
        )
    } else {
        AnimatedContent(
            targetState = currentText,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "NostalgicLoadingFade",
            modifier = modifier
        ) { message ->
            Text(
                text = message,
                style = style,
                color = color,
                textAlign = textAlign
            )
        }
    }
}
