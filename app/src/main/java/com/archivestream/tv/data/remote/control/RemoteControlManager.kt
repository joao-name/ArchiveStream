package com.archivestream.tv.data.remote.control

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import com.archivestream.tv.ArchiveStreamApp
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.BackupImportMode
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.repository.BackupRepository
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.domain.util.ArchiveLinkParser
import com.archivestream.tv.domain.util.activeAppLanguage
import com.archivestream.tv.domain.util.resolveEffectiveLocale
import com.archivestream.tv.domain.util.resolveSystemLanguageCode
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class RemoteControlManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: PreferencesRepository,
    private val rssChannelRepository: RssChannelRepository,
    private val catalogRepository: CatalogRepository,
    private val backupRepository: BackupRepository
) : RemoteControlController {
    private val random = SecureRandom()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _serverState = MutableStateFlow(RemoteServerState())
    override val serverState: StateFlow<RemoteServerState> = _serverState.asStateFlow()

    private val _commands = MutableSharedFlow<RemoteCommand>(extraBufferCapacity = 32)
    override val commands: SharedFlow<RemoteCommand> = _commands.asSharedFlow()

    private val cachedHtml: String by lazy {
        runCatching {
            context.assets.open("remote.html").bufferedReader().use { it.readText() }
        }.getOrElse {
            "<html><body><h1>ArchiveStream Remote</h1><p>remote.html indisponivel</p></body></html>"
        }
    }

    private val server = RemoteControlServer(
        htmlProvider = { cachedHtml },
        tokenProvider = { _serverState.value.token },
        statusProvider = {
            val prefs = preferencesRepository.userPreferences.first()
            activeAppLanguage = prefs.appLanguage
            RemoteStatusResponse(
                locale = resolveSystemLanguageCode(languageOverride = prefs.appLanguage),
                theme = prefs.appTheme.toRemoteThemePayload()
            )
        },
        onCommand = ::handleWireCommand,
        onInput = ::handleWireInput,
        onExportBackup = ::handleExportBackup,
        onImportBackup = ::handleImportBackup,
        onReadCrashLog = { ArchiveStreamApp.readLastCrashLog(context) }
    )

    override fun startServer() {
        ioScope.launch {
            if (server.isRunning) return@launch
            val ip = RemoteControlServer.detectLocalIpv4Address()
            if (ip.isNullOrBlank()) {
                _serverState.value = RemoteServerState(
                    isRunning = false,
                    errorMessage = "no_wifi"
                )
                return@launch
            }
            val token = generateToken()
            runCatching {
                val port = server.start(preferredPort = 8765)
                _serverState.value = RemoteServerState(
                    isRunning = true,
                    ipAddress = ip,
                    port = port,
                    token = token,
                    errorMessage = null
                )
            }.onFailure { err ->
                _serverState.value = RemoteServerState(
                    isRunning = false,
                    errorMessage = err.message ?: "server_error"
                )
            }
        }
    }

    override fun stopServer() {
        ioScope.launch {
            server.stop()
            _serverState.update { it.copy(isRunning = false, errorMessage = null) }
        }
    }

    override fun regenerateToken() {
        ioScope.launch {
            if (!server.isRunning) {
                startServer()
                return@launch
            }
            val ip = RemoteControlServer.detectLocalIpv4Address() ?: _serverState.value.ipAddress
            _serverState.update {
                it.copy(
                    ipAddress = ip,
                    token = generateToken(),
                    errorMessage = null
                )
            }
        }
    }

    private suspend fun handleWireCommand(rawAction: String): RemoteActionResponse {
        val action = ParsedRemoteAction.fromWire(rawAction)
            ?: return RemoteActionResponse(
                ok = false,
                message = localizedString(R.string.remote_msg_unknown_action, rawAction)
            )

        val keyCode = action.toKeyCodeOrNull()
        if (keyCode != null) {
            _commands.emit(RemoteCommand.Key(keyCode))
            return RemoteActionResponse(ok = true)
        }

        return when (action) {
            ParsedRemoteAction.NAV_HOME -> {
                _commands.emit(RemoteCommand.Navigate("home"))
                RemoteActionResponse(ok = true)
            }
            ParsedRemoteAction.NAV_SEARCH -> {
                _commands.emit(RemoteCommand.Navigate("search"))
                RemoteActionResponse(ok = true)
            }
            ParsedRemoteAction.NAV_FAVORITES -> {
                _commands.emit(RemoteCommand.Navigate("favorites"))
                RemoteActionResponse(ok = true)
            }
            ParsedRemoteAction.NAV_HISTORY -> {
                _commands.emit(RemoteCommand.Navigate("history"))
                RemoteActionResponse(ok = true)
            }
            ParsedRemoteAction.NAV_RSS -> {
                _commands.emit(RemoteCommand.Navigate("rss"))
                RemoteActionResponse(ok = true)
            }
            ParsedRemoteAction.NAV_SETTINGS -> {
                _commands.emit(RemoteCommand.Navigate("settings"))
                RemoteActionResponse(ok = true)
            }
            ParsedRemoteAction.CYCLE_THEME -> {
                val current = preferencesRepository.userPreferences.first().appTheme
                val entries = AppTheme.entries
                val next = entries[(current.ordinal + 1) % entries.size]
                preferencesRepository.setAppTheme(next)
                RemoteActionResponse(
                    ok = true,
                    message = next.firmwareBadge,
                    theme = next.toRemoteThemePayload()
                )
            }
            ParsedRemoteAction.CYCLE_SCANLINE -> {
                val current = preferencesRepository.userPreferences.first().scanlineMode
                val next = current.next()
                preferencesRepository.setScanlineMode(next)
                RemoteActionResponse(ok = true, message = "CRT: ${next.shortBadge}")
            }
            else -> RemoteActionResponse(
                ok = false,
                message = localizedString(R.string.remote_msg_unsupported)
            )
        }
    }

    private suspend fun handleWireInput(type: String, rawValue: String): RemoteActionResponse {
        val clean = rawValue.trim()
        if (clean.isEmpty()) {
            return RemoteActionResponse(
                ok = false,
                message = localizedString(R.string.remote_msg_empty_input)
            )
        }
        return when (type.trim().lowercase()) {
            "username" -> handleUsernameInput(clean)
            "rss" -> handleRssInput(clean)
            else -> handleSearchOrLinkInput(clean)
        }
    }

    private suspend fun handleUsernameInput(username: String): RemoteActionResponse {
        preferencesRepository.setIaUsername(username)
        _commands.emit(RemoteCommand.Navigate("favorites"))
        return RemoteActionResponse(
            ok = true,
            message = localizedString(R.string.remote_msg_username_saved)
        )
    }

    private suspend fun handleRssInput(rawFeed: String): RemoteActionResponse {
        return rssChannelRepository.addChannel(title = null, rawUrlOrCollection = rawFeed).fold(
            onSuccess = { channel ->
                _commands.emit(RemoteCommand.Navigate("rss"))
                RemoteActionResponse(
                    ok = true,
                    message = localizedString(R.string.remote_msg_rss_added, channel.title)
                )
            },
            onFailure = {
                RemoteActionResponse(
                    ok = false,
                    message = localizedString(R.string.remote_msg_rss_invalid)
                )
            }
        )
    }

    private suspend fun handleSearchOrLinkInput(queryOrLink: String): RemoteActionResponse {
        val linkId = ArchiveLinkParser.extractIdentifierOrNull(queryOrLink)
        if (linkId != null) {
            return openResolvedArchiveIdentifier(linkId)
        }
        _commands.emit(RemoteCommand.OpenSearch(queryOrLink))
        return RemoteActionResponse(
            ok = true,
            message = localizedString(R.string.remote_msg_searching, queryOrLink)
        )
    }

    private suspend fun openResolvedArchiveIdentifier(linkId: String): RemoteActionResponse {
        if (linkId.startsWith("@")) {
            _commands.emit(RemoteCommand.OpenCollection(linkId))
            return RemoteActionResponse(
                ok = true,
                message = localizedString(R.string.remote_msg_opening_profile, linkId)
            )
        }
        val details = catalogRepository.getMovieDetails(linkId).getOrNull()
        val command = if (details?.mediaKind == MediaKind.COLLECTION) {
            RemoteCommand.OpenCollection(details.identifier)
        } else {
            RemoteCommand.OpenDetails(linkId)
        }
        _commands.emit(command)
        return RemoteActionResponse(
            ok = true,
            message = localizedString(R.string.remote_msg_opening_item, linkId)
        )
    }

    private suspend fun handleExportBackup(): String {
        val json = backupRepository.exportBackupJson()
        val notice = localizedString(R.string.remote_msg_backup_exported)
        _serverState.update { it.copy(lastBackupNotice = notice) }
        return json
    }

    private suspend fun handleImportBackup(rawJson: String, replaceAll: Boolean): RemoteActionResponse {
        val mode = if (replaceAll) BackupImportMode.REPLACE else BackupImportMode.MERGE
        return backupRepository.importBackupJson(rawJson, mode).fold(
            onSuccess = { summary ->
                val updatedTheme = preferencesRepository.userPreferences.first().appTheme.toRemoteThemePayload()
                val msg = localizedString(
                    R.string.remote_msg_backup_restored,
                    summary.favoriteItemsCount,
                    summary.favoriteCollectionsCount,
                    summary.rssChannelsCount,
                    summary.historyItemsCount
                )
                _serverState.update { it.copy(lastBackupNotice = msg) }
                RemoteActionResponse(ok = true, message = msg, theme = updatedTheme)
            },
            onFailure = { err ->
                val msg = err.message?.takeIf { it.isNotBlank() }
                    ?: localizedString(R.string.remote_msg_backup_invalid)
                RemoteActionResponse(ok = false, message = msg)
            }
        )
    }

    private fun localizedString(@StringRes resId: Int, vararg args: Any): String {
        val osLocale = Resources.getSystem().configuration.locales.get(0) ?: Locale.getDefault()
        val effectiveLocale = resolveEffectiveLocale(activeAppLanguage, osLocale)
        val config = Configuration(context.resources.configuration).apply {
            setLocale(effectiveLocale)
        }
        val localizedCtx = context.createConfigurationContext(config)
        return if (args.isEmpty()) localizedCtx.getString(resId) else localizedCtx.getString(resId, *args)
    }

    private fun generateToken(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) {
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
    }
}
