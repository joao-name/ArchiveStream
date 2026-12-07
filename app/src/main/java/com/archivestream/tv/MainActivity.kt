package com.archivestream.tv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.content.res.Resources
import android.media.AudioManager
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.archivestream.tv.data.remote.control.RemoteCommand
import com.archivestream.tv.data.remote.control.RemoteControlController
import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.util.activeAppLanguage
import com.archivestream.tv.domain.util.resolveEffectiveLocale
import com.archivestream.tv.ui.components.ArchiveSplashOverlay
import com.archivestream.tv.ui.components.LocalRetroVolumePreviewTrigger
import com.archivestream.tv.ui.components.LocalSplashPreviewTrigger
import com.archivestream.tv.ui.components.RetroVolumeOsd
import com.archivestream.tv.ui.components.RetroVolumeOsdState
import com.archivestream.tv.ui.components.SplashPreviewTimingPolicy
import com.archivestream.tv.ui.components.SplashTimingPolicy
import com.archivestream.tv.ui.navigation.ArchiveNavHost
import com.archivestream.tv.ui.navigation.BackKeyDecision
import com.archivestream.tv.ui.navigation.BackKeyLongPressDetector
import com.archivestream.tv.ui.theme.ArchiveStreamTvTheme
import com.archivestream.tv.ui.theme.TvSpacing
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var remoteControlControllerLazy: Lazy<RemoteControlController>

    @Volatile
    private var remoteControlInitialized: Boolean = false
    private val remoteControlFlow = MutableStateFlow<RemoteControlController?>(null)

    private val audioManager: AudioManager by lazy {
        getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    @Volatile
    private var retroVolumeOsdEnabled: Boolean = false

    @Volatile
    private var lastHandledKeyEventMs: Long = 0L

    private var volumeReceiverRegistered: Boolean = false

    private val volumeOsdState = MutableStateFlow(RetroVolumeOsdState())

    @Volatile
    private var isInitialThemeResolved: Boolean = false
    private val resolvedInitialTheme = MutableStateFlow<AppTheme?>(null)
    private val resolvedInitialSplashStyle = MutableStateFlow<SplashStyle?>(null)
    private val resolvedInitialLanguage = MutableStateFlow<AppLanguage?>(null)

    private val backLongPressDetector = BackKeyLongPressDetector()
    private val homeShortcutEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    @Volatile
    private var isSplashOverlayVisible: Boolean = true

    @Volatile
    private var isPlayerRouteActive: Boolean = false

    private val systemVolumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (!retroVolumeOsdEnabled) return
            val streamType = intent?.getIntExtra(EXTRA_VOLUME_STREAM_TYPE, AudioManager.STREAM_MUSIC)
                ?: AudioManager.STREAM_MUSIC
            if (streamType != AudioManager.STREAM_MUSIC) return
            // Evita duplicar o tick logo após o próprio dispatchKeyEvent já ter emitido
            if (SystemClock.elapsedRealtime() - lastHandledKeyEventMs < 120L) return
            emitCurrentVolumeOsd()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val app = application as? ArchiveStreamApp
        val prewarmed = app?.cachedInitialPreferences
        if (prewarmed != null) {
            resolvedInitialTheme.value = prewarmed.appTheme
            resolvedInitialSplashStyle.value = prewarmed.splashStyle
            resolvedInitialLanguage.value = prewarmed.appLanguage
            activeAppLanguage = prewarmed.appLanguage
            isInitialThemeResolved = true
        }

        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !isInitialThemeResolved }
        splashScreen.setOnExitAnimationListener { provider -> provider.remove() }
        super.onCreate(savedInstanceState)

        if (prewarmed == null) {
            resolveInitialPreferencesAsync(app)
        }
        observeRetroVolumePreference()
        observeRemoteKeyCommands()

        setContent {
            MainActivityRoot()
        }
    }

    private fun resolveInitialPreferencesAsync(app: ArchiveStreamApp?) {
        lifecycleScope.launch(Dispatchers.IO) {
            val firstPrefs = app?.awaitInitialPreferences(150L)
                ?: withTimeoutOrNull(150L) { preferencesRepository.userPreferences.first() }
            resolvedInitialTheme.value = firstPrefs?.appTheme ?: AppTheme.CABO_90S
            resolvedInitialSplashStyle.value = firstPrefs?.splashStyle ?: SplashStyle.THEME_ADAPTIVE
            val initialLang = firstPrefs?.appLanguage ?: AppLanguage.SYSTEM
            resolvedInitialLanguage.value = initialLang
            activeAppLanguage = initialLang
            isInitialThemeResolved = true
        }
    }

    private fun observeRetroVolumePreference() {
        lifecycleScope.launch {
            preferencesRepository.userPreferences
                .map { it.retroVolumeOsdEnabled }
                .collectLatest { enabled -> retroVolumeOsdEnabled = enabled }
        }
    }

    private fun observeRemoteKeyCommands() {
        lifecycleScope.launch(Dispatchers.IO) {
            val controller = remoteControlControllerLazy.get()
            remoteControlInitialized = true
            remoteControlFlow.value = controller
            controller.commands.collect { command ->
                if (command is RemoteCommand.Key) {
                    dispatchRemoteKeyPair(command.keyCode)
                }
            }
        }
    }

    private suspend fun dispatchRemoteKeyPair(keyCode: Int) {
        withContext(Dispatchers.Main) {
            val now = SystemClock.uptimeMillis()
            dispatchKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            dispatchKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    @androidx.compose.runtime.Composable
    private fun MainActivityRoot() {
        val activeThemeFlow = remember(preferencesRepository) {
            preferencesRepository.userPreferences.map { it.appTheme }.distinctUntilChanged()
        }
        val activeSplashStyleFlow = remember(preferencesRepository) {
            preferencesRepository.userPreferences.map { it.splashStyle }.distinctUntilChanged()
        }
        val activeLanguageFlow = remember(preferencesRepository) {
            preferencesRepository.userPreferences.map { it.appLanguage }.distinctUntilChanged()
        }
        val initialTheme by resolvedInitialTheme.collectAsState()
        val initialSplashStyle by resolvedInitialSplashStyle.collectAsState()
        val initialLanguage by resolvedInitialLanguage.collectAsState()
        val activeTheme by activeThemeFlow.collectAsState(initial = initialTheme ?: AppTheme.CABO_90S)
        val activeSplashStyle by activeSplashStyleFlow.collectAsState(
            initial = initialSplashStyle ?: SplashStyle.THEME_ADAPTIVE
        )
        val activeLanguage by activeLanguageFlow.collectAsState(
            initial = initialLanguage ?: AppLanguage.SYSTEM
        )
        val osdState by volumeOsdState.collectAsState()
        val remoteController by remoteControlFlow.collectAsState()
        var isSplashVisible by rememberSaveable { mutableStateOf(true) }
        var isSplashPreviewVisible by remember { mutableStateOf(false) }
        var isHomeFirstContentReady by remember { mutableStateOf(false) }

        val baseContext = LocalContext.current
        val baseConfig = LocalConfiguration.current
        val (localizedConfig, localizedContext) = remember(activeLanguage, baseContext, baseConfig) {
            buildLocalizedContextPair(baseContext, baseConfig, activeLanguage)
        }

        SideEffect {
            isSplashOverlayVisible = isSplashVisible || isSplashPreviewVisible
            activeAppLanguage = activeLanguage
        }

        CompositionLocalProvider(
            LocalConfiguration provides localizedConfig,
            LocalContext provides localizedContext,
            LocalRetroVolumePreviewTrigger provides { emitCurrentVolumeOsd() },
            LocalSplashPreviewTrigger provides { isSplashPreviewVisible = true }
        ) {
            ArchiveStreamTvTheme(appTheme = activeTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ArchiveNavHost(
                        remoteControlController = remoteController,
                        isSplashActive = isSplashVisible,
                        onHomeFirstContentReady = { isHomeFirstContentReady = true },
                        homeShortcutEvents = homeShortcutEvents,
                        onPlayerRouteActiveChanged = { isPlayerRouteActive = it }
                    )

                    ArchiveSplashOverlay(
                        visible = isSplashVisible || isSplashPreviewVisible,
                        isContentReady = if (isSplashPreviewVisible) true else isHomeFirstContentReady,
                        appTheme = activeTheme,
                        splashStyle = activeSplashStyle,
                        policy = if (isSplashPreviewVisible) {
                            SplashPreviewTimingPolicy
                        } else {
                            SplashTimingPolicy()
                        },
                        onDismiss = {
                            isSplashVisible = false
                            isSplashPreviewVisible = false
                        }
                    )

                    RetroVolumeOsd(
                        state = osdState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = TvSpacing.OverscanVertical + TvSpacing.RailHeadingBottom)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        if (remoteControlInitialized) {
            remoteControlControllerLazy.get().stopServer()
        }
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()
        if (!volumeReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(ACTION_VOLUME_CHANGED)
                addAction(ACTION_STREAM_MUTE_CHANGED)
            }
            ContextCompat.registerReceiver(
                this,
                systemVolumeReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            volumeReceiverRegistered = true
        }
    }

    override fun onStop() {
        if (volumeReceiverRegistered) {
            runCatching { unregisterReceiver(systemVolumeReceiver) }
            volumeReceiverRegistered = false
        }
        super.onStop()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (handleRetroVolumeKeyEvent(event)) return true
        if (handleBackLongPressKeyEvent(event)) return true
        return super.dispatchKeyEvent(event)
    }

    private fun handleBackLongPressKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_BACK) return false
        if (isSplashOverlayVisible || isPlayerRouteActive) {
            backLongPressDetector.reset()
            return false
        }
        val decision = backLongPressDetector.onBackKeyEvent(
            isActionDown = event.action == KeyEvent.ACTION_DOWN,
            isActionUp = event.action == KeyEvent.ACTION_UP,
            repeatCount = event.repeatCount,
            downTime = event.downTime,
            eventTime = event.eventTime,
            isLongPressFlag = event.isLongPress
        )
        return when (decision) {
            BackKeyDecision.TRIGGER_HOME -> {
                homeShortcutEvents.tryEmit(Unit)
                true
            }
            BackKeyDecision.CONSUME_ONLY -> true
            BackKeyDecision.PASS_THROUGH -> false
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (handleRetroVolumeKeyEvent(event)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun handleRetroVolumeKeyEvent(event: KeyEvent): Boolean {
        if (!retroVolumeOsdEnabled) return false
        if (!isMusicVolumeKey(event.keyCode)) return false
        if (audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) <= 0) return false

        if (event.action == KeyEvent.ACTION_DOWN) {
            applyRetroVolumeAdjust(event)
        }
        return true
    }

    private fun isMusicVolumeKey(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == KeyEvent.KEYCODE_VOLUME_MUTE

    private fun applyRetroVolumeAdjust(event: KeyEvent) {
        val direction = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> AudioManager.ADJUST_RAISE
            KeyEvent.KEYCODE_VOLUME_DOWN -> AudioManager.ADJUST_LOWER
            KeyEvent.KEYCODE_VOLUME_MUTE -> if (event.repeatCount == 0) AudioManager.ADJUST_TOGGLE_MUTE else null
            else -> null
        } ?: return
        lastHandledKeyEventMs = SystemClock.elapsedRealtime()
        runCatching {
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
        }
        emitCurrentVolumeOsd()
    }

    private fun emitCurrentVolumeOsd() {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        val muted = audioManager.isStreamMute(AudioManager.STREAM_MUSIC)
        volumeOsdState.update { prev ->
            prev.copy(
                currentVolume = current,
                maxVolume = max,
                isMuted = muted,
                eventTick = prev.eventTick + 1L
            )
        }
    }

    private companion object {
        const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        const val ACTION_STREAM_MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION"
        const val EXTRA_VOLUME_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
    }
}

private class LocalizedActivityContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}

private fun buildLocalizedContextPair(
    baseContext: Context,
    baseConfig: Configuration,
    appLanguage: AppLanguage
): Pair<Configuration, Context> {
    if (appLanguage == AppLanguage.SYSTEM) {
        return baseConfig to baseContext
    }
    val systemLocale = Resources.getSystem().configuration.locales.get(0) ?: Locale.getDefault()
    val targetLocale = resolveEffectiveLocale(appLanguage, systemLocale)
    val localizedConfig = Configuration(baseConfig).apply {
        setLocale(targetLocale)
        setLayoutDirection(targetLocale)
    }
    val localizedResources = baseContext.createConfigurationContext(localizedConfig).resources
    return localizedConfig to LocalizedActivityContextWrapper(baseContext, localizedResources)
}
