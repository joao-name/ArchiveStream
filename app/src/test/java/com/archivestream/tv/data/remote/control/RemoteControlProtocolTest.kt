package com.archivestream.tv.data.remote.control

import android.view.KeyEvent
import com.archivestream.tv.domain.model.AppTheme
import java.net.HttpURLConnection
import java.net.URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteControlProtocolTest {

    @Test
    fun `all 17 AppThemes map to valid hex colors and expected remote styleMode`() {
        val hexRegex = Regex("^#[0-9A-F]{6}$")
        AppTheme.entries.forEach { theme ->
            val payload = theme.toRemoteThemePayload()
            assertEquals(theme.storageKey, payload.themeKey)
            assertTrue("bg invalid for ${theme.name}: ${payload.bg}", hexRegex.matches(payload.bg))
            assertTrue("btnTop invalid for ${theme.name}: ${payload.btnTop}", hexRegex.matches(payload.btnTop))
            assertTrue("fg invalid for ${theme.name}: ${payload.fg}", hexRegex.matches(payload.fg))
            assertTrue("accent invalid for ${theme.name}: ${payload.accent}", hexRegex.matches(payload.accent))
        }

        assertEquals("aero-gloss", AppTheme.FRUTIGER_AERO.toRemoteThemePayload().styleMode)
        assertEquals("win32-bevel", AppTheme.WIN95.toRemoteThemePayload().styleMode)
        assertEquals("win32-bevel", AppTheme.MPC_HC.toRemoteThemePayload().styleMode)
        assertEquals("flat-crt", AppTheme.TELETEXT_GREEN.toRemoteThemePayload().styleMode)
        assertEquals("cable-3d", AppTheme.CABO_90S.toRemoteThemePayload().styleMode)

        val defaultStatus = RemoteStatusResponse(theme = AppTheme.CABO_90S.toRemoteThemePayload())
        assertEquals("en", defaultStatus.locale)
        val ptStatus = RemoteStatusResponse(locale = "pt", theme = AppTheme.CABO_90S.toRemoteThemePayload())
        assertEquals("pt", ptStatus.locale)
    }

    @Test
    fun `wire commands parse case-insensitively and map to Android KeyCodes`() {
        assertEquals(KeyEvent.KEYCODE_DPAD_UP, ParsedRemoteAction.fromWire("dpad_up")?.toKeyCodeOrNull())
        assertEquals(KeyEvent.KEYCODE_DPAD_CENTER, ParsedRemoteAction.fromWire("OK")?.toKeyCodeOrNull())
        assertEquals(KeyEvent.KEYCODE_BACK, ParsedRemoteAction.fromWire("BACK")?.toKeyCodeOrNull())
        assertEquals(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, ParsedRemoteAction.fromWire("PLAY_PAUSE")?.toKeyCodeOrNull())
        assertNotNull(ParsedRemoteAction.fromWire("CYCLE_THEME"))
        assertNull(ParsedRemoteAction.fromWire("CYCLE_THEME")?.toKeyCodeOrNull())
        assertNull(ParsedRemoteAction.fromWire("UNKNOWN_CMD"))
    }

    @Test
    fun `query string parser decodes tokens and ignores malformed segments`() {
        val parsed = RemoteControlServer.parseQueryString("token=AB12CD&foo=bar%20baz&invalid")
        assertEquals("AB12CD", parsed["token"])
        assertEquals("bar baz", parsed["foo"])
        assertEquals(2, parsed.size)
    }

    @Test
    fun `backup endpoints enforce token auth, export JSON with attachment header, and pass mode on import`() {
        var capturedBody = ""
        var capturedReplace = false
        val server = RemoteControlServer(
            htmlProvider = { "<html></html>" },
            tokenProvider = { "SEC123" },
            statusProvider = { RemoteStatusResponse(locale = "pt", theme = AppTheme.CABO_90S.toRemoteThemePayload()) },
            onCommand = { RemoteActionResponse(ok = true) },
            onInput = { _, _ -> RemoteActionResponse(ok = true) },
            onExportBackup = { """{"schemaVersion":1,"appVersion":"4.2.0"}""" },
            onImportBackup = { body, replace ->
                capturedBody = body
                capturedReplace = replace
                RemoteActionResponse(ok = true, message = "ok")
            }
        )

        val port = server.start(preferredPort = 0)
        try {
            val unauthConn = URL("http://127.0.0.1:$port/api/backup?token=WRONG").openConnection() as HttpURLConnection
            assertEquals(401, unauthConn.responseCode)
            unauthConn.disconnect()

            val exportConn = URL("http://127.0.0.1:$port/api/backup?token=SEC123").openConnection() as HttpURLConnection
            assertEquals(200, exportConn.responseCode)
            val disposition = exportConn.getHeaderField("Content-Disposition").orEmpty()
            assertTrue("Expected attachment header, got: $disposition", disposition.contains("attachment"))
            assertTrue("Expected .json filename, got: $disposition", disposition.contains(".json"))
            val exportedBody = exportConn.inputStream.bufferedReader().use { it.readText() }
            assertTrue(exportedBody.contains("\"schemaVersion\":1"))
            exportConn.disconnect()

            val importConn = URL("http://127.0.0.1:$port/api/backup?token=SEC123&mode=replace")
                .openConnection() as HttpURLConnection
            importConn.requestMethod = "POST"
            importConn.doOutput = true
            importConn.setRequestProperty("Content-Type", "application/json")
            importConn.outputStream.use { it.write("""{"schemaVersion":1}""".toByteArray()) }
            assertEquals(200, importConn.responseCode)
            val importResp = importConn.inputStream.bufferedReader().use { it.readText() }
            assertTrue(importResp.contains("\"ok\":true"))
            assertEquals("""{"schemaVersion":1}""", capturedBody)
            assertTrue(capturedReplace)
            importConn.disconnect()

            val mergeConn = URL("http://127.0.0.1:$port/api/backup?token=SEC123&mode=merge")
                .openConnection() as HttpURLConnection
            mergeConn.requestMethod = "POST"
            mergeConn.doOutput = true
            mergeConn.outputStream.use { it.write("""{"schemaVersion":1}""".toByteArray()) }
            assertEquals(200, mergeConn.responseCode)
            assertFalse(capturedReplace)
            mergeConn.disconnect()
        } finally {
            server.stop()
        }
    }
}
