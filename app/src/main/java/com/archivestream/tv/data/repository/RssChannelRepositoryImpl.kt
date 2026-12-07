package com.archivestream.tv.data.repository

import com.archivestream.tv.data.local.db.RssChannelDao
import com.archivestream.tv.data.local.db.RssChannelEntity
import com.archivestream.tv.data.remote.rss.RssFeedParser
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.domain.util.RssUrlBuilder
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

@Singleton
class RssChannelRepositoryImpl @Inject constructor(
    private val rssChannelDao: RssChannelDao,
    private val okHttpClient: OkHttpClient,
    private val rssFeedParser: RssFeedParser
) : RssChannelRepository {

    override fun observeSavedChannels(): Flow<List<RssChannel>> =
        rssChannelDao.observeAll().map { entities ->
            entities.map { entity ->
                RssChannel(
                    id = entity.id,
                    title = entity.title,
                    feedUrl = entity.feedUrl
                )
            }
        }

    override suspend fun addChannel(
        title: String?,
        rawUrlOrCollection: String
    ): Result<RssChannel> = withContext(Dispatchers.IO) {
        runCatching {
            val normalizedUrl = RssUrlBuilder.normalizeUserInputToFeedUrl(rawUrlOrCollection)
            val existing = rssChannelDao.findByUrl(normalizedUrl)
            if (existing != null) {
                return@runCatching RssChannel(existing.id, existing.title, existing.feedUrl)
            }

            val xml = downloadFeedXml(normalizedUrl)
            val parsed = rssFeedParser.parse(xml, fallbackChannelTitle = title ?: "Canal RSS")
            if (parsed.items.isEmpty()) {
                throw IllegalArgumentException("Feed RSS vazio ou sem itens do Internet Archive.")
            }

            val resolvedTitle = title?.trim()?.takeIf { it.isNotEmpty() } ?: parsed.channelTitle
            val insertedId = rssChannelDao.insert(
                RssChannelEntity(
                    title = resolvedTitle,
                    feedUrl = normalizedUrl,
                    addedAtEpochMs = System.currentTimeMillis()
                )
            )
            RssChannel(
                id = insertedId,
                title = resolvedTitle,
                feedUrl = normalizedUrl
            )
        }
    }

    override suspend fun removeChannel(channelId: Long) = withContext(Dispatchers.IO) {
        rssChannelDao.deleteById(channelId)
    }

    override suspend fun fetchChannelItems(channel: RssChannel): Result<List<ArchiveMediaSummary>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val xml = downloadFeedXml(channel.feedUrl)
                rssFeedParser.parse(xml, fallbackChannelTitle = channel.title).items
            }
        }

    private fun downloadFeedXml(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/rss+xml, application/xml, text/xml")
            .get()
            .build()

        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}")
            }
            return response.body?.string()?.takeIf { it.isNotBlank() }
                ?: throw IOException("Resposta RSS vazia")
        }
    }
}

