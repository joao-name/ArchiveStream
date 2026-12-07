package com.archivestream.tv.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.ThemeSplashArchetype
import com.archivestream.tv.domain.model.splashArchetype
import com.archivestream.tv.ui.theme.ArchiveTabularFontFamily
import com.archivestream.tv.ui.theme.ArchiveVtDisplayFontFamily
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultColorScheme
import com.archivestream.tv.ui.theme.colorSchemeFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val LocalSplashPreviewTrigger = compositionLocalOf<() -> Unit> { {} }

/**
 * Formata a versão exibida em todas as Splash Screens diretamente a partir de BuildConfig.VERSION_NAME.
 * Toda atualização de versionName em app/build.gradle.kts reflete automaticamente em todos os arquétipos.
 */
fun formatSplashVersion(versionName: String = BuildConfig.VERSION_NAME): String {
    val clean = versionName.trim().removePrefix("v").removePrefix("V")
    return if (clean.isEmpty()) "" else "v$clean"
}

/**
 * Política pura de temporização da Splash Screen:
 * - Mantém um tempo mínimo para completar a entrada visual.
 * - Encerra assim que o primeiro conteúdo da Home fica pronto (após o mínimo).
 * - Garante um teto máximo mesmo em rede lenta ou offline.
 */
data class SplashTimingPolicy(
    val minDurationMs: Long = 2_400L,
    val maxDurationMs: Long = 7_500L,
    val skipUnlockMs: Long = 500L
) {
    fun canSkip(elapsedMs: Long): Boolean = elapsedMs >= skipUnlockMs

    fun shouldDismiss(elapsedMs: Long, isContentReady: Boolean): Boolean =
        elapsedMs >= maxDurationMs || (isContentReady && elapsedMs >= minDurationMs)

    fun nextCheckDelayMs(elapsedMs: Long, isContentReady: Boolean): Long {
        if (shouldDismiss(elapsedMs, isContentReady)) return 0L
        return if (isContentReady) {
            (minDurationMs - elapsedMs).coerceAtLeast(0L)
        } else {
            (maxDurationMs - elapsedMs).coerceAtLeast(0L)
        }
    }
}

val SplashPreviewTimingPolicy = SplashTimingPolicy(
    minDurationMs = 4_800L,
    maxDurationMs = 4_800L,
    skipUnlockMs = 500L
)

private val SmpteBroadcastBars = listOf(
    Color(0xFFD4D4D8), // 75% White / Silver
    Color(0xFFD9B63E), // Yellow
    Color(0xFF4AB6C8), // Cyan
    Color(0xFF4BA85E), // Green
    Color(0xFFB656A8), // Magenta
    Color(0xFFC94A4A), // Red
    Color(0xFF3E68C7)  // Blue
)

private val TeletextFastextColors = listOf(
    Color(0xFFEF4444),
    Color(0xFF00CC52),
    Color(0xFFFFFF00),
    Color(0xFF00FFFF)
)

private val SplashMetaMutedColor = Color(0xFF71717A)
private val SplashEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun ArchiveSplashOverlay(
    visible: Boolean,
    isContentReady: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    appTheme: AppTheme = AppTheme.CABO_90S,
    splashStyle: SplashStyle = SplashStyle.THEME_ADAPTIVE,
    versionName: String = BuildConfig.VERSION_NAME,
    policy: SplashTimingPolicy = SplashTimingPolicy()
) {
    AnimatedVisibility(
        visible = visible,
        enter = EnterTransition.None,
        exit = fadeOut(animationSpec = tween(durationMillis = 280, easing = SplashEaseOut)),
        modifier = modifier
    ) {
        ArchiveSplashOverlayContent(
            isContentReady = isContentReady,
            onDismiss = onDismiss,
            appTheme = appTheme,
            splashStyle = splashStyle,
            versionName = versionName,
            policy = policy
        )
    }
}

@Composable
private fun ArchiveSplashOverlayContent(
    isContentReady: Boolean,
    onDismiss: () -> Unit,
    appTheme: AppTheme,
    splashStyle: SplashStyle,
    versionName: String,
    policy: SplashTimingPolicy
) {
    val startTimeMs = remember { SystemClock.elapsedRealtime() }
    var dismissed by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val primaryProgress = remember { Animatable(0f) }
    val secondaryProgress = remember { Animatable(0f) }
    val metaAlpha = remember { Animatable(0f) }

    val triggerDismiss = {
        if (!dismissed) {
            dismissed = true
            onDismiss()
        }
    }

    SplashIntroAnimationsEffect(
        isContentReady = isContentReady,
        focusRequester = focusRequester,
        primaryProgress = primaryProgress,
        secondaryProgress = secondaryProgress,
        metaAlpha = metaAlpha
    )
    SplashAutoDismissEffect(
        startTimeMs = startTimeMs,
        isContentReady = isContentReady,
        dismissed = dismissed,
        policy = policy,
        onDismiss = triggerDismiss
    )

    val versionText = remember(versionName) { formatSplashVersion(versionName) }
    val scheme = remember(appTheme) { colorSchemeFor(appTheme) }
    val baseBg = if (splashStyle == SplashStyle.BRAND_SMPTE) Color.Black else scheme.slateBackground
    val messageBucket = remember(appTheme, splashStyle) {
        resolveSplashMessageBucket(appTheme, splashStyle)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBg)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                handleSplashPreviewKeyEvent(
                    keyEvent = keyEvent,
                    startTimeMs = startTimeMs,
                    policy = policy,
                    onSkip = triggerDismiss
                )
            }
    ) {
        SplashArchetypeRouter(
            splashStyle = splashStyle,
            appTheme = appTheme,
            scheme = scheme,
            versionName = versionName,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress.value,
            secondaryProgress = secondaryProgress.value,
            metaAlpha = metaAlpha.value
        )
    }
}

@Composable
private fun SplashIntroAnimationsEffect(
    isContentReady: Boolean,
    focusRequester: FocusRequester,
    primaryProgress: androidx.compose.animation.core.Animatable<Float, *>,
    secondaryProgress: androidx.compose.animation.core.Animatable<Float, *>,
    metaAlpha: androidx.compose.animation.core.Animatable<Float, *>
) {
    val latestContentReady by rememberUpdatedState(isContentReady)

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
        launch {
            delay(60L)
            primaryProgress.animateTo(1f, tween(durationMillis = 340, easing = SplashEaseOut))
        }
        launch {
            delay(200L)
            if (latestContentReady) return@launch
            secondaryProgress.animateTo(0.82f, tween(durationMillis = 1_400, easing = SplashEaseOut))
            if (!latestContentReady) {
                secondaryProgress.animateTo(0.94f, tween(durationMillis = 4_500, easing = LinearEasing))
            }
        }
        launch {
            delay(300L)
            metaAlpha.animateTo(1f, tween(durationMillis = 280, easing = SplashEaseOut))
        }
    }

    LaunchedEffect(isContentReady) {
        if (!isContentReady) return@LaunchedEffect
        delay(200L)
        val duration = if (secondaryProgress.value < 0.5f) 680 else 240
        secondaryProgress.animateTo(1f, tween(durationMillis = duration, easing = SplashEaseOut))
    }
}

@Composable
private fun SplashAutoDismissEffect(
    startTimeMs: Long,
    isContentReady: Boolean,
    dismissed: Boolean,
    policy: SplashTimingPolicy,
    onDismiss: () -> Unit
) {
    LaunchedEffect(isContentReady, dismissed) {
        if (dismissed) return@LaunchedEffect
        val elapsed = (SystemClock.elapsedRealtime() - startTimeMs).coerceAtLeast(0L)
        val remaining = policy.nextCheckDelayMs(elapsed, isContentReady)
        if (remaining > 0L) {
            delay(remaining)
        }
        onDismiss()
    }
}

private fun handleSplashPreviewKeyEvent(
    keyEvent: androidx.compose.ui.input.key.KeyEvent,
    startTimeMs: Long,
    policy: SplashTimingPolicy,
    onSkip: () -> Unit
): Boolean {
    val key = keyEvent.key
    if (key == Key.VolumeUp || key == Key.VolumeDown || key == Key.VolumeMute) {
        return false
    }
    if (keyEvent.type != KeyEventType.KeyDown || !isSplashSkipKey(key)) {
        return true
    }
    val elapsed = (SystemClock.elapsedRealtime() - startTimeMs).coerceAtLeast(0L)
    if (policy.canSkip(elapsed)) {
        onSkip()
    }
    return true
}

private fun isSplashSkipKey(key: Key): Boolean =
    key == Key.DirectionCenter || key == Key.Enter || key == Key.NumPadEnter || key == Key.Back

@Composable
private fun SplashArchetypeRouter(
    splashStyle: SplashStyle,
    appTheme: AppTheme,
    scheme: VaultColorScheme,
    versionName: String,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float,
    metaAlpha: Float
) {
    if (splashStyle == SplashStyle.BRAND_SMPTE) {
        BroadcastSmpteSplashContent(
            versionName = versionName,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress,
            metaAlpha = metaAlpha
        )
        return
    }
    when (appTheme.splashArchetype()) {
        ThemeSplashArchetype.DECODER_EPG -> DecoderEpgSplashContent(
            scheme = scheme,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress,
            metaAlpha = metaAlpha
        )
        ThemeSplashArchetype.PHOSPHOR_VCR -> PhosphorVcrSplashContent(
            appTheme = appTheme,
            scheme = scheme,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress,
            metaAlpha = metaAlpha
        )
        ThemeSplashArchetype.DVR_CINEMA -> DvrCinemaSplashContent(
            scheme = scheme,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress,
            metaAlpha = metaAlpha
        )
        ThemeSplashArchetype.CLASSIC_WIN32 -> ClassicWin32SplashContent(
            scheme = scheme,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress
        )
        ThemeSplashArchetype.AERO_AQUA -> AeroAquaSplashContent(
            isAqua = appTheme == AppTheme.MACOS_AQUA,
            scheme = scheme,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress
        )
        ThemeSplashArchetype.Y2K_SOFTCLUB -> Y2kSoftClubSplashContent(
            scheme = scheme,
            versionText = versionText,
            messageBucket = messageBucket,
            primaryProgress = primaryProgress,
            secondaryProgress = secondaryProgress,
            metaAlpha = metaAlpha
        )
    }
}

@Composable
private fun BroadcastSmpteSplashContent(
    versionName: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float,
    metaAlpha: Float
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-8).dp)
                .width(IntrinsicSize.Max),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        alpha = primaryProgress
                        translationY = (1f - primaryProgress) * 6.dp.toPx()
                    }
                    .border(
                        width = 3.dp,
                        color = Color.White,
                        shape = RectangleShape
                    )
                    .background(Color.Black)
                    .padding(horizontal = 36.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "ARCHIVESTREAM",
                    fontFamily = ArchiveVtDisplayFontFamily,
                    fontSize = 56.sp,
                    lineHeight = 56.sp,
                    letterSpacing = 4.sp,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .graphicsLayer {
                        scaleX = secondaryProgress
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
            ) {
                SmpteBroadcastBars.forEach { barColor ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(barColor)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    horizontal = TvSpacing.OverscanHorizontal,
                    vertical = TvSpacing.OverscanVertical
                )
                .graphicsLayer { alpha = metaAlpha },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SplashRotatingMessage(
                bucket = messageBucket,
                fontSize = 13.sp,
                color = SplashMetaMutedColor,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            )
            Text(
                text = stringResource(R.string.splash_format_version, versionName.removePrefix("v").removePrefix("V")),
                fontFamily = ArchiveTabularFontFamily,
                fontSize = 13.sp,
                color = SplashMetaMutedColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun DecoderEpgSplashContent(
    scheme: VaultColorScheme,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float,
    metaAlpha: Float
) {
    val accent = if (scheme.theme == AppTheme.TVGUIDE_SILVER_2006) {
        scheme.highlightYellowBright
    } else {
        scheme.highlightYellow
    }
    val corner = if (scheme.isFlatSharp) 0.dp else scheme.panelCornerRadius.coerceAtMost(8.dp)
    val frameShape = RoundedCornerShape(corner)
    val segCount = 12
    val litCount = (secondaryProgress * segCount).toInt().coerceIn(0, segCount)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.slateBackground)
            .padding(
                horizontal = TvSpacing.OverscanHorizontal,
                vertical = TvSpacing.OverscanVertical
            )
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .graphicsLayer { alpha = metaAlpha },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .border(2.dp, accent, frameShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "A S",
                    fontFamily = ArchiveVtDisplayFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 22.sp,
                    color = accent,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = versionText,
                fontFamily = ArchiveTabularFontFamily,
                fontSize = 14.sp,
                color = scheme.mistSecondary,
                maxLines = 1,
                softWrap = false
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    alpha = primaryProgress
                    translationY = (1f - primaryProgress) * 6.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(frameShape)
                    .background(scheme.panelTop)
                    .border(2.5.dp, scheme.slateOutline, frameShape)
                    .padding(horizontal = 36.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "ARCHIVESTREAM",
                    fontFamily = ArchiveVtDisplayFontFamily,
                    fontSize = 52.sp,
                    lineHeight = 52.sp,
                    letterSpacing = 3.sp,
                    color = scheme.manilaFocus,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(segCount) { index ->
                    val isLit = index < litCount
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(8.dp)
                            .background(accent.copy(alpha = if (isLit) 1f else 0.16f))
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer { alpha = metaAlpha },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SplashRotatingMessage(
                bucket = messageBucket,
                fontSize = 13.sp,
                color = scheme.mistSecondary,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            )
            Text(
                text = stringResource(R.string.splash_channel_ratio),
                fontFamily = ArchiveTabularFontFamily,
                fontSize = 13.sp,
                color = scheme.mistSecondary,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun PhosphorVcrSplashContent(
    appTheme: AppTheme,
    scheme: VaultColorScheme,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float,
    metaAlpha: Float
) {
    when (appTheme) {
        AppTheme.TELETEXT_GREEN -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(
                        horizontal = TvSpacing.OverscanHorizontal,
                        vertical = TvSpacing.OverscanVertical
                    )
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Color(0xFF00E65C))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .graphicsLayer { alpha = metaAlpha },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.splash_channel_ratio),
                        fontFamily = ArchiveTabularFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = versionText,
                        fontFamily = ArchiveTabularFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            alpha = primaryProgress
                            translationY = (1f - primaryProgress) * 6.dp.toPx()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .border(2.dp, Color(0xFF00FF66), RectangleShape)
                            .background(Color.Black)
                            .padding(horizontal = 36.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "ARCHIVESTREAM",
                            fontFamily = ArchiveVtDisplayFontFamily,
                            fontSize = 54.sp,
                            lineHeight = 54.sp,
                            letterSpacing = 3.sp,
                            color = Color(0xFF00FF66),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SplashRotatingMessage(
                        bucket = messageBucket,
                        fontSize = 14.sp,
                        color = Color(0xFF00FFFF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer { alpha = metaAlpha },
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeletextFastextColors.forEach { barColor ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .background(barColor)
                        )
                    }
                }
            }
        }

        AppTheme.VHS_BLUE -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.slateBackground)
                    .padding(
                        horizontal = TvSpacing.OverscanHorizontal,
                        vertical = TvSpacing.OverscanVertical
                    )
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .graphicsLayer { alpha = metaAlpha },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PLAY ▶  SP",
                        fontFamily = ArchiveTabularFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "0:00:00",
                        fontFamily = ArchiveTabularFontFamily,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            alpha = primaryProgress
                            translationY = (1f - primaryProgress) * 6.dp.toPx()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ARCHIVESTREAM",
                        fontFamily = ArchiveVtDisplayFontFamily,
                        fontSize = 62.sp,
                        lineHeight = 62.sp,
                        letterSpacing = 4.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    SplashRotatingMessage(
                        bucket = messageBucket,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp,
                        color = Color(0xFFFFE600),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer { alpha = metaAlpha },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HI-FI STEREO",
                        fontFamily = ArchiveTabularFontFamily,
                        fontSize = 13.sp,
                        color = scheme.mistSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = versionText,
                        fontFamily = ArchiveTabularFontFamily,
                        fontSize = 13.sp,
                        color = scheme.mistSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        else -> {
            // Broadcast Âmbar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.slateBackground)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = TvSpacing.OverscanHorizontal,
                            vertical = TvSpacing.OverscanVertical
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = metaAlpha },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CH 01 · 525/60",
                            fontFamily = ArchiveTabularFontFamily,
                            fontSize = 13.sp,
                            color = scheme.mistSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "SYNC LOCK",
                            fontFamily = ArchiveTabularFontFamily,
                            fontSize = 13.sp,
                            color = scheme.mistSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                alpha = primaryProgress
                                translationY = (1f - primaryProgress) * 6.dp.toPx()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .border(2.dp, scheme.highlightYellow, RectangleShape)
                                .background(scheme.slateBackground)
                                .padding(horizontal = 36.dp, vertical = 16.dp)
                        ) {
                            Text(
                                text = "ARCHIVESTREAM",
                                fontFamily = ArchiveVtDisplayFontFamily,
                                fontSize = 54.sp,
                                lineHeight = 54.sp,
                                letterSpacing = 3.sp,
                                color = scheme.highlightYellow,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .width(260.dp)
                                .height(2.dp)
                                .graphicsLayer {
                                    scaleX = secondaryProgress
                                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                                }
                                .background(scheme.highlightYellow)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = metaAlpha },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SplashRotatingMessage(
                            bucket = messageBucket,
                            fontSize = 13.sp,
                            color = scheme.mistSecondary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 16.dp)
                        )
                        Text(
                            text = versionText,
                            fontFamily = ArchiveTabularFontFamily,
                            fontSize = 13.sp,
                            color = scheme.mistSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                ScanlineOverlay(
                    mode = ScanlineMode.SCANLINE_480I_PX,
                    intensity = RetroFilterIntensity.SUBTLE,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun DvrCinemaSplashContent(
    scheme: VaultColorScheme,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float,
    metaAlpha: Float
) {
    val plaqueShape = RoundedCornerShape(scheme.panelCornerRadius)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.slateBackground)
            .padding(
                horizontal = TvSpacing.OverscanHorizontal,
                vertical = TvSpacing.OverscanVertical
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(min = 520.dp, max = 640.dp)
                .graphicsLayer {
                    alpha = primaryProgress
                    translationY = (1f - primaryProgress) * 6.dp.toPx()
                }
                .clip(plaqueShape)
                .background(scheme.panelBottom)
                .border(1.5.dp, scheme.slateOutline, plaqueShape)
                .padding(horizontal = 44.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ARCHIVESTREAM",
                fontFamily = ArchiveVtDisplayFontFamily,
                fontSize = 54.sp,
                lineHeight = 54.sp,
                letterSpacing = 3.sp,
                color = scheme.manilaFocus,
                maxLines = 1,
                softWrap = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .graphicsLayer {
                        scaleX = secondaryProgress
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    }
                    .background(scheme.highlightYellowBright)
            )

            Spacer(modifier = Modifier.height(14.dp))

            SplashRotatingMessage(
                bucket = messageBucket,
                fontSize = 13.sp,
                color = scheme.mistSecondary,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = versionText,
            fontFamily = ArchiveTabularFontFamily,
            fontSize = 13.sp,
            color = scheme.mistSecondary.copy(alpha = 0.72f),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .graphicsLayer { alpha = metaAlpha }
        )
    }
}

@Composable
private fun ClassicWin32SplashContent(
    scheme: VaultColorScheme,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float
) {
    val blockCount = 14
    val litCount = (secondaryProgress * blockCount).toInt().coerceIn(0, blockCount)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.slateBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(540.dp)
                .graphicsLayer {
                    alpha = primaryProgress
                    translationY = (1f - primaryProgress) * 6.dp.toPx()
                }
                .background(scheme.panelTop)
                .drawWithContent {
                    drawContent()
                    val stroke = 2.dp.toPx()
                    drawLine(Color.White, Offset(0f, stroke / 2f), Offset(size.width, stroke / 2f), stroke)
                    drawLine(Color.White, Offset(stroke / 2f, 0f), Offset(stroke / 2f, size.height), stroke)
                    drawLine(Color.Black, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), stroke)
                    drawLine(Color.Black, Offset(size.width - stroke / 2f, 0f), Offset(size.width - stroke / 2f, size.height), stroke)
                }
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.epgHeaderBar)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ArchiveStream",
                    fontFamily = ArchiveTabularFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )

                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(scheme.panelTop)
                        .drawWithContent {
                            drawContent()
                            val stroke = 1.5.dp.toPx()
                            drawLine(Color.White, Offset(0f, stroke / 2f), Offset(size.width, stroke / 2f), stroke)
                            drawLine(Color.White, Offset(stroke / 2f, 0f), Offset(stroke / 2f, size.height), stroke)
                            drawLine(Color.Black, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), stroke)
                            drawLine(Color.Black, Offset(size.width - stroke / 2f, 0f), Offset(size.width - stroke / 2f, size.height), stroke)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×",
                        fontFamily = ArchiveTabularFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .border(2.dp, Color.Black, RectangleShape)
                        .background(Color.White)
                        .padding(horizontal = 28.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "ARCHIVESTREAM",
                        fontFamily = ArchiveVtDisplayFontFamily,
                        fontSize = 44.sp,
                        lineHeight = 44.sp,
                        letterSpacing = 3.sp,
                        color = Color.Black,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .background(Color.White)
                            .drawWithContent {
                                drawContent()
                                val stroke = 2.dp.toPx()
                                drawLine(Color(0xFF808080), Offset(0f, stroke / 2f), Offset(size.width, stroke / 2f), stroke)
                                drawLine(Color(0xFF808080), Offset(stroke / 2f, 0f), Offset(stroke / 2f, size.height), stroke)
                                drawLine(Color.White, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), stroke)
                                drawLine(Color.White, Offset(size.width - stroke / 2f, 0f), Offset(size.width - stroke / 2f, size.height), stroke)
                            }
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        repeat(blockCount) { index ->
                            val isLit = index < litCount
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (isLit) scheme.epgHeaderBar else Color.Transparent)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SplashRotatingMessage(
                            bucket = messageBucket,
                            fontSize = 13.sp,
                            color = scheme.mistSecondary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        )
                        Text(
                            text = versionText,
                            fontFamily = ArchiveTabularFontFamily,
                            fontSize = 13.sp,
                            color = scheme.mistSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AeroAquaSplashContent(
    isAqua: Boolean,
    scheme: VaultColorScheme,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float
) {
    val sheetShape = RoundedCornerShape(scheme.panelCornerRadius)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.slateBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(540.dp)
                .graphicsLayer {
                    alpha = primaryProgress
                    translationY = (1f - primaryProgress) * 6.dp.toPx()
                }
                .clip(sheetShape)
                .background(scheme.panelTop)
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color.White.copy(alpha = 0.24f),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .border(1.5.dp, scheme.slateOutline, sheetShape)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAqua) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .border(1.5.dp, scheme.highlightYellow, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "A S",
                            fontFamily = ArchiveVtDisplayFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 18.sp,
                            color = scheme.highlightYellow,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Text(
                    text = versionText,
                    fontFamily = ArchiveTabularFontFamily,
                    fontSize = 13.sp,
                    color = scheme.mistSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ARCHIVESTREAM",
                    fontFamily = ArchiveVtDisplayFontFamily,
                    fontSize = 50.sp,
                    lineHeight = 50.sp,
                    letterSpacing = 3.sp,
                    color = scheme.manilaFocus,
                    maxLines = 1,
                    softWrap = false
                )

                SplashRotatingMessage(
                    bucket = messageBucket,
                    fontSize = 13.sp,
                    color = scheme.mistSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(if (isAqua) Color(0xFFE2E8F0) else Color.Black.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = secondaryProgress
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        }
                        .clip(CircleShape)
                        .background(scheme.highlightYellow)
                )
            }
        }
    }
}

@Composable
private fun Y2kSoftClubSplashContent(
    scheme: VaultColorScheme,
    versionText: String,
    messageBucket: SplashMessageBucket,
    primaryProgress: Float,
    secondaryProgress: Float,
    metaAlpha: Float
) {
    val frameShape = RoundedCornerShape(scheme.panelCornerRadius)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.slateBackground)
            .padding(
                horizontal = TvSpacing.OverscanHorizontal,
                vertical = TvSpacing.OverscanVertical
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(frameShape)
                .border(1.dp, scheme.slateOutline.copy(alpha = 0.45f), frameShape)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .graphicsLayer { alpha = metaAlpha },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CH 01",
                    fontFamily = ArchiveTabularFontFamily,
                    fontSize = 13.sp,
                    color = scheme.mistSecondary,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "16:9",
                    fontFamily = ArchiveTabularFontFamily,
                    fontSize = 13.sp,
                    color = scheme.mistSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .graphicsLayer {
                        alpha = primaryProgress
                        translationY = (1f - primaryProgress) * 6.dp.toPx()
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ARCHIVESTREAM",
                    fontFamily = ArchiveVtDisplayFontFamily,
                    fontSize = 54.sp,
                    lineHeight = 54.sp,
                    letterSpacing = 3.sp,
                    color = scheme.manilaFocus,
                    maxLines = 1,
                    softWrap = false
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .width(260.dp)
                        .height(3.dp)
                        .background(scheme.slateOutline.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = secondaryProgress
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .background(scheme.highlightYellow)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .graphicsLayer { alpha = metaAlpha },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SplashRotatingMessage(
                    bucket = messageBucket,
                    fontSize = 13.sp,
                    color = scheme.mistSecondary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp)
                )
                Text(
                    text = versionText,
                    fontFamily = ArchiveTabularFontFamily,
                    fontSize = 13.sp,
                    color = scheme.mistSecondary,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
