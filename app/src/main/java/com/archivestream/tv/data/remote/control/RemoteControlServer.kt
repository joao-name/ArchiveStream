package com.archivestream.tv.data.remote.control

import com.archivestream.tv.domain.util.isPortugueseLocale
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal data class HttpRequestParsed(
    val method: String,
    val path: String,
    val queryParams: Map<String, String>,
    val body: String
)

@Serializable
private data class WireCommandRequest(val action: String = "")

@Serializable
private data class WireInputRequest(val type: String = "", val value: String = "")

class RemoteControlServer(
    private val htmlProvider: () -> String,
    private val tokenProvider: () -> String,
    private val statusProvider: suspend () -> RemoteStatusResponse,
    private val onCommand: suspend (String) -> RemoteActionResponse,
    private val onInput: suspend (type: String, value: String) -> RemoteActionResponse,
    private val onExportBackup: (suspend () -> String)? = null,
    private val onImportBackup: (suspend (rawJson: String, replaceAll: Boolean) -> RemoteActionResponse)? = null,
    private val onReadCrashLog: (() -> String)? = null,
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    val isRunning: Boolean
        get() = serverSocket != null && serverSocket?.isClosed == false

    val boundPort: Int
        get() = serverSocket?.localPort ?: 0

    fun start(preferredPort: Int = 8765): Int {
        stop()
        val socket = runCatching { ServerSocket(preferredPort) }
            .getOrElse { ServerSocket(0) }
        socket.reuseAddress = true
        serverSocket = socket

        acceptJob = scope.launch {
            while (isActive && !socket.isClosed) {
                val client = runCatching { socket.accept() }.getOrNull() ?: break
                launch { handleClient(client) }
            }
        }
        return socket.localPort
    }

    fun stop() {
        acceptJob?.cancel()
        acceptJob = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    private suspend fun handleClient(socket: Socket) {
        socket.use { processClientSocket(it) }
    }

    private suspend fun processClientSocket(client: Socket) {
        client.soTimeout = 10_000
        val req = readHttpRequest(BufferedInputStream(client.getInputStream())) ?: return
        val out = client.getOutputStream()

        if (req.method == "OPTIONS") {
            writeResponse(out, 204, "text/plain", "")
            return
        }
        if (isStaticIndexRequest(req)) {
            writeResponse(out, 200, "text/html; charset=utf-8", htmlProvider())
            return
        }
        if (!isAuthorized(req)) {
            val msg = if (isPortugueseLocale()) "Token inválido" else "Invalid token"
            val body = json.encodeToString(RemoteActionResponse(ok = false, message = msg))
            writeResponse(out, 401, JSON_CONTENT_TYPE, body)
            return
        }
        routeAuthenticatedRequest(req, out)
    }

    private fun isStaticIndexRequest(req: HttpRequestParsed): Boolean =
        req.method == "GET" && (req.path == "/" || req.path == "/index.html")

    private fun isAuthorized(req: HttpRequestParsed): Boolean {
        val expectedToken = tokenProvider()
        if (expectedToken.isBlank()) return true
        return req.queryParams["token"].orEmpty() == expectedToken
    }

    private suspend fun routeAuthenticatedRequest(req: HttpRequestParsed, out: OutputStream) {
        when ("${req.method} ${req.path}") {
            "GET /api/status" -> handleStatusRoute(out)
            "POST /api/command" -> handleCommandRoute(req, out)
            "POST /api/input" -> handleInputRoute(req, out)
            "GET /api/backup" -> handleBackupExportRoute(out)
            "POST /api/backup" -> handleBackupImportRoute(req, out)
            "GET /api/crash" -> handleCrashLogRoute(out)
            else -> writeResponse(out, 404, JSON_CONTENT_TYPE, """{"ok":false,"message":"Not found"}""")
        }
    }

    private suspend fun handleStatusRoute(out: OutputStream) {
        val status = statusProvider()
        writeResponse(out, 200, JSON_CONTENT_TYPE, json.encodeToString(status))
    }

    private suspend fun handleCommandRoute(req: HttpRequestParsed, out: OutputStream) {
        val payload = runCatching { json.decodeFromString<WireCommandRequest>(req.body) }.getOrNull()
        val resp = if (payload != null && payload.action.isNotBlank()) {
            onCommand(payload.action)
        } else {
            RemoteActionResponse(ok = false, message = if (isPortugueseLocale()) "Comando vazio" else "Empty command")
        }
        writeResponse(out, 200, JSON_CONTENT_TYPE, json.encodeToString(resp))
    }

    private suspend fun handleInputRoute(req: HttpRequestParsed, out: OutputStream) {
        val payload = runCatching { json.decodeFromString<WireInputRequest>(req.body) }.getOrNull()
        val resp = if (payload != null && payload.value.isNotBlank()) {
            onInput(payload.type, payload.value)
        } else {
            RemoteActionResponse(ok = false, message = if (isPortugueseLocale()) "Texto vazio" else "Empty text")
        }
        writeResponse(out, 200, JSON_CONTENT_TYPE, json.encodeToString(resp))
    }

    private suspend fun handleBackupExportRoute(out: OutputStream) {
        val exporter = onExportBackup
        if (exporter == null) {
            val msg = if (isPortugueseLocale()) "Backup indisponível" else "Backup unavailable"
            val body = json.encodeToString(RemoteActionResponse(ok = false, message = msg))
            writeResponse(out, 404, JSON_CONTENT_TYPE, body)
            return
        }
        val payload = exporter()
        val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        writeResponse(
            out = out,
            statusCode = 200,
            contentType = JSON_CONTENT_TYPE,
            body = payload,
            extraHeaders = mapOf(
                "Content-Disposition" to "attachment; filename=\"archivestream-backup-$dateStamp.json\""
            )
        )
    }

    private suspend fun handleBackupImportRoute(req: HttpRequestParsed, out: OutputStream) {
        val importer = onImportBackup
        if (importer == null) {
            val msg = if (isPortugueseLocale()) "Backup indisponível" else "Backup unavailable"
            val body = json.encodeToString(RemoteActionResponse(ok = false, message = msg))
            writeResponse(out, 404, JSON_CONTENT_TYPE, body)
            return
        }
        val replaceAll = req.queryParams["mode"].equals("replace", ignoreCase = true)
        val resp = if (req.body.isNotBlank()) {
            importer(req.body, replaceAll)
        } else {
            RemoteActionResponse(
                ok = false,
                message = if (isPortugueseLocale()) "Arquivo de backup vazio." else "Backup file is empty."
            )
        }
        writeResponse(out, 200, JSON_CONTENT_TYPE, json.encodeToString(resp))
    }

    private fun handleCrashLogRoute(out: OutputStream) {
        val emptyMsg = if (isPortugueseLocale()) "Nenhum crash registrado." else "No crash recorded."
        val logText = onReadCrashLog?.invoke() ?: emptyMsg
        writeResponse(out, 200, "text/plain; charset=utf-8", logText)
    }

    private fun readHttpRequest(input: BufferedInputStream): HttpRequestParsed? {
        val headerText = readHeaderText(input) ?: return null
        val lines = headerText.split("\r\n").filter { it.isNotEmpty() }
        val requestParts = lines.firstOrNull()?.split(" ") ?: return null
        if (requestParts.size < 2) return null

        val method = requestParts[0].uppercase()
        val rawTarget = requestParts[1]
        val path = rawTarget.substringBefore('?')
        val queryParams = parseQueryString(rawTarget.substringAfter('?', ""))
        val contentLength = extractContentLength(lines)
        val body = readBodyText(input, contentLength)
        return HttpRequestParsed(method = method, path = path, queryParams = queryParams, body = body)
    }

    private fun readHeaderText(input: BufferedInputStream): String? {
        val headerBytes = ByteArrayOutputStream()
        var matched = 0
        var total = 0
        while (total < MAX_HEADER_BYTES && matched < 4) {
            val b = input.read()
            if (b == -1) break
            headerBytes.write(b)
            total++
            matched = nextHeaderDelimiterMatch(matched, b)
        }
        if (headerBytes.size() == 0) return null
        return headerBytes.toString(StandardCharsets.UTF_8.name())
    }

    private fun nextHeaderDelimiterMatch(matched: Int, byteVal: Int): Int = when {
        matched == 0 && byteVal == '\r'.code -> 1
        matched == 1 && byteVal == '\n'.code -> 2
        matched == 2 && byteVal == '\r'.code -> 3
        matched == 3 && byteVal == '\n'.code -> 4
        byteVal == '\r'.code -> 1
        else -> 0
    }

    private fun extractContentLength(lines: List<String>): Int =
        lines.drop(1).firstNotNullOfOrNull(::parseContentLengthLine) ?: 0

    private fun parseContentLengthLine(line: String): Int? {
        val colon = line.indexOf(':')
        if (colon <= 0) return null
        val key = line.substring(0, colon).trim().lowercase()
        if (key != "content-length") return null
        return line.substring(colon + 1).trim().toIntOrNull()
    }

    private fun readBodyText(input: BufferedInputStream, contentLength: Int): String {
        val safeLength = contentLength.coerceIn(0, MAX_BODY_BYTES)
        if (safeLength <= 0) return ""
        val bodyBytes = ByteArray(safeLength)
        var read = 0
        while (read < safeLength) {
            val count = input.read(bodyBytes, read, safeLength - read)
            if (count <= 0) break
            read += count
        }
        return if (read > 0) String(bodyBytes, 0, read, StandardCharsets.UTF_8) else ""
    }

    private fun writeResponse(
        out: OutputStream,
        statusCode: Int,
        contentType: String,
        body: String,
        extraHeaders: Map<String, String> = emptyMap()
    ) {
        val statusText = when (statusCode) {
            200 -> "OK"
            204 -> "No Content"
            401 -> "Unauthorized"
            404 -> "Not Found"
            else -> "Error"
        }
        val bodyBytes = body.toByteArray(StandardCharsets.UTF_8)
        val headers = buildString {
            append("HTTP/1.1 $statusCode $statusText\r\n")
            append("Content-Type: $contentType\r\n")
            append("Content-Length: ${bodyBytes.size}\r\n")
            extraHeaders.forEach { (k, v) ->
                append("$k: $v\r\n")
            }
            append("Cache-Control: no-store, max-age=0\r\n")
            append("Access-Control-Allow-Origin: *\r\n")
            append("Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n")
            append("Access-Control-Allow-Headers: Content-Type\r\n")
            append("Connection: close\r\n\r\n")
        }
        out.write(headers.toByteArray(StandardCharsets.UTF_8))
        if (bodyBytes.isNotEmpty()) {
            out.write(bodyBytes)
        }
        out.flush()
    }

    companion object {
        private const val MAX_HEADER_BYTES = 16 * 1024
        private const val MAX_BODY_BYTES = 2 * 1024 * 1024
        private const val JSON_CONTENT_TYPE = "application/json; charset=utf-8"

        internal fun parseQueryString(rawQuery: String): Map<String, String> {
            if (rawQuery.isBlank()) return emptyMap()
            return rawQuery.split('&')
                .mapNotNull { pair ->
                    val idx = pair.indexOf('=')
                    if (idx <= 0) return@mapNotNull null
                    val k = decode(pair.substring(0, idx))
                    val v = decode(pair.substring(idx + 1))
                    k to v
                }
                .toMap()
        }

        private fun decode(value: String): String =
            runCatching { URLDecoder.decode(value, StandardCharsets.UTF_8.name()) }.getOrDefault(value)

        fun detectLocalIpv4Address(): String? {
            val interfaces = runCatching { NetworkInterface.getNetworkInterfaces()?.toList().orEmpty() }
                .getOrDefault(emptyList())
            return interfaces
                .asSequence()
                .filter(::isUsableInterface)
                .flatMap { extractInterfaceCandidates(it).asSequence() }
                .minByOrNull { it.first }
                ?.second
        }

        private fun isUsableInterface(iface: NetworkInterface): Boolean =
            iface.isUp && !iface.isLoopback && !iface.isVirtual

        private fun interfacePriority(name: String): Int = when {
            name.startsWith("wlan", ignoreCase = true) -> 0
            name.startsWith("eth", ignoreCase = true) -> 1
            else -> 2
        }

        private fun extractInterfaceCandidates(iface: NetworkInterface): List<Pair<Int, String>> {
            val priority = interfacePriority(iface.name)
            return iface.inetAddresses
                .toList()
                .filterIsInstance<Inet4Address>()
                .filter { !it.isLoopbackAddress && !it.isLinkLocalAddress }
                .mapNotNull { addr ->
                    addr.hostAddress?.takeIf { it.isNotBlank() }?.let { priority to it }
                }
        }
    }
}
