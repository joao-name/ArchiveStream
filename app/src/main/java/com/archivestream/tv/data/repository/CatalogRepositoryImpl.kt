package com.archivestream.tv.data.repository

import com.archivestream.tv.data.local.db.MetadataCacheDao
import com.archivestream.tv.data.local.db.MetadataCacheEntity
import com.archivestream.tv.data.remote.InternetArchiveService
import com.archivestream.tv.data.remote.RelatedItemsService
import com.archivestream.tv.data.remote.dto.AccountHitDto
import com.archivestream.tv.data.remote.dto.ItemMetadataResponseDto
import com.archivestream.tv.data.remote.dto.SearchDocDto
import com.archivestream.tv.domain.model.ArchiveFileEntry
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.domain.util.isPortugueseLocale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val service: InternetArchiveService,
    private val relatedItemsService: RelatedItemsService,
    private val metadataCacheDao: MetadataCacheDao,
    private val json: Json
) : CatalogRepository {

    override suspend fun getCollectionItems(
        collectionId: String,
        displayLabel: String,
        page: Int,
        rows: Int,
        yearRange: YearRange?,
        mediaFilter: MediaKind?,
        textFilter: String?,
        filters: MediaFilterCriteria
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            fetchCollectionItems(
                collectionId = collectionId,
                displayLabel = displayLabel,
                page = page,
                rows = rows,
                yearRange = yearRange,
                mediaFilter = mediaFilter,
                textFilter = textFilter,
                filters = filters
            )
        }
    }

    override suspend fun getSubCollections(
        collectionId: String,
        page: Int,
        rows: Int,
        textFilter: String?
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            fetchSubCollections(collectionId, page, rows, textFilter)
        }
    }

    override suspend fun searchMedia(
        query: String,
        page: Int,
        rows: Int,
        yearRange: YearRange?,
        collectionsOnly: Boolean,
        filters: MediaFilterCriteria
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            executeMediaSearch(query, page, rows, yearRange, collectionsOnly, filters)
        }
    }

    override suspend fun getMovieDetails(
        identifier: String,
        forceRefresh: Boolean
    ): Result<ArchiveMediaDetails> = withContext(Dispatchers.IO) {
        runCatching {
            fetchMovieDetails(identifier, forceRefresh)
        }
    }

    override suspend fun getSimilarItems(
        identifier: String,
        fallbackCollection: String?
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            fetchSimilarItems(identifier, fallbackCollection)
        }
    }

    override suspend fun getUserPublicFavorites(
        profileId: String,
        page: Int,
        rows: Int
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            fetchUserPublicFavorites(profileId, page, rows)
        }
    }

    override suspend fun getItemsByIdentifiers(
        identifiers: List<String>,
        displayLabel: String
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            fetchItemsByIdentifiers(identifiers, displayLabel)
        }
    }

    private suspend fun fetchItemsByIdentifiers(
        identifiers: List<String>,
        displayLabel: String
    ): List<ArchiveMediaSummary> {
        val requested = identifiers
            .map { it.trim() }
            .filter { SAFE_IDENTIFIER.matches(it) }
            .distinct()
        if (requested.isEmpty()) return emptyList()

        val idClause = requested.joinToString(" OR ") { "\"$it\"" }
        val response = service.searchMovies(
            query = "identifier:($idClause) AND $PLAYABLE_OR_COLLECTION_MEDIATYPES",
            rows = requested.size,
            page = 1
        )
        val byId = response.response.docs
            .filter { it.identifier.isNotBlank() }
            .associateBy { it.identifier.trim() }
        return requested.mapNotNull { id -> byId[id]?.toSummary(fallbackCollection = displayLabel) }
    }

    private suspend fun fetchCollectionItems(
        collectionId: String,
        displayLabel: String,
        page: Int,
        rows: Int,
        yearRange: YearRange?,
        mediaFilter: MediaKind?,
        textFilter: String?,
        filters: MediaFilterCriteria
    ): List<ArchiveMediaSummary> {
        val effectiveYear = resolveEffectiveYearRange(filters, yearRange)
        val effectiveMedia = filters.mediaKind ?: mediaFilter
        val cleanColId = collectionId.trim()
        if (cleanColId.startsWith("@")) {
            val accountFilter = AccountUploadFilter(
                mediaKind = effectiveMedia,
                yearRange = effectiveYear,
                text = textFilter?.trim()?.lowercase().orEmpty(),
                subject = filters.subject.trim().lowercase(),
                creator = filters.creator.trim().lowercase()
            )
            return fetchAccountUploads(cleanColId, displayLabel, page, rows, accountFilter)
        }

        val parts = mutableListOf(
            buildScopeClause(cleanColId),
            resolveMediaTypeClause(effectiveMedia)
        )
        parts += filters.copy(yearRange = effectiveYear).toSolrClauses(includeCollection = false)
        parts.appendUserTextClause(textFilter)

        val response = service.searchMovies(
            query = parts.joinToString(" AND "),
            rows = rows,
            page = page
        )
        return response.response.docs
            .filter { it.identifier.isNotBlank() }
            .map { it.toSummary(fallbackCollection = displayLabel) }
    }

    private suspend fun fetchAccountUploads(
        cleanColId: String,
        displayLabel: String,
        page: Int,
        rows: Int,
        filter: AccountUploadFilter
    ): List<ArchiveMediaSummary> {
        val accountResponse = service.getAccountDetails(
            pageTarget = cleanColId,
            hitsPerPage = rows,
            page = page
        )
        val hits = accountResponse.response?.body?.pageElements?.uploads?.hits?.hits.orEmpty()
        return hits
            .mapNotNull { it.toSummary(fallbackCollection = displayLabel) }
            .filter { matchesAccountUpload(it, filter) }
    }

    private fun matchesAccountUpload(summary: ArchiveMediaSummary, filter: AccountUploadFilter): Boolean {
        return matchesMediaKind(summary.mediaKind, filter.mediaKind) &&
            matchesYearRange(summary.year, filter.yearRange) &&
            matchesTextQuery(summary, filter.text) &&
            matchesFacetKeywords(summary, filter.subject, filter.creator)
    }

    private fun matchesMediaKind(kind: MediaKind, expected: MediaKind?): Boolean = when (expected) {
        MediaKind.VIDEO -> kind == MediaKind.VIDEO
        MediaKind.AUDIO -> kind == MediaKind.AUDIO
        MediaKind.COLLECTION -> kind == MediaKind.COLLECTION
        null -> kind != MediaKind.COLLECTION
    }

    private fun matchesYearRange(yearText: String?, range: YearRange): Boolean {
        if (!range.isActive) return true
        val year = yearText?.toIntOrNull() ?: return false
        val startOk = range.startYear == null || year >= range.startYear
        val endOk = range.endYear == null || year <= range.endYear
        return startOk && endOk
    }

    private fun matchesTextQuery(summary: ArchiveMediaSummary, cleanText: String): Boolean {
        if (cleanText.isEmpty()) return true
        return summary.title.lowercase().contains(cleanText) ||
            summary.identifier.lowercase().contains(cleanText) ||
            summary.cleanSynopsis.lowercase().contains(cleanText)
    }

    private fun matchesFacetKeywords(
        summary: ArchiveMediaSummary,
        cleanSubject: String,
        cleanCreator: String
    ): Boolean {
        val subjectMatch = cleanSubject.isEmpty() ||
            summary.title.lowercase().contains(cleanSubject) ||
            summary.cleanSynopsis.lowercase().contains(cleanSubject)
        val creatorMatch = cleanCreator.isEmpty() ||
            summary.title.lowercase().contains(cleanCreator) ||
            summary.identifier.lowercase().contains(cleanCreator)
        return subjectMatch && creatorMatch
    }

    private suspend fun fetchSubCollections(
        collectionId: String,
        page: Int,
        rows: Int,
        textFilter: String?
    ): List<ArchiveMediaSummary> {
        val cleanColId = collectionId.trim()
        if (cleanColId.startsWith("@")) {
            return fetchAccountSubCollections(cleanColId, page, rows, textFilter)
        }
        val parts = mutableListOf(
            buildScopeClause(cleanColId),
            "mediatype:collection"
        )
        parts.appendUserTextClause(textFilter)
        val response = service.searchMovies(
            query = parts.joinToString(" AND "),
            rows = rows,
            page = page
        )
        return response.response.docs
            .filter { it.identifier.isNotBlank() }
            .map { doc ->
                val subFallback = if (isPortugueseLocale()) "SUB-COLEÇÃO" else "SUB-COLLECTION"
                doc.toSummary(fallbackCollection = subFallback)
                    .copy(mediaKind = MediaKind.COLLECTION)
            }
    }

    private suspend fun fetchAccountSubCollections(
        cleanColId: String,
        page: Int,
        rows: Int,
        textFilter: String?
    ): List<ArchiveMediaSummary> {
        if (page > 1) return emptyList()
        val accountResponse = service.getAccountDetails(
            pageTarget = cleanColId,
            hitsPerPage = rows,
            page = 1
        )
        val cleanText = textFilter?.trim()?.lowercase().orEmpty()
        val profileColFallback = if (isPortugueseLocale()) "COLEÇÃO DO PERFIL" else "PROFILE COLLECTION"
        return accountResponse.response?.body?.pageElements?.collections?.hits?.hits.orEmpty()
            .mapNotNull { it.toSummary(fallbackCollection = profileColFallback) }
            .map { it.copy(mediaKind = MediaKind.COLLECTION) }
            .filter { matchesSubCollectionText(it, cleanText) }
    }

    private fun matchesSubCollectionText(summary: ArchiveMediaSummary, cleanText: String): Boolean {
        if (cleanText.isEmpty()) return true
        return summary.title.lowercase().contains(cleanText) ||
            summary.identifier.lowercase().contains(cleanText)
    }

    private suspend fun executeMediaSearch(
        query: String,
        page: Int,
        rows: Int,
        yearRange: YearRange?,
        collectionsOnly: Boolean,
        filters: MediaFilterCriteria
    ): List<ArchiveMediaSummary> {
        val cleanedQuery = sanitizeUserQuery(query)
        val effectiveYear = resolveEffectiveYearRange(filters, yearRange)
        val effectiveFilters = filters.copy(yearRange = effectiveYear)
        if (cleanedQuery.isEmpty() && !collectionsOnly && !effectiveFilters.isActive) {
            return emptyList()
        }

        val solrQuery = buildSearchQuery(cleanedQuery, collectionsOnly, effectiveFilters)
        val response = service.searchMovies(query = solrQuery, rows = rows, page = page)
        return response.response.docs
            .filter { it.identifier.isNotBlank() }
            .map { it.toSearchSummary(collectionsOnly) }
    }

    private fun buildSearchQuery(
        cleanedQuery: String,
        collectionsOnly: Boolean,
        effectiveFilters: MediaFilterCriteria
    ): String {
        val parts = mutableListOf<String>()
        if (cleanedQuery.isNotEmpty()) {
            parts += "($cleanedQuery)"
        }
        parts += resolveMediaTypeClause(effectiveFilters.mediaKind, collectionsOnly)
        parts += effectiveFilters.toSolrClauses(includeCollection = true)
        return parts.joinToString(" AND ")
    }

    private fun SearchDocDto.toSearchSummary(collectionsOnly: Boolean): ArchiveMediaSummary {
        val primaryCol = resolveSearchCollectionLabel(this, collectionsOnly)
        val summary = toSummary(fallbackCollection = ArchiveMetadataSanitizer.humanizeCollectionLabel(primaryCol))
        return if (collectionsOnly) summary.copy(mediaKind = MediaKind.COLLECTION) else summary
    }

    private fun resolveSearchCollectionLabel(doc: SearchDocDto, collectionsOnly: Boolean): String {
        if (collectionsOnly) return if (isPortugueseLocale()) "COLEÇÃO" else "COLLECTION"
        return doc.collection.firstOrNull {
            !it.equals("movies", ignoreCase = true) && !it.equals("audio", ignoreCase = true)
        } ?: doc.collection.firstOrNull() ?: "archive.org"
    }

    private suspend fun fetchMovieDetails(identifier: String, forceRefresh: Boolean): ArchiveMediaDetails {
        val cleanId = identifier.trim()
        if (cleanId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true)) {
            return buildUploaderDetails(cleanId)
        }
        if (cleanId.startsWith("@")) {
            fetchAccountProfileDetails(cleanId)?.let { return it }
        }

        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            readFreshCachedDetails(cleanId, now)?.let { return it }
        }

        val networkResponse = service.getItemMetadata(cleanId)
        cacheMetadataIfWithinLimit(cleanId, networkResponse, now)
        return networkResponse.toDomainDetails(cleanId)
    }

    private fun buildUploaderDetails(cleanId: String): ArchiveMediaDetails {
        val rawUploader = cleanId.substring(ArchiveMediaDetails.UPLOADER_PREFIX.length).trim()
        val displayName = ArchiveMediaDetails.formatUploaderDisplayName(rawUploader) ?: rawUploader
        val pt = isPortugueseLocale()
        return ArchiveMediaDetails(
            identifier = cleanId,
            title = if (pt) "Uploads de $displayName" else "Uploads by $displayName",
            year = null,
            creator = displayName,
            uploader = rawUploader,
            runtimeFormatted = null,
            cleanSynopsis = if (pt) {
                "Acervo público enviado por $displayName no Internet Archive."
            } else {
                "Public archive uploaded by $displayName on the Internet Archive."
            },
            collections = listOf("users"),
            thumbnailUrl = "",
            mediaKind = MediaKind.COLLECTION,
            files = emptyList()
        )
    }

    private suspend fun fetchAccountProfileDetails(cleanId: String): ArchiveMediaDetails? {
        val account = runCatching {
            service.getAccountDetails(pageTarget = cleanId, hitsPerPage = 1, page = 1)
        }.getOrNull() ?: return null
        val extra = account.response?.body?.accountExtraInfo ?: return null
        val screenname = extra.accountDetails?.screenname?.trim()?.takeIf { it.isNotEmpty() }
        val accountDesc = extra.userItemMetadata?.description?.firstTextOrNull()
        if (screenname == null && accountDesc == null) return null

        return ArchiveMediaDetails(
            identifier = cleanId,
            title = screenname ?: cleanId,
            year = extra.accountDetails?.userSince?.take(4),
            creator = cleanId,
            runtimeFormatted = null,
            cleanSynopsis = ArchiveMetadataSanitizer.cleanDescription(accountDesc),
            collections = listOf("users"),
            thumbnailUrl = ArchiveMetadataSanitizer.buildThumbnailUrl(cleanId),
            mediaKind = MediaKind.COLLECTION,
            files = emptyList()
        )
    }

    private suspend fun readFreshCachedDetails(cleanId: String, now: Long): ArchiveMediaDetails? {
        val cached = metadataCacheDao.getById(cleanId) ?: return null
        if ((now - cached.cachedAtEpochMs) >= CACHE_TTL_MS) return null
        val decoded = runCatching {
            json.decodeFromString<ItemMetadataResponseDto>(cached.payloadJson)
        }.getOrNull() ?: return null
        return decoded.toDomainDetails(cleanId)
    }

    private suspend fun cacheMetadataIfWithinLimit(
        cleanId: String,
        response: ItemMetadataResponseDto,
        now: Long
    ) {
        runCatching {
            val encoded = json.encodeToString(response)
            if (encoded.length <= MAX_CACHE_JSON_CHARS) {
                metadataCacheDao.upsert(
                    MetadataCacheEntity(
                        identifier = cleanId,
                        payloadJson = encoded,
                        cachedAtEpochMs = now
                    )
                )
            }
        }
    }

    private suspend fun fetchSimilarItems(
        identifier: String,
        fallbackCollection: String?
    ): List<ArchiveMediaSummary> {
        val cleanId = identifier.trim()
        val related = runCatching { relatedItemsService.getRelatedItems(cleanId) }.getOrNull()
        val relatedSummaries = related?.hits?.hits.orEmpty()
            .filter { it.id.isNotBlank() && it.id != cleanId }
            .map { hit ->
                val src = hit.source
                val kind = MediaKind.fromArchiveMediaType(src.mediatype)
                val col = src.collection.firstOrNull { !it.equals("movies", ignoreCase = true) }
                    ?: fallbackCollection
                    ?: "SIMILAR"
                ArchiveMediaSummary(
                    identifier = hit.id,
                    title = src.title?.trim()?.takeIf { it.isNotEmpty() } ?: hit.id,
                    year = ArchiveMetadataSanitizer.cleanYear(src.year),
                    cleanSynopsis = ArchiveMetadataSanitizer.cleanDescription(src.description),
                    primaryCollection = ArchiveMetadataSanitizer.humanizeCollectionLabel(col),
                    thumbnailUrl = ArchiveMetadataSanitizer.buildThumbnailUrl(hit.id),
                    isFromRss = false,
                    mediaKind = kind
                )
            }
            .filter { it.mediaKind != MediaKind.COLLECTION }

        if (relatedSummaries.isNotEmpty()) {
            return relatedSummaries.take(16)
        }
        if (fallbackCollection.isNullOrBlank()) return emptyList()

        val colQuery = "collection:(${fallbackCollection.trim()}) AND mediatype:(movies OR audio OR etree)"
        val fallbackResponse = service.searchMovies(query = colQuery, rows = 15, page = 1)
        return fallbackResponse.response.docs
            .filter { it.identifier.isNotBlank() && it.identifier != cleanId }
            .map { it.toSummary(ArchiveMetadataSanitizer.humanizeCollectionLabel(fallbackCollection)) }
    }

    private suspend fun fetchUserPublicFavorites(
        profileId: String,
        page: Int,
        rows: Int
    ): List<ArchiveMediaSummary> {
        val cleanId = profileId.trim()
        if (cleanId.isEmpty()) return emptyList()

        if (cleanId.startsWith("@")) {
            fetchAccountApiFavorites(cleanId, page, rows)?.let { return it }
        }

        val normalizedUser = resolveNormalizedFavoriteUser(cleanId)
        if (normalizedUser.isEmpty()) return emptyList()

        val response = service.searchMovies(
            query = "collection:(fav-$normalizedUser) AND mediatype:(movies OR audio OR etree)",
            rows = rows,
            page = page
        )
        val favFallback = if (isPortugueseLocale()) "FAVORITOS PÚBLICOS" else "PUBLIC FAVORITES"
        return response.response.docs
            .filter { it.identifier.isNotBlank() }
            .map { it.toSummary(fallbackCollection = favFallback) }
    }

    private suspend fun fetchAccountApiFavorites(
        cleanId: String,
        page: Int,
        rows: Int
    ): List<ArchiveMediaSummary>? {
        val accountResponse = runCatching {
            service.getAccountDetails(pageTarget = cleanId, hitsPerPage = rows, page = page)
        }.getOrNull()
        val hits = accountResponse?.response?.body?.pageElements?.favorites?.hits?.hits.orEmpty()
        val favFallback = if (isPortugueseLocale()) "FAVORITOS PÚBLICOS" else "PUBLIC FAVORITES"
        val mapped = hits
            .mapNotNull { it.toSummary(fallbackCollection = favFallback) }
            .filter { it.mediaKind != MediaKind.COLLECTION }
        return if (mapped.isNotEmpty() || page > 1) mapped else null
    }

    private fun resolveNormalizedFavoriteUser(cleanId: String): String {
        val rawHandle = if (cleanId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true)) {
            ArchiveMediaDetails.formatUploaderDisplayName(cleanId)
        } else {
            cleanId
        }
        return ArchiveMetadataSanitizer.normalizeUsername(rawHandle.orEmpty())
            .replace(Regex("[^a-zA-Z0-9._-]"), "")
    }

    private fun resolveEffectiveYearRange(filters: MediaFilterCriteria, fallback: YearRange?): YearRange =
        if (filters.yearRange.isActive) filters.yearRange else (fallback ?: YearRange())

    private fun buildScopeClause(cleanColId: String): String {
        if (cleanColId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true)) {
            val rawUploader = cleanColId.substring(ArchiveMediaDetails.UPLOADER_PREFIX.length)
                .trim()
                .replace("\"", "")
            return "uploader:(\"$rawUploader\")"
        }
        return "collection:($cleanColId)"
    }

    private fun resolveMediaTypeClause(mediaKind: MediaKind?, collectionsOnly: Boolean = false): String {
        if (collectionsOnly) return "mediatype:collection"
        return when (mediaKind) {
            MediaKind.VIDEO -> "mediatype:movies"
            MediaKind.AUDIO -> "mediatype:(audio OR etree)"
            MediaKind.COLLECTION -> "mediatype:collection"
            null -> "mediatype:(movies OR audio OR etree)"
        }
    }

    private fun MutableList<String>.appendUserTextClause(textFilter: String?) {
        val cleanText = textFilter?.let(::sanitizeUserQuery).orEmpty()
        if (cleanText.isNotEmpty()) {
            add("($cleanText)")
        }
    }

    private data class AccountUploadFilter(
        val mediaKind: MediaKind?,
        val yearRange: YearRange,
        val text: String,
        val subject: String,
        val creator: String
    )

    private fun SearchDocDto.toSummary(fallbackCollection: String): ArchiveMediaSummary {
        val cleanId = identifier.trim()
        val parsedSubjects = subject
            .flatMap { it.split(';', ',') }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val parsedCreators = creator
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val parsedCollections = collection
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        return ArchiveMediaSummary(
            identifier = cleanId,
            title = title?.trim()?.takeIf { it.isNotEmpty() } ?: cleanId,
            year = ArchiveMetadataSanitizer.cleanYear(year),
            cleanSynopsis = ArchiveMetadataSanitizer.cleanDescription(description),
            primaryCollection = fallbackCollection,
            thumbnailUrl = ArchiveMetadataSanitizer.buildThumbnailUrl(cleanId),
            isFromRss = false,
            mediaKind = MediaKind.fromArchiveMediaType(mediatype),
            collections = parsedCollections,
            subjects = parsedSubjects,
            creators = parsedCreators
        )
    }

    private fun ItemMetadataResponseDto.toDomainDetails(requestedId: String): ArchiveMediaDetails {
        val meta = metadata
        val resolvedId = meta?.identifier?.trim()?.takeIf { it.isNotEmpty() } ?: requestedId
        val mappedFiles = files
            .filter { it.name.isNotBlank() }
            .map { dto ->
                ArchiveFileEntry(
                    name = dto.name,
                    source = dto.source,
                    format = dto.format,
                    title = dto.title,
                    track = dto.track,
                    width = dto.width?.toDoubleOrNull()?.toInt(),
                    height = dto.height?.toDoubleOrNull()?.toInt(),
                    durationSeconds = ArchiveMetadataSanitizer.parseDurationSeconds(dto.length),
                    sizeBytes = dto.size?.toLongOrNull()
                )
            }

        val headerDuration = ArchiveMetadataSanitizer.parseDurationSeconds(meta?.runtime)
        val longestFileDuration = mappedFiles.mapNotNull { it.durationSeconds }.maxOrNull()
        val formattedRuntime = ArchiveMetadataSanitizer.formatDurationSeconds(headerDuration ?: longestFileDuration)

        return ArchiveMediaDetails(
            identifier = resolvedId,
            title = meta?.title?.trim()?.takeIf { it.isNotEmpty() } ?: resolvedId,
            year = ArchiveMetadataSanitizer.cleanYear(meta?.year ?: meta?.date),
            creator = (meta?.director ?: meta?.creator)?.trim()?.takeIf { it.isNotEmpty() },
            uploader = meta?.uploader?.trim()?.takeIf { it.isNotEmpty() },
            runtimeFormatted = formattedRuntime,
            cleanSynopsis = ArchiveMetadataSanitizer.cleanDescription(meta?.description),
            collections = meta?.collection.orEmpty(),
            thumbnailUrl = ArchiveMetadataSanitizer.buildThumbnailUrl(resolvedId),
            mediaKind = MediaKind.fromArchiveMediaType(meta?.mediatype),
            files = mappedFiles
        )
    }

    private fun sanitizeUserQuery(raw: String): String {
        return raw.trim()
            .replace(Regex("[()\\[\\]{}\"^~?:\\\\]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun AccountHitDto.toSummary(fallbackCollection: String): ArchiveMediaSummary? {
        val f = fields ?: return null
        val cleanId = f.identifier.trim()
        if (cleanId.isEmpty()) return null
        val titleText = f.title?.firstTextOrNull()?.trim()?.takeIf { it.isNotEmpty() } ?: cleanId
        val yearText = ArchiveMetadataSanitizer.cleanYear(f.year?.firstTextOrNull() ?: f.date)
        val descText = ArchiveMetadataSanitizer.cleanDescription(f.description?.firstTextOrNull())
        return ArchiveMediaSummary(
            identifier = cleanId,
            title = titleText,
            year = yearText,
            cleanSynopsis = descText,
            primaryCollection = fallbackCollection,
            thumbnailUrl = ArchiveMetadataSanitizer.buildThumbnailUrl(cleanId),
            isFromRss = false,
            mediaKind = MediaKind.fromArchiveMediaType(f.mediatype)
        )
    }

    private fun JsonElement.firstTextOrNull(): String? = when (this) {
        is JsonPrimitive -> contentOrNull
        is JsonArray -> firstNotNullOfOrNull { (it as? JsonPrimitive)?.contentOrNull }
        else -> null
    }

    private companion object {
        const val CACHE_TTL_MS = 24L * 60L * 60L * 1000L
        const val MAX_CACHE_JSON_CHARS = 1_000_000
        const val PLAYABLE_OR_COLLECTION_MEDIATYPES = "mediatype:(movies OR audio OR etree OR collection)"
        val SAFE_IDENTIFIER = Regex("^[A-Za-z0-9._-]{1,200}$")
    }
}
