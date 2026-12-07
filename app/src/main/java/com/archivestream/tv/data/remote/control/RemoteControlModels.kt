package com.archivestream.tv.data.remote.control

import android.view.KeyEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.ui.theme.colorSchemeFor
import java.util.Locale
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable

interface RemoteControlController {
    val serverState: StateFlow<RemoteServerState>
    val commands: SharedFlow<RemoteCommand>
    fun startServer()
    fun stopServer()
    fun regenerateToken()
}

sealed interface RemoteCommand {
    data class Key(val keyCode: Int) : RemoteCommand
    data class Navigate(val route: String) : RemoteCommand
    data class OpenSearch(val query: String) : RemoteCommand
    data class OpenDetails(val identifier: String) : RemoteCommand
    data class OpenCollection(val collectionId: String) : RemoteCommand
}

data class RemoteServerState(
    val isRunning: Boolean = false,
    val ipAddress: String = "",
    val port: Int = 8765,
    val token: String = "",
    val errorMessage: String? = null,
    val lastBackupNotice: String? = null
) {
    val pairUrl: String
        get() = if (isRunning && ipAddress.isNotBlank() && token.isNotBlank()) {
            "http://$ipAddress:$port/?token=$token"
        } else {
            ""
        }
}

@Serializable
data class RemoteThemePayload(
    val themeKey: String,
    val firmwareBadge: String,
    val styleMode: String,
    val isLight: Boolean,
    val isMonospace: Boolean,
    val cornerRadiusPx: Int,
    val bg: String,
    val panelTop: String,
    val panelBottom: String,
    val btnTop: String,
    val btnBottom: String,
    val bevelLight: String,
    val bevelDark: String,
    val rimOuter: String,
    val fg: String,
    val fgSecondary: String,
    val accent: String,
    val accentInk: String,
    val osdGreen: String,
    val alertCoral: String
)

@Serializable
data class RemoteStatusResponse(
    val ok: Boolean = true,
    val app: String = "ArchiveStream",
    val version: String = BuildConfig.VERSION_NAME,
    val locale: String = "en",
    val theme: RemoteThemePayload
)

@Serializable
data class RemoteActionResponse(
    val ok: Boolean,
    val message: String = "",
    val theme: RemoteThemePayload? = null
)

private val AERO_GLOSS_THEMES = setOf(
    AppTheme.FRUTIGER_AERO,
    AppTheme.MACOS_AQUA,
    AppTheme.WMP_9,
    AppTheme.Y2K_CHROME,
    AppTheme.MEDIA_CENTER_AERO
)

private val WIN32_BEVEL_THEMES = setOf(
    AppTheme.WIN95,
    AppTheme.MPC_HC
)

fun AppTheme.toRemoteThemePayload(): RemoteThemePayload {
    val scheme = colorSchemeFor(this)
    val styleMode = when {
        scheme.isFlatSharp -> "flat-crt"
        this in WIN32_BEVEL_THEMES -> "win32-bevel"
        this in AERO_GLOSS_THEMES -> "aero-gloss"
        else -> "cable-3d"
    }
    val radiusPx = when {
        scheme.isFlatSharp || this in WIN32_BEVEL_THEMES -> 0
        this == AppTheme.FRUTIGER_AERO || this == AppTheme.MACOS_AQUA -> 22
        else -> scheme.cardCornerRadius.value.toInt().coerceIn(4, 16)
    }

    return RemoteThemePayload(
        themeKey = storageKey,
        firmwareBadge = firmwareBadge,
        styleMode = styleMode,
        isLight = isLight,
        isMonospace = isMonospace,
        cornerRadiusPx = radiusPx,
        bg = scheme.slateBackground.toHexRgb(),
        panelTop = scheme.panelTop.toHexRgb(),
        panelBottom = scheme.panelBottom.toHexRgb(),
        btnTop = scheme.btnTop.toHexRgb(),
        btnBottom = scheme.btnBottom.toHexRgb(),
        bevelLight = scheme.bevelBtnLightTop.toHexRgb(),
        bevelDark = scheme.bevelBtnDark.toHexRgb(),
        rimOuter = scheme.rimOuter.toHexRgb(),
        fg = scheme.manilaFocus.toHexRgb(),
        fgSecondary = scheme.mistSecondary.toHexRgb(),
        accent = scheme.highlightYellow.toHexRgb(),
        accentInk = scheme.manilaInk.toHexRgb(),
        osdGreen = scheme.osdGreenBright.toHexRgb(),
        alertCoral = scheme.alertCoral.toHexRgb()
    )
}

internal fun Color.toHexRgb(): String {
    val rgb = toArgb() and 0xFFFFFF
    return String.format(Locale.ROOT, "#%06X", rgb)
}

internal enum class ParsedRemoteAction {
    DPAD_UP,
    DPAD_DOWN,
    DPAD_LEFT,
    DPAD_RIGHT,
    OK,
    BACK,
    PLAY_PAUSE,
    REWIND,
    FORWARD,
    NEXT,
    PREV,
    VOL_UP,
    VOL_DOWN,
    MUTE,
    NAV_HOME,
    NAV_SEARCH,
    NAV_FAVORITES,
    NAV_HISTORY,
    NAV_RSS,
    NAV_SETTINGS,
    CYCLE_THEME,
    CYCLE_SCANLINE;

    fun toKeyCodeOrNull(): Int? = when (this) {
        DPAD_UP -> KeyEvent.KEYCODE_DPAD_UP
        DPAD_DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
        DPAD_LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
        DPAD_RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
        OK -> KeyEvent.KEYCODE_DPAD_CENTER
        BACK -> KeyEvent.KEYCODE_BACK
        PLAY_PAUSE -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
        REWIND -> KeyEvent.KEYCODE_MEDIA_REWIND
        FORWARD -> KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
        NEXT -> KeyEvent.KEYCODE_MEDIA_NEXT
        PREV -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
        VOL_UP -> KeyEvent.KEYCODE_VOLUME_UP
        VOL_DOWN -> KeyEvent.KEYCODE_VOLUME_DOWN
        MUTE -> KeyEvent.KEYCODE_VOLUME_MUTE
        else -> null
    }

    companion object {
        fun fromWire(raw: String?): ParsedRemoteAction? =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
    }
}
