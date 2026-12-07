package com.archivestream.tv.domain.util

object ArchiveLinkParser {

    private val detailsOrDownloadRegex =
        Regex("archive\\.org/(?:details|download)/([^/?#&\\s]+)", RegexOption.IGNORE_CASE)

    fun extractIdentifierOrNull(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        val match = detailsOrDownloadRegex.find(trimmed)
        if (match != null) {
            return match.groupValues[1].trim().takeIf { it.isNotEmpty() }
        }
        if (trimmed.startsWith("@") && !trimmed.contains(' ') && trimmed.length > 1) {
            return trimmed
        }
        return null
    }

    fun isArchiveUrl(rawInput: String): Boolean =
        extractIdentifierOrNull(rawInput) != null
}
