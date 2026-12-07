package com.archivestream.tv.ui.screens.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.ui.PlayerView
import com.archivestream.tv.domain.model.AudioTrackItem
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SelectedStream
import com.archivestream.tv.ui.components.ScanlineOverlay
import com.archivestream.tv.ui.theme.TvSpacing
import com.archivestream.tv.ui.theme.VaultPalette
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val exoPlayer = rememberArchiveExoPlayer(context)

    var controlsVisible by remember { mutableStateOf(true) }
    var lastInteractionTick by remember { mutableLongStateOf(0L) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showPlaylistDrawer by remember { mutableStateOf(false) }
    var showSynopsisPanel by remember { mutableStateOf(false) }
    var showScanlineMenu by remember { mutableStateOf(false) }
    var previewScanlineMode by remember { mutableStateOf<ScanlineMode?>(null) }
    var previewScanlineIntensity by remember { mutableStateOf<RetroFilterIntensity?>(null) }
    var glEffectAttached by remember(exoPlayer) { mutableStateOf(false) }
    var glShaderFallback by remember(exoPlayer) { mutableStateOf(false) }
    var stampConfirmTick by remember { mutableLongStateOf(0L) }
    var pendingBannerFocusTarget by remember { mutableStateOf(BannerFocusTarget.NONE) }
    var wallClockText by remember { mutableStateOf(formatWallClock()) }

    val retroUniformState = remember(exoPlayer) { RetroFilterUniformState() }
    val retroGlEffect = remember(retroUniformState) {
        RetroVideoGlEffect(retroUniformState) { glShaderFallback = true }
    }
    val effectiveScanlineMode = if (showScanlineMenu) {
        previewScanlineMode ?: uiState.scanlineMode
    } else {
        uiState.scanlineMode
    }
    val effectiveScanlineIntensity = if (showScanlineMenu) {
        previewScanlineIntensity ?: uiState.scanlineIntensity
    } else {
        uiState.scanlineIntensity
    }
    val gpuAllowed = uiState.gpuRetroFiltersEnabled && !glShaderFallback
    val gpuPipelineActive = gpuAllowed && glEffectAttached
    val shouldUseGpuShader = gpuPipelineActive && effectiveScanlineMode.usesGpuShader
    val showComposeOverlay = effectiveScanlineMode != ScanlineMode.OFF && !shouldUseGpuShader

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackFailed by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var currentMediaItemIndex by remember { mutableIntStateOf(0) }
    var upNextDismissed by remember(uiState.identifier, uiState.videoStream?.fileName) { mutableStateOf(false) }

    val hasPlaybackError = uiState.errorMessage != null || playbackFailed
    val surfaceFocusRequester = remember { FocusRequester() }
    val playPauseFocusRequester = remember { FocusRequester() }
    val playlistButtonFocusRequester = remember { FocusRequester() }
    val subtitleButtonFocusRequester = remember { FocusRequester() }
    val scanlineButtonFocusRequester = remember { FocusRequester() }

    PlayerKeepScreenOnEffect(isPlaying = isPlaying, isBuffering = isBuffering, hasError = hasPlaybackError)
    PlayerWallClockEffect(enabled = uiState.playerClockEnabled, onTick = { wallClockText = it })

    PlayerRetroVideoEffectController(
        exoPlayer = exoPlayer,
        isAudioMode = uiState.isAudioMode,
        isPlaying = isPlaying,
        effectiveMode = effectiveScanlineMode,
        effectiveIntensity = effectiveScanlineIntensity,
        gpuAllowed = gpuAllowed,
        shouldUseGpuShader = shouldUseGpuShader,
        glEffectAttached = glEffectAttached,
        uniformState = retroUniformState,
        onAttachedChanged = { glEffectAttached = it }
    )

    PlayerExoSessionEffects(
        context = context,
        exoPlayer = exoPlayer,
        uiState = uiState,
        upNextDismissed = upNextDismissed,
        controlsVisible = controlsVisible,
        durationMs = durationMs,
        glEffectAttached = glEffectAttached,
        viewModel = viewModel,
        onPlayingChanged = { isPlaying = it },
        onBufferingChanged = { isBuffering = it },
        onDurationChanged = { durationMs = it },
        onPositionChanged = { positionMs = it },
        onTrackIndexChanged = { currentMediaItemIndex = it },
        onVideoEffectFallback = {
            glShaderFallback = true
            glEffectAttached = false
        },
        onPlaybackFailed = {
            playbackFailed = true
            isBuffering = false
        }
    )

    PlayerMediaLoadersEffects(
        exoPlayer = exoPlayer,
        uiState = uiState,
        hasPlaybackError = hasPlaybackError,
        controlsVisible = controlsVisible,
        showPlaylistDrawer = showPlaylistDrawer,
        showScanlineMenu = showScanlineMenu,
        showSubtitleDialog = showSubtitleDialog,
        pendingBannerFocusTarget = pendingBannerFocusTarget,
        retroUniformState = retroUniformState,
        retroGlEffect = retroGlEffect,
        glEffectAttached = glEffectAttached,
        glShaderFallback = glShaderFallback,
        onGlEffectAttachedChanged = { glEffectAttached = it },
        playPauseFocusRequester = playPauseFocusRequester,
        surfaceFocusRequester = surfaceFocusRequester,
        onVideoPrepareReset = { startPos ->
            playbackFailed = false
            positionMs = startPos
            durationMs = 0L
        },
        onAudioPrepareStarted = { startIdx ->
            playbackFailed = false
            controlsVisible = true
            currentMediaItemIndex = startIdx
        }
    )

    PlayerFocusAndAutoHideEffects(
        controlsVisible = controlsVisible,
        lastInteractionTick = lastInteractionTick,
        isPlaying = isPlaying,
        showSubtitleDialog = showSubtitleDialog,
        showPlaylistDrawer = showPlaylistDrawer,
        showSynopsisPanel = showSynopsisPanel,
        showScanlineMenu = showScanlineMenu,
        pendingBannerFocusTarget = pendingBannerFocusTarget,
        uiState = uiState,
        surfaceFocusRequester = surfaceFocusRequester,
        playPauseFocusRequester = playPauseFocusRequester,
        playlistButtonFocusRequester = playlistButtonFocusRequester,
        subtitleButtonFocusRequester = subtitleButtonFocusRequester,
        scanlineButtonFocusRequester = scanlineButtonFocusRequester,
        onAutoHideControls = { controlsVisible = false },
        onDismissSubPanels = {
            showSynopsisPanel = false
            showScanlineMenu = false
            pendingBannerFocusTarget = BannerFocusTarget.NONE
        },
        onClearPendingFocus = { pendingBannerFocusTarget = BannerFocusTarget.NONE }
    )

    BackHandler {
        handlePlayerBackAction(
            showScanlineMenu = showScanlineMenu,
            showSynopsisPanel = showSynopsisPanel,
            showPlaylistDrawer = showPlaylistDrawer,
            showSubtitleDialog = showSubtitleDialog,
            isAudioMode = uiState.isAudioMode,
            controlsVisible = controlsVisible,
            onCloseScanlineMenu = {
                previewScanlineMode = null
                previewScanlineIntensity = null
                showScanlineMenu = false
                pendingBannerFocusTarget = BannerFocusTarget.SCANLINE
                lastInteractionTick++
            },
            onCloseSynopsis = {
                showSynopsisPanel = false
                lastInteractionTick++
            },
            onClosePlaylist = {
                showPlaylistDrawer = false
                controlsVisible = true
                pendingBannerFocusTarget = BannerFocusTarget.PLAYLIST
                lastInteractionTick++
            },
            onCloseSubtitles = {
                showSubtitleDialog = false
                controlsVisible = true
                pendingBannerFocusTarget = BannerFocusTarget.SUBTITLES
                lastInteractionTick++
            },
            onHideControls = { controlsVisible = false },
            onBack = onBack
        )
    }

    if (showSubtitleDialog && uiState.videoStream != null) {
        SubtitlePickerDialog(
            tracks = uiState.videoStream!!.subtitles,
            selectedId = uiState.selectedSubtitleId,
            onSelect = { id ->
                viewModel.selectSubtitle(id)
                showSubtitleDialog = false
                controlsVisible = true
                pendingBannerFocusTarget = BannerFocusTarget.SUBTITLES
                lastInteractionTick++
            },
            onDismiss = {
                showSubtitleDialog = false
                controlsVisible = true
                pendingBannerFocusTarget = BannerFocusTarget.SUBTITLES
                lastInteractionTick++
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (uiState.isAudioMode) VaultPalette.SlateBackground else Color.Black)
            .onPreviewKeyEvent { keyEvent ->
                handlePlayerPreviewKey(
                    action = keyEvent.nativeKeyEvent.action,
                    keyCode = keyEvent.nativeKeyEvent.keyCode,
                    exoPlayer = exoPlayer,
                    uiState = uiState,
                    viewModel = viewModel,
                    durationMs = durationMs,
                    controlsVisible = controlsVisible,
                    onInteraction = { lastInteractionTick++ },
                    onShowControls = { controlsVisible = true }
                )
            }
    ) {
        PlayerMainStage(
            uiState = uiState,
            exoPlayer = exoPlayer,
            keepScreenOn = shouldKeepScreenOn(isPlaying, isBuffering, hasPlaybackError),
            currentMediaItemIndex = currentMediaItemIndex,
            effectiveScanlineMode = effectiveScanlineMode,
            effectiveScanlineIntensity = effectiveScanlineIntensity,
            showComposeOverlay = showComposeOverlay,
            stampConfirmTick = stampConfirmTick,
            surfaceFocusRequester = surfaceFocusRequester
        )

        PlayerOverlaysHost(
            uiState = uiState,
            exoPlayer = exoPlayer,
            viewModel = viewModel,
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            hasPlaybackError = hasPlaybackError,
            controlsVisible = controlsVisible,
            showSynopsisPanel = showSynopsisPanel,
            showScanlineMenu = showScanlineMenu,
            effectiveScanlineMode = effectiveScanlineMode,
            effectiveScanlineIntensity = effectiveScanlineIntensity,
            showPlaylistDrawer = showPlaylistDrawer,
            upNextDismissed = upNextDismissed,
            positionMs = positionMs,
            durationMs = durationMs,
            wallClockText = wallClockText,
            playPauseFocusRequester = playPauseFocusRequester,
            playlistButtonFocusRequester = playlistButtonFocusRequester,
            subtitleButtonFocusRequester = subtitleButtonFocusRequester,
            scanlineButtonFocusRequester = scanlineButtonFocusRequester,
            onBack = onBack,
            onUpdatePosition = {
                positionMs = it
                lastInteractionTick++
            },
            onInteraction = { lastInteractionTick++ },
            onToggleSynopsis = {
                val next = !showSynopsisPanel
                showSynopsisPanel = next
                if (next) showScanlineMenu = false
                lastInteractionTick++
            },
            onOpenSubtitles = {
                showSynopsisPanel = false
                showScanlineMenu = false
                showSubtitleDialog = true
                lastInteractionTick++
            },
            onOpenPlaylist = {
                showSynopsisPanel = false
                showScanlineMenu = false
                showPlaylistDrawer = true
                lastInteractionTick++
            },
            onToggleScanlineMenu = {
                val next = !showScanlineMenu
                showScanlineMenu = next
                if (next) {
                    showSynopsisPanel = false
                } else {
                    previewScanlineMode = null
                    previewScanlineIntensity = null
                }
                lastInteractionTick++
            },
            onPreviewScanlineMode = { mode ->
                previewScanlineMode = mode
                lastInteractionTick++
            },
            onSelectScanline = { mode ->
                val finalIntensity = previewScanlineIntensity ?: uiState.scanlineIntensity
                previewScanlineMode = null
                previewScanlineIntensity = null
                viewModel.selectScanlineMode(mode)
                if (finalIntensity != uiState.scanlineIntensity) {
                    viewModel.selectScanlineIntensity(finalIntensity)
                }
                if (mode != ScanlineMode.OFF) stampConfirmTick++
                showScanlineMenu = false
                pendingBannerFocusTarget = BannerFocusTarget.SCANLINE
                lastInteractionTick++
            },
            onStepScanlineIntensity = { delta ->
                val current = previewScanlineIntensity ?: uiState.scanlineIntensity
                previewScanlineIntensity = current.step(delta)
                lastInteractionTick++
            },
            onDismissUpNext = { upNextDismissed = true },
            onSelectPlaylistTrack = { target ->
                showPlaylistDrawer = false
                controlsVisible = true
                pendingBannerFocusTarget = target
                lastInteractionTick++
            }
        )
    }
}

@Composable
private fun rememberArchiveExoPlayer(context: Context): ExoPlayer = remember(context) {
    val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(10_000, 25_000, 2_000, 4_000)
        .setTargetBufferBytes(16 * 1024 * 1024)
        .setPrioritizeTimeOverSizeThresholds(false)
        .build()
    ExoPlayer.Builder(context)
        .setLoadControl(loadControl)
        .build()
        .apply { playWhenReady = true }
}

@Composable
private fun PlayerKeepScreenOnEffect(
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasError: Boolean
) {
    val context = LocalContext.current
    val currentView = LocalView.current
    val keepScreenOn = shouldKeepScreenOn(isPlaying = isPlaying, isBuffering = isBuffering, hasError = hasError)

    DisposableEffect(currentView, keepScreenOn) {
        val activityWindow = context.findActivity()?.window
        currentView.keepScreenOn = keepScreenOn
        if (keepScreenOn) {
            activityWindow?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activityWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            currentView.keepScreenOn = false
            activityWindow?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

@Composable
private fun PlayerWallClockEffect(
    enabled: Boolean,
    onTick: (String) -> Unit
) {
    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        while (true) {
            onTick(formatWallClock())
            delay(15_000L)
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayerRetroVideoEffectController(
    exoPlayer: ExoPlayer,
    isAudioMode: Boolean,
    isPlaying: Boolean,
    effectiveMode: ScanlineMode,
    effectiveIntensity: RetroFilterIntensity,
    gpuAllowed: Boolean,
    shouldUseGpuShader: Boolean,
    glEffectAttached: Boolean,
    uniformState: RetroFilterUniformState,
    onAttachedChanged: (Boolean) -> Unit
) {
    SideEffect {
        uniformState.mode = if (shouldUseGpuShader) effectiveMode else ScanlineMode.OFF
        uniformState.intensity = effectiveIntensity
    }

    LaunchedEffect(isAudioMode, gpuAllowed, glEffectAttached) {
        if (!isAudioMode && glEffectAttached && !gpuAllowed) {
            runCatching { exoPlayer.setVideoEffects(emptyList()) }
            onAttachedChanged(false)
        }
    }

    LaunchedEffect(effectiveMode, effectiveIntensity, isPlaying, glEffectAttached, shouldUseGpuShader, isAudioMode) {
        val shouldRefreshPausedFrame = !isAudioMode && glEffectAttached && shouldUseGpuShader && !isPlaying
        if (!shouldRefreshPausedFrame) return@LaunchedEffect
        delay(80L)
        if (exoPlayer.playbackState == Player.STATE_READY) {
            exoPlayer.seekTo(exoPlayer.currentPosition.coerceAtLeast(0L))
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayerExoSessionEffects(
    context: Context,
    exoPlayer: ExoPlayer,
    uiState: PlayerUiState,
    upNextDismissed: Boolean,
    controlsVisible: Boolean,
    durationMs: Long,
    glEffectAttached: Boolean,
    viewModel: PlayerViewModel,
    onPlayingChanged: (Boolean) -> Unit,
    onBufferingChanged: (Boolean) -> Unit,
    onDurationChanged: (Long) -> Unit,
    onPositionChanged: (Long) -> Unit,
    onTrackIndexChanged: (Int) -> Unit,
    onVideoEffectFallback: () -> Unit,
    onPlaybackFailed: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestUiState by rememberUpdatedState(uiState)
    val latestUpNextDismissed by rememberUpdatedState(upNextDismissed)
    val latestControlsVisible by rememberUpdatedState(controlsVisible)
    val latestGlAttached by rememberUpdatedState(glEffectAttached)

    DisposableEffect(exoPlayer) {
        val mediaSession = MediaSession.Builder(context, exoPlayer)
            .setId("archivestream_${UUID.randomUUID()}")
            .build()
        val listener = createArchivePlayerListener(
            exoPlayer = exoPlayer,
            latestUiStateProvider = { latestUiState },
            latestUpNextDismissedProvider = { latestUpNextDismissed },
            latestGlAttachedProvider = { latestGlAttached },
            viewModel = viewModel,
            onPlayingChanged = onPlayingChanged,
            onBufferingChanged = onBufferingChanged,
            onDurationChanged = onDurationChanged,
            onTrackIndexChanged = onTrackIndexChanged,
            onVideoEffectFallback = onVideoEffectFallback,
            onPlaybackFailed = onPlaybackFailed
        )
        exoPlayer.addListener(listener)

        onDispose {
            viewModel.persistProgress(
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                durationMs = exoPlayer.duration.coerceAtLeast(0L),
                trackIndex = exoPlayer.currentMediaItemIndex.coerceAtLeast(0)
            )
            exoPlayer.removeListener(listener)
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            mediaSession.release()
            exoPlayer.release()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.persistProgress(
                    positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                    durationMs = exoPlayer.duration.coerceAtLeast(0L),
                    trackIndex = exoPlayer.currentMediaItemIndex.coerceAtLeast(0)
                )
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(exoPlayer) {
        pollPlayerProgress(
            exoPlayer = exoPlayer,
            currentDurationProvider = { durationMs },
            showPositionProvider = { latestControlsVisible || latestUiState.isAudioMode },
            viewModel = viewModel,
            onDurationChanged = onDurationChanged,
            onPositionChanged = onPositionChanged
        )
    }
}

@OptIn(UnstableApi::class)
private fun createArchivePlayerListener(
    exoPlayer: ExoPlayer,
    latestUiStateProvider: () -> PlayerUiState,
    latestUpNextDismissedProvider: () -> Boolean,
    latestGlAttachedProvider: () -> Boolean,
    viewModel: PlayerViewModel,
    onPlayingChanged: (Boolean) -> Unit,
    onBufferingChanged: (Boolean) -> Unit,
    onDurationChanged: (Long) -> Unit,
    onTrackIndexChanged: (Int) -> Unit,
    onVideoEffectFallback: () -> Unit,
    onPlaybackFailed: () -> Unit
): Player.Listener = object : Player.Listener {
    override fun onIsPlayingChanged(playing: Boolean) {
        onPlayingChanged(playing)
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        onTrackIndexChanged(exoPlayer.currentMediaItemIndex.coerceAtLeast(0))
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        onBufferingChanged(playbackState == Player.STATE_BUFFERING)
        if (playbackState == Player.STATE_READY) {
            onDurationChanged(exoPlayer.duration.coerceAtLeast(0L))
            return
        }
        if (playbackState != Player.STATE_ENDED) return
        val currentState = latestUiStateProvider()
        val endDuration = exoPlayer.duration.coerceAtLeast(0L)
        viewModel.persistProgress(
            positionMs = endDuration,
            durationMs = endDuration,
            trackIndex = exoPlayer.currentMediaItemIndex.coerceAtLeast(0),
            forceCompleted = !currentState.hasNextVideoInItem
        )
        if (currentState.autoPlayNextEnabled && !latestUpNextDismissedProvider() && currentState.nextUp != null) {
            viewModel.playNextUp()
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        if (latestGlAttachedProvider() && isVideoFrameProcessingError(error)) {
            onVideoEffectFallback()
            val resumePos = exoPlayer.currentPosition.coerceAtLeast(0L)
            runCatching {
                exoPlayer.setVideoEffects(emptyList())
                exoPlayer.seekTo(resumePos)
                exoPlayer.prepare()
                exoPlayer.playWhenReady = true
            }
            return
        }
        onPlaybackFailed()
    }
}

private suspend fun pollPlayerProgress(
    exoPlayer: ExoPlayer,
    currentDurationProvider: () -> Long,
    showPositionProvider: () -> Boolean,
    viewModel: PlayerViewModel,
    onDurationChanged: (Long) -> Unit,
    onPositionChanged: (Long) -> Unit
) {
    var ticks = 0
    while (true) {
        val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
        val dur = exoPlayer.duration.coerceAtLeast(0L)
        val nearEnd = dur > 0L && (dur - pos) <= 20_000L
        if (dur > 0L && dur != currentDurationProvider()) {
            onDurationChanged(dur)
        }
        if (showPositionProvider() || nearEnd) {
            onPositionChanged(pos)
        }
        ticks++
        if (ticks % 15 == 0 && exoPlayer.isPlaying && pos > 0L) {
            viewModel.persistProgress(
                positionMs = pos,
                durationMs = dur,
                trackIndex = exoPlayer.currentMediaItemIndex.coerceAtLeast(0)
            )
        }
        delay(1_000L)
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayerMediaLoadersEffects(
    exoPlayer: ExoPlayer,
    uiState: PlayerUiState,
    hasPlaybackError: Boolean,
    controlsVisible: Boolean,
    showPlaylistDrawer: Boolean,
    showScanlineMenu: Boolean,
    showSubtitleDialog: Boolean,
    pendingBannerFocusTarget: BannerFocusTarget,
    retroUniformState: RetroFilterUniformState,
    retroGlEffect: RetroVideoGlEffect,
    glEffectAttached: Boolean,
    glShaderFallback: Boolean,
    onGlEffectAttachedChanged: (Boolean) -> Unit,
    playPauseFocusRequester: FocusRequester,
    surfaceFocusRequester: FocusRequester,
    onVideoPrepareReset: (Long) -> Unit,
    onAudioPrepareStarted: (Int) -> Unit
) {
    LaunchedEffect(uiState.videoStream) {
        val stream = uiState.videoStream ?: return@LaunchedEffect
        val startPositionMs = uiState.resumePositionMs.coerceAtLeast(0L)
        onVideoPrepareReset(startPositionMs)
        prepareGpuEffectsBeforePrepare(
            exoPlayer = exoPlayer,
            uiState = uiState,
            retroUniformState = retroUniformState,
            retroGlEffect = retroGlEffect,
            glEffectAttached = glEffectAttached,
            glShaderFallback = glShaderFallback,
            onGlEffectAttachedChanged = onGlEffectAttachedChanged
        )
        val mediaItem = buildVideoMediaItem(stream, uiState)
        exoPlayer.setMediaItem(mediaItem, startPositionMs)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        delay(80L)
        val canFocus = !showPlaylistDrawer && !showScanlineMenu && !showSubtitleDialog &&
            !hasPlaybackError && pendingBannerFocusTarget == BannerFocusTarget.NONE
        if (canFocus) {
            val anchor = if (controlsVisible || uiState.isAudioMode) playPauseFocusRequester else surfaceFocusRequester
            runCatching { anchor.requestFocus() }
        }
    }

    LaunchedEffect(uiState.audioTracks, uiState.initialTrackIndex) {
        val tracks = uiState.audioTracks
        if (tracks.isEmpty()) return@LaunchedEffect
        val startIdx = uiState.initialTrackIndex.coerceIn(0, tracks.lastIndex)
        onAudioPrepareStarted(startIdx)
        val mediaItems = buildAudioMediaItems(tracks, uiState.title)
        val resumePos = if (uiState.resumePositionMs > 0L) uiState.resumePositionMs else C.TIME_UNSET
        exoPlayer.setMediaItems(mediaItems, startIdx, resumePos)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    LaunchedEffect(uiState.selectedSubtitleId, uiState.videoStream) {
        applySubtitleTrackSelection(exoPlayer, uiState.videoStream, uiState.selectedSubtitleId)
    }
}

@OptIn(UnstableApi::class)
private fun prepareGpuEffectsBeforePrepare(
    exoPlayer: ExoPlayer,
    uiState: PlayerUiState,
    retroUniformState: RetroFilterUniformState,
    retroGlEffect: RetroVideoGlEffect,
    glEffectAttached: Boolean,
    glShaderFallback: Boolean,
    onGlEffectAttachedChanged: (Boolean) -> Unit
) {
    val canAttach = uiState.gpuRetroFiltersEnabled && !glShaderFallback
    if (!canAttach) return
    retroUniformState.mode = if (uiState.scanlineMode.usesGpuShader) uiState.scanlineMode else ScanlineMode.OFF
    retroUniformState.intensity = uiState.scanlineIntensity
    if (!glEffectAttached) {
        runCatching {
            exoPlayer.setVideoEffects(listOf(retroGlEffect))
            onGlEffectAttachedChanged(true)
        }
    }
}

private fun buildVideoMediaItem(stream: SelectedStream, uiState: PlayerUiState): MediaItem {
    val subtitleConfigs = stream.subtitles.map { sub ->
        MediaItem.SubtitleConfiguration.Builder(Uri.parse(sub.url))
            .setId(sub.id)
            .setMimeType(sub.mimeType)
            .setLanguage(sub.languageCode)
            .setLabel(sub.label)
            .setSelectionFlags(if (sub.isDefault) C.SELECTION_FLAG_DEFAULT else 0)
            .build()
    }
    val metadataBuilder = MediaMetadata.Builder().setTitle(uiState.displayTitle)
    if (uiState.availableVideos.size > 1) {
        metadataBuilder.setAlbumTitle(uiState.title)
    }
    return MediaItem.Builder()
        .setMediaId("${stream.identifier}:${stream.fileName}")
        .setUri(stream.videoUrl)
        .setSubtitleConfigurations(subtitleConfigs)
        .setMediaMetadata(metadataBuilder.build())
        .build()
}

private fun buildAudioMediaItems(tracks: List<AudioTrackItem>, albumTitle: String): List<MediaItem> =
    tracks.map { track ->
        MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(track.streamUrl)
            .setMimeType(track.mimeType)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setAlbumTitle(albumTitle)
                    .build()
            )
            .build()
    }

private fun applySubtitleTrackSelection(
    exoPlayer: ExoPlayer,
    stream: SelectedStream?,
    selectedSubtitleId: String?
) {
    if (stream == null) return
    val chosenTrack = stream.subtitles.firstOrNull { it.id == selectedSubtitleId }
    val builder = exoPlayer.trackSelectionParameters.buildUpon()
    if (chosenTrack == null) {
        exoPlayer.trackSelectionParameters = builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
        return
    }
    exoPlayer.trackSelectionParameters = builder
        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
        .setPreferredTextLanguage(chosenTrack.languageCode)
        .build()
}

@Composable
private fun PlayerFocusAndAutoHideEffects(
    controlsVisible: Boolean,
    lastInteractionTick: Long,
    isPlaying: Boolean,
    showSubtitleDialog: Boolean,
    showPlaylistDrawer: Boolean,
    showSynopsisPanel: Boolean,
    showScanlineMenu: Boolean,
    pendingBannerFocusTarget: BannerFocusTarget,
    uiState: PlayerUiState,
    surfaceFocusRequester: FocusRequester,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onAutoHideControls: () -> Unit,
    onDismissSubPanels: () -> Unit,
    onClearPendingFocus: () -> Unit
) {
    val shouldAutoHide = !uiState.isAudioMode && controlsVisible && isPlaying &&
        !showSubtitleDialog && !showPlaylistDrawer && !showSynopsisPanel && !showScanlineMenu

    LaunchedEffect(
        controlsVisible,
        lastInteractionTick,
        isPlaying,
        showSubtitleDialog,
        showPlaylistDrawer,
        showSynopsisPanel,
        showScanlineMenu,
        uiState.isAudioMode
    ) {
        if (!shouldAutoHide) return@LaunchedEffect
        delay(4500L)
        onAutoHideControls()
        runCatching { surfaceFocusRequester.requestFocus() }
    }

    LaunchedEffect(controlsVisible, showPlaylistDrawer, uiState.isAudioMode) {
        if (showPlaylistDrawer) return@LaunchedEffect
        if (controlsVisible || uiState.isAudioMode) {
            if (pendingBannerFocusTarget == BannerFocusTarget.NONE) {
                delay(60L)
                runCatching { playPauseFocusRequester.requestFocus() }
            }
            return@LaunchedEffect
        }
        onDismissSubPanels()
        runCatching { surfaceFocusRequester.requestFocus() }
    }

    LaunchedEffect(
        pendingBannerFocusTarget,
        showPlaylistDrawer,
        showScanlineMenu,
        showSubtitleDialog,
        controlsVisible,
        uiState.isAudioMode,
        uiState.videoStream
    ) {
        if (showPlaylistDrawer || showScanlineMenu || showSubtitleDialog || pendingBannerFocusTarget == BannerFocusTarget.NONE) {
            return@LaunchedEffect
        }
        val resolvedTarget = resolvePostOverlayFocusTarget(
            requestedTarget = pendingBannerFocusTarget,
            controlsVisible = controlsVisible,
            isAudioMode = uiState.isAudioMode,
            hasVideoPlaylist = uiState.hasVideoPlaylist,
            hasSubtitles = uiState.videoStream?.subtitles?.isNotEmpty() == true
        )
        restoreTargetFocus(
            resolvedTarget = resolvedTarget,
            controlsVisible = controlsVisible,
            isAudioMode = uiState.isAudioMode,
            surfaceFocusRequester = surfaceFocusRequester,
            playPauseFocusRequester = playPauseFocusRequester,
            playlistButtonFocusRequester = playlistButtonFocusRequester,
            subtitleButtonFocusRequester = subtitleButtonFocusRequester,
            scanlineButtonFocusRequester = scanlineButtonFocusRequester
        )
        onClearPendingFocus()
    }
}

private suspend fun restoreTargetFocus(
    resolvedTarget: BannerFocusTarget,
    controlsVisible: Boolean,
    isAudioMode: Boolean,
    surfaceFocusRequester: FocusRequester,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester
) {
    val requester = when (resolvedTarget) {
        BannerFocusTarget.PLAY_PAUSE -> playPauseFocusRequester
        BannerFocusTarget.PLAYLIST -> playlistButtonFocusRequester
        BannerFocusTarget.SCANLINE -> scanlineButtonFocusRequester
        BannerFocusTarget.SUBTITLES -> subtitleButtonFocusRequester
        BannerFocusTarget.NONE -> surfaceFocusRequester
    }
    if (runCatching { requester.requestFocus() }.isSuccess && resolvedTarget == BannerFocusTarget.NONE) {
        return
    }
    delay(80L)
    if (!runCatching { requester.requestFocus() }.isSuccess && resolvedTarget != BannerFocusTarget.NONE) {
        val fallback = if (controlsVisible || isAudioMode) playPauseFocusRequester else surfaceFocusRequester
        runCatching { fallback.requestFocus() }
    }
}

private fun handlePlayerBackAction(
    showScanlineMenu: Boolean,
    showSynopsisPanel: Boolean,
    showPlaylistDrawer: Boolean,
    showSubtitleDialog: Boolean,
    isAudioMode: Boolean,
    controlsVisible: Boolean,
    onCloseScanlineMenu: () -> Unit,
    onCloseSynopsis: () -> Unit,
    onClosePlaylist: () -> Unit,
    onCloseSubtitles: () -> Unit,
    onHideControls: () -> Unit,
    onBack: () -> Unit
) {
    when {
        showScanlineMenu -> onCloseScanlineMenu()
        showSynopsisPanel -> onCloseSynopsis()
        showPlaylistDrawer -> onClosePlaylist()
        showSubtitleDialog -> onCloseSubtitles()
        !isAudioMode && controlsVisible -> onHideControls()
        else -> onBack()
    }
}

private fun handlePlayerPreviewKey(
    action: Int,
    keyCode: Int,
    exoPlayer: ExoPlayer,
    uiState: PlayerUiState,
    viewModel: PlayerViewModel,
    durationMs: Long,
    controlsVisible: Boolean,
    onInteraction: () -> Unit,
    onShowControls: () -> Unit
): Boolean {
    if (action != KeyEvent.ACTION_DOWN) return false
    onInteraction()
    return when (keyCode) {
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
            true
        }
        KeyEvent.KEYCODE_MEDIA_NEXT -> handleMediaNextKey(exoPlayer, uiState, viewModel)
        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> handleMediaPreviousKey(exoPlayer, uiState, viewModel)
        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> seekByMediaKey(exoPlayer, durationMs, 10_000L, onShowControls)
        KeyEvent.KEYCODE_MEDIA_REWIND -> seekByMediaKey(exoPlayer, durationMs, -10_000L, onShowControls)
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_DPAD_UP,
        KeyEvent.KEYCODE_DPAD_DOWN,
        KeyEvent.KEYCODE_DPAD_LEFT,
        KeyEvent.KEYCODE_DPAD_RIGHT -> wakeBannerOnDpad(uiState.isAudioMode, controlsVisible, onShowControls)
        else -> false
    }
}

private fun handleMediaNextKey(
    exoPlayer: ExoPlayer,
    uiState: PlayerUiState,
    viewModel: PlayerViewModel
): Boolean {
    when {
        uiState.isAudioMode && exoPlayer.hasNextMediaItem() -> exoPlayer.seekToNextMediaItem()
        uiState.hasNextVideoInItem -> viewModel.playNextVideoInItem()
        uiState.hasNextInQueue -> viewModel.playNextInQueue()
    }
    return true
}

private fun handleMediaPreviousKey(
    exoPlayer: ExoPlayer,
    uiState: PlayerUiState,
    viewModel: PlayerViewModel
): Boolean {
    when {
        uiState.isAudioMode && exoPlayer.hasPreviousMediaItem() -> exoPlayer.seekToPreviousMediaItem()
        uiState.hasPreviousVideoInItem -> viewModel.playPreviousVideoInItem()
        uiState.hasPreviousInQueue -> viewModel.playPreviousInQueue()
    }
    return true
}

private fun seekByMediaKey(
    exoPlayer: ExoPlayer,
    durationMs: Long,
    deltaMs: Long,
    onShowControls: () -> Unit
): Boolean {
    val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, durationMs.coerceAtLeast(0L))
    exoPlayer.seekTo(target)
    onShowControls()
    return true
}

private fun wakeBannerOnDpad(
    isAudioMode: Boolean,
    controlsVisible: Boolean,
    onShowControls: () -> Unit
): Boolean {
    if (!isAudioMode && !controlsVisible) {
        onShowControls()
        return true
    }
    return false
}

@Composable
private fun PlayerMainStage(
    uiState: PlayerUiState,
    exoPlayer: ExoPlayer,
    keepScreenOn: Boolean,
    currentMediaItemIndex: Int,
    effectiveScanlineMode: ScanlineMode,
    effectiveScanlineIntensity: RetroFilterIntensity,
    showComposeOverlay: Boolean,
    stampConfirmTick: Long,
    surfaceFocusRequester: FocusRequester
) {
    if (!uiState.isAudioMode) {
        val streamUrl = uiState.videoStream?.videoUrl
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        player = exoPlayer
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    view.keepScreenOn = keepScreenOn
                },
                modifier = Modifier
                    .fillMaxSize()
                    .focusRequester(surfaceFocusRequester)
                    .focusable()
            )
            if (showComposeOverlay) {
                ScanlineOverlay(
                    mode = effectiveScanlineMode,
                    intensity = effectiveScanlineIntensity,
                    modifier = Modifier.fillMaxSize()
                )
            }
            RetroTuningFlashOverlay(
                triggerKey = streamUrl,
                enabled = effectiveScanlineMode != ScanlineMode.OFF,
                modifier = Modifier.fillMaxSize()
            )
            RetroChannelOsdStamp(
                mode = effectiveScanlineMode,
                triggerKey = streamUrl?.let { "$it:$stampConfirmTick" },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = TvSpacing.OverscanHorizontal,
                        top = TvSpacing.OverscanVertical
                    )
            )
        }
        return
    }

    AudioPlaylistStage(
        albumTitle = uiState.title,
        thumbnailUrl = uiState.thumbnailUrl,
        formatBadge = uiState.audioFormatBadge.orEmpty(),
        tracks = uiState.audioTracks,
        activeTrackIndex = currentMediaItemIndex,
        onSelectTrack = { index ->
            exoPlayer.seekTo(index, 0L)
            exoPlayer.play()
        },
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = TvSpacing.OverscanHorizontal,
                end = TvSpacing.OverscanHorizontal,
                top = TvSpacing.OverscanVertical,
                bottom = 148.dp
            )
    )
}

@Composable
private fun BoxScope.PlayerOverlaysHost(
    uiState: PlayerUiState,
    exoPlayer: ExoPlayer,
    viewModel: PlayerViewModel,
    isPlaying: Boolean,
    isBuffering: Boolean,
    hasPlaybackError: Boolean,
    controlsVisible: Boolean,
    showSynopsisPanel: Boolean,
    showScanlineMenu: Boolean,
    effectiveScanlineMode: ScanlineMode,
    effectiveScanlineIntensity: RetroFilterIntensity,
    showPlaylistDrawer: Boolean,
    upNextDismissed: Boolean,
    positionMs: Long,
    durationMs: Long,
    wallClockText: String,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onBack: () -> Unit,
    onUpdatePosition: (Long) -> Unit,
    onInteraction: () -> Unit,
    onToggleSynopsis: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onToggleScanlineMenu: () -> Unit,
    onPreviewScanlineMode: (ScanlineMode) -> Unit,
    onSelectScanline: (ScanlineMode) -> Unit,
    onStepScanlineIntensity: (Int) -> Unit,
    onDismissUpNext: () -> Unit,
    onSelectPlaylistTrack: (BannerFocusTarget) -> Unit
) {
    val osdPalette = resolveOsdBannerPalette()
    if (uiState.isLoading || isBuffering) {
        PlayerBufferingOverlay(osdPalette = osdPalette, modifier = Modifier.align(Alignment.Center))
    }
    if (hasPlaybackError) {
        PlayerErrorOverlay(
            isUnsupported = uiState.errorMessage == "unsupported_format",
            osdPalette = osdPalette,
            onRetry = viewModel::retry,
            onBack = onBack,
            modifier = Modifier.align(Alignment.Center)
        )
    }

    PlayerPauseBadgeHost(
        visible = shouldShowPlayPauseBadge(uiState.isAudioMode, hasPlaybackError, controlsVisible, isPlaying),
        osdPalette = osdPalette
    )

    PlayerBottomControlsHost(
        visible = (controlsVisible || uiState.isAudioMode) && !hasPlaybackError && !showPlaylistDrawer,
        uiState = uiState,
        isPlaying = isPlaying,
        positionMs = positionMs,
        durationMs = durationMs,
        wallClockText = wallClockText,
        showSynopsisPanel = showSynopsisPanel,
        showScanlineMenu = showScanlineMenu,
        effectiveScanlineMode = effectiveScanlineMode,
        effectiveScanlineIntensity = effectiveScanlineIntensity,
        osdPalette = osdPalette,
        playPauseFocusRequester = playPauseFocusRequester,
        playlistButtonFocusRequester = playlistButtonFocusRequester,
        subtitleButtonFocusRequester = subtitleButtonFocusRequester,
        scanlineButtonFocusRequester = scanlineButtonFocusRequester,
        onSeekDelta = { delta ->
            val target = (exoPlayer.currentPosition + delta).coerceIn(0L, durationMs.coerceAtLeast(0L))
            exoPlayer.seekTo(target)
            onUpdatePosition(target)
        },
        onTogglePlayPause = {
            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
            onInteraction()
        },
        onToggleSynopsis = onToggleSynopsis,
        onOpenSubtitles = onOpenSubtitles,
        onOpenPlaylist = onOpenPlaylist,
        onToggleScanlineMenu = onToggleScanlineMenu,
        onPreviewScanlineMode = onPreviewScanlineMode,
        onSelectScanline = onSelectScanline,
        onStepScanlineIntensity = onStepScanlineIntensity
    )

    PlayerUpNextHost(
        uiState = uiState,
        hasPlaybackError = hasPlaybackError,
        upNextDismissed = upNextDismissed,
        showPlaylistDrawer = showPlaylistDrawer,
        controlsVisible = controlsVisible,
        durationMs = durationMs,
        positionMs = positionMs,
        onPlayNow = {
            viewModel.playNextUp()
            onInteraction()
        },
        onDismiss = onDismissUpNext
    )

    AnimatedVisibility(
        visible = showPlaylistDrawer && uiState.hasVideoPlaylist,
        enter = fadeIn(),
        exit = ExitTransition.None,
        modifier = Modifier.fillMaxSize()
    ) {
        VideoPlaylistDrawer(
            uiState = uiState,
            onSelectInItemVideo = { idx ->
                viewModel.playVideoInItemAt(idx)
                onSelectPlaylistTrack(BannerFocusTarget.PLAY_PAUSE)
            },
            onSelectQueueItem = { idx ->
                viewModel.playQueueItemAt(idx)
                onSelectPlaylistTrack(BannerFocusTarget.PLAY_PAUSE)
            },
            onToggleAutoPlayNext = {
                viewModel.toggleAutoPlayNext()
                onInteraction()
            },
            onClose = { onSelectPlaylistTrack(BannerFocusTarget.PLAYLIST) }
        )
    }
}

@Composable
private fun BoxScope.PlayerPauseBadgeHost(
    visible: Boolean,
    osdPalette: OsdBannerPalette
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(end = TvSpacing.OverscanHorizontal, top = TvSpacing.OverscanVertical)
    ) {
        PlayerStatusBadge(icon = Icons.Rounded.Pause, label = "PAUSE", osdPalette = osdPalette)
    }
}

@Composable
private fun BoxScope.PlayerBottomControlsHost(
    visible: Boolean,
    uiState: PlayerUiState,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    wallClockText: String,
    showSynopsisPanel: Boolean,
    showScanlineMenu: Boolean,
    effectiveScanlineMode: ScanlineMode,
    effectiveScanlineIntensity: RetroFilterIntensity,
    osdPalette: OsdBannerPalette,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onSeekDelta: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleSynopsis: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onToggleScanlineMenu: () -> Unit,
    onPreviewScanlineMode: (ScanlineMode) -> Unit,
    onSelectScanline: (ScanlineMode) -> Unit,
    onStepScanlineIntensity: (Int) -> Unit
) {
    val activeSubtitleCode = uiState.videoStream?.subtitles
        ?.firstOrNull { it.id == uiState.selectedSubtitleId }
        ?.languageCode
        ?.uppercase(Locale.ROOT)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.BottomCenter)
    ) {
        if (!uiState.isAudioMode) {
            VideoBannerContainer(
                uiState = uiState,
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                wallClockText = wallClockText,
                activeSubtitleCode = activeSubtitleCode,
                showSynopsisPanel = showSynopsisPanel,
                showScanlineMenu = showScanlineMenu,
                effectiveScanlineMode = effectiveScanlineMode,
                effectiveScanlineIntensity = effectiveScanlineIntensity,
                osdPalette = osdPalette,
                playPauseFocusRequester = playPauseFocusRequester,
                playlistButtonFocusRequester = playlistButtonFocusRequester,
                subtitleButtonFocusRequester = subtitleButtonFocusRequester,
                scanlineButtonFocusRequester = scanlineButtonFocusRequester,
                onSeekDelta = onSeekDelta,
                onTogglePlayPause = onTogglePlayPause,
                onToggleSynopsis = onToggleSynopsis,
                onOpenSubtitles = onOpenSubtitles,
                onOpenPlaylist = onOpenPlaylist,
                onToggleScanlineMenu = onToggleScanlineMenu,
                onPreviewScanlineMode = onPreviewScanlineMode,
                onSelectScanline = onSelectScanline,
                onStepScanlineIntensity = onStepScanlineIntensity
            )
        } else {
            AudioPlayerBottomBar(
                isPlaying = isPlaying,
                positionMs = positionMs,
                durationMs = durationMs,
                osdPalette = osdPalette,
                playPauseFocusRequester = playPauseFocusRequester,
                onSeekDelta = onSeekDelta,
                onTogglePlayPause = onTogglePlayPause,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TvSpacing.OverscanHorizontal, vertical = TvSpacing.OverscanVertical)
            )
        }
    }
}

@Composable
private fun VideoBannerContainer(
    uiState: PlayerUiState,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    wallClockText: String,
    activeSubtitleCode: String?,
    showSynopsisPanel: Boolean,
    showScanlineMenu: Boolean,
    effectiveScanlineMode: ScanlineMode,
    effectiveScanlineIntensity: RetroFilterIntensity,
    osdPalette: OsdBannerPalette,
    playPauseFocusRequester: FocusRequester,
    playlistButtonFocusRequester: FocusRequester,
    subtitleButtonFocusRequester: FocusRequester,
    scanlineButtonFocusRequester: FocusRequester,
    onSeekDelta: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleSynopsis: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onToggleScanlineMenu: () -> Unit,
    onPreviewScanlineMode: (ScanlineMode) -> Unit,
    onSelectScanline: (ScanlineMode) -> Unit,
    onStepScanlineIntensity: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = TvSpacing.OverscanHorizontal,
                end = TvSpacing.OverscanHorizontal,
                bottom = TvSpacing.OverscanVertical
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(visible = showSynopsisPanel, enter = fadeIn(), exit = fadeOut()) {
            OsdSynopsisPanel(
                uiState = uiState,
                osdPalette = osdPalette,
                modifier = Modifier.fillMaxWidth(0.86f)
            )
        }

        AnimatedVisibility(
            visible = showScanlineMenu,
            enter = fadeIn(),
            exit = ExitTransition.None,
            modifier = Modifier.align(Alignment.End)
        ) {
            OsdScanlineMenu(
                selectedMode = uiState.scanlineMode,
                focusedMode = effectiveScanlineMode,
                activeIntensity = effectiveScanlineIntensity,
                osdPalette = osdPalette,
                onPreviewMode = onPreviewScanlineMode,
                onSelectMode = onSelectScanline,
                onStepIntensity = onStepScanlineIntensity
            )
        }

        CableOsdBanner(
            uiState = uiState,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = durationMs,
            wallClockText = wallClockText,
            activeSubtitleCode = activeSubtitleCode,
            synopsisExpanded = showSynopsisPanel,
            scanlineMenuExpanded = showScanlineMenu,
            osdPalette = osdPalette,
            playPauseFocusRequester = playPauseFocusRequester,
            playlistButtonFocusRequester = playlistButtonFocusRequester,
            subtitleButtonFocusRequester = subtitleButtonFocusRequester,
            scanlineButtonFocusRequester = scanlineButtonFocusRequester,
            onSeekDelta = onSeekDelta,
            onTogglePlayPause = onTogglePlayPause,
            onToggleSynopsis = onToggleSynopsis,
            onOpenSubtitles = onOpenSubtitles,
            onOpenPlaylist = onOpenPlaylist,
            onToggleScanlineMenu = onToggleScanlineMenu
        )
    }
}

@Composable
private fun BoxScope.PlayerUpNextHost(
    uiState: PlayerUiState,
    hasPlaybackError: Boolean,
    upNextDismissed: Boolean,
    showPlaylistDrawer: Boolean,
    controlsVisible: Boolean,
    durationMs: Long,
    positionMs: Long,
    onPlayNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val nextUp = uiState.nextUp ?: return
    val showUpNext = shouldShowUpNextCard(
        isAudioMode = uiState.isAudioMode,
        hasError = hasPlaybackError,
        hasNextVideo = true,
        dismissed = upNextDismissed || showPlaylistDrawer,
        durationMs = durationMs,
        positionMs = positionMs,
        autoPlayNextEnabled = uiState.autoPlayNextEnabled
    )
    AnimatedVisibility(
        visible = showUpNext,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(
                end = TvSpacing.OverscanHorizontal,
                bottom = if (controlsVisible) 184.dp else TvSpacing.OverscanVertical
            )
    ) {
        val secondsLeft = (((durationMs - positionMs).coerceAtLeast(0L) + 999L) / 1000L).toInt()
        UpNextOverlayCard(
            nextUp = nextUp,
            secondsLeft = secondsLeft,
            requestInitialFocus = !controlsVisible,
            onPlayNow = onPlayNow,
            onDismiss = onDismiss
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
