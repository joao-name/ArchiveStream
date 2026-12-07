package com.archivestream.tv.ui.screens.player

import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaKind
import java.util.concurrent.ConcurrentHashMap

data class QueuePlaylistEntry(
    val identifier: String,
    val title: String,
    val year: String? = null,
    val thumbnailUrl: String = ""
)

object PlayerQueueHolder {
    @Volatile
    private var activeListTitle: String = ""

    @Volatile
    private var activeEntries: List<QueuePlaylistEntry> = emptyList()

    private val metaById = ConcurrentHashMap<String, QueuePlaylistEntry>()

    fun setActiveList(listTitle: String, items: List<ArchiveMediaSummary>) {
        val playable = items
            .filter { it.mediaKind != MediaKind.COLLECTION && !it.identifier.startsWith("@") }
            .distinctBy { it.identifier }
            .map { summary ->
                QueuePlaylistEntry(
                    identifier = summary.identifier,
                    title = summary.title.ifBlank { summary.identifier },
                    year = summary.year,
                    thumbnailUrl = summary.thumbnailUrl
                )
            }
        activeListTitle = listTitle
        activeEntries = playable
        playable.forEach { entry ->
            metaById[entry.identifier] = entry
        }
    }

    fun getListTitle(): String = activeListTitle

    fun getEntry(identifier: String): QueuePlaylistEntry? = metaById[identifier]

    fun resolveQueueFor(identifier: String, maxItems: Int = 40): Pair<List<String>, Int>? {
        val list = activeEntries
        if (list.size <= 1) return null
        val index = list.indexOfFirst { it.identifier == identifier }
        if (index < 0) return null
        val start = (index - (maxItems / 4)).coerceAtLeast(0)
        val end = (start + maxItems).coerceAtMost(list.size)
        val slice = list.subList(start, end)
        val sliceIds = slice.map { it.identifier }
        val sliceIndex = (index - start).coerceIn(0, sliceIds.lastIndex)
        return sliceIds to sliceIndex
    }

    fun clear() {
        activeListTitle = ""
        activeEntries = emptyList()
        metaById.clear()
    }
}
