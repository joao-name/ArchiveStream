package com.archivestream.tv.domain.util

import java.util.Locale

object ArchiveMetadataSanitizer {

    private val scriptOrStyleRegex = Regex("<(script|style)[^>]*>[\\s\\S]*?</\\1>", RegexOption.IGNORE_CASE)
    private val lineBreakTagRegex = Regex("<\\s*(br|/p|/div|/li)\\s*/?>", RegexOption.IGNORE_CASE)
    private val anyHtmlTagRegex = Regex("<[^>]+>")
    private val multiWhitespaceRegex = Regex("[ \\t\\x0B\\f\\r]+")
    private val multiNewlineRegex = Regex("\\n{2,}")

    fun cleanDescription(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val withoutScripts = scriptOrStyleRegex.replace(raw, " ")
        val withBreaks = lineBreakTagRegex.replace(withoutScripts, "\n")
        val stripped = anyHtmlTagRegex.replace(withBreaks, " ")
        val decoded = decodeHtmlEntities(stripped)
        return decoded
            .lines()
            .map { multiWhitespaceRegex.replace(it, " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .let { multiNewlineRegex.replace(it, " ").trim() }
    }

    fun cleanYear(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val match = Regex("\\b(18\\d{2}|19\\d{2}|20\\d{2})\\b").find(raw)
        return match?.value ?: raw.trim().take(4).takeIf { it.isNotEmpty() }
    }

    fun formatDurationSeconds(rawSeconds: Double?): String? {
        val totalSeconds = rawSeconds?.toLong()?.takeIf { it > 0L } ?: return null
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return when {
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            minutes > 0 -> "${minutes} min"
            else -> "${seconds}s"
        }
    }

    fun parseDurationSeconds(rawRuntime: String?): Double? {
        if (rawRuntime.isNullOrBlank()) return null
        val trimmed = rawRuntime.trim()
        trimmed.toDoubleOrNull()?.let { return it }

        val parts = trimmed.split(":").mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            3 -> (parts[0] * 3600 + parts[1] * 60 + parts[2]).toDouble()
            2 -> (parts[0] * 60 + parts[1]).toDouble()
            else -> null
        }
    }

    fun normalizeUsername(raw: String): String {
        return raw.trim()
            .removePrefix("@")
            .removePrefix("fav-")
            .trim()
    }

    fun buildThumbnailUrl(identifier: String): String =
        "https://archive.org/services/img/${identifier.trim()}"

    private val namedEntities = mapOf(
        "&nbsp;" to " ",
        "&amp;" to "&",
        "&quot;" to "\"",
        "&#39;" to "'",
        "&apos;" to "'",
        "&lt;" to "<",
        "&gt;" to ">",
        "&mdash;" to "—",
        "&ndash;" to "–",
        "&hellip;" to "…",
        "&aacute;" to "á", "&Aacute;" to "Á",
        "&agrave;" to "à", "&Agrave;" to "À",
        "&acirc;" to "â", "&Acirc;" to "Â",
        "&atilde;" to "ã", "&Atilde;" to "Ã",
        "&eacute;" to "é", "&Eacute;" to "É",
        "&ecirc;" to "ê", "&Ecirc;" to "Ê",
        "&iacute;" to "í", "&Iacute;" to "Í",
        "&oacute;" to "ó", "&Oacute;" to "Ó",
        "&ocirc;" to "ô", "&Ocirc;" to "Ô",
        "&otilde;" to "õ", "&Otilde;" to "Õ",
        "&uacute;" to "ú", "&Uacute;" to "Ú",
        "&ccedil;" to "ç", "&Ccedil;" to "Ç",
        "&ntilde;" to "ñ", "&Ntilde;" to "Ñ"
    )

    private fun decodeHtmlEntities(input: String): String {
        var result = input
        for ((entity, replacement) in namedEntities) {
            if (result.contains(entity, ignoreCase = false)) {
                result = result.replace(entity, replacement)
            }
        }
        return result
            .replace(Regex("&#x([0-9a-fA-F]+);")) { match ->
                val code = match.groupValues[1].toIntOrNull(16)
                if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else ""
            }
            .replace(Regex("&#(\\d+);")) { match ->
                val code = match.groupValues[1].toIntOrNull()
                if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else ""
            }
    }

    fun humanizeCollectionLabel(rawCollection: String?): String {
        if (rawCollection.isNullOrBlank()) return "ARCHIVE.ORG"
        return rawCollection
            .removePrefix("fav-")
            .replace('_', ' ')
            .trim()
            .uppercase(Locale.ROOT)
    }
}
