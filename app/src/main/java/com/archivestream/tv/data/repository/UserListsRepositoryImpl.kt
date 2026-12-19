package com.archivestream.tv.data.repository

import com.archivestream.tv.data.remote.InternetArchiveService
import com.archivestream.tv.data.remote.dto.UserListDto
import com.archivestream.tv.data.remote.dto.UserListsResponseDto
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.ArchiveUserList
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.UserListsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Singleton
class UserListsRepositoryImpl @Inject constructor(
    private val service: InternetArchiveService,
    private val catalogRepository: CatalogRepository,
    private val json: Json
) : UserListsRepository {

    private val _cachedLists = MutableStateFlow<List<ArchiveUserList>>(emptyList())
    override val cachedLists: StateFlow<List<ArchiveUserList>> = _cachedLists.asStateFlow()

    override suspend fun fetchPublicLists(username: String): Result<List<ArchiveUserList>> {
        val cleanUser = normalizeUsername(username)
        if (cleanUser.isEmpty()) {
            _cachedLists.value = emptyList()
            return Result.success(emptyList())
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                mapUserListsResponse(service.getUserLists(cleanUser), cleanUser, json)
            }
        }.onSuccess { _cachedLists.value = it }
    }

    override suspend fun getListItems(
        list: ArchiveUserList,
        page: Int,
        rows: Int
    ): Result<List<ArchiveMediaSummary>> {
        val pageIds = list.identifiers.drop((page - 1).coerceAtLeast(0) * rows).take(rows)
        if (pageIds.isEmpty()) return Result.success(emptyList())
        return catalogRepository.getItemsByIdentifiers(pageIds, displayLabel = list.name)
    }

    companion object {
        private val USERNAME_ALLOWED = Regex("^[A-Za-z0-9._-]{1,64}$")

        fun normalizeUsername(raw: String): String {
            val clean = raw.trim().removePrefix("@").trim()
            return if (USERNAME_ALLOWED.matches(clean)) clean else ""
        }

        /** Maps the archive.org answer to public, non-empty lists. A failure answer throws. */
        internal fun mapUserListsResponse(
            response: UserListsResponseDto,
            username: String,
            json: Json
        ): List<ArchiveUserList> {
            val raw = response.value
            check(response.success && raw != null) { "archive.org refused the lists of @$username" }
            return json.decodeFromJsonElement(ListSerializer(UserListDto.serializer()), raw)
                .mapNotNull { it.toDomain(username) }
        }

        private fun UserListDto.toDomain(username: String): ArchiveUserList? {
            val listId = id ?: return null
            if (isPrivate == true) return null
            val ids = members
                .mapNotNull { it.identifier?.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            if (ids.isEmpty()) return null
            return ArchiveUserList(
                id = listId,
                username = username,
                name = listName?.trim()?.takeIf { it.isNotEmpty() } ?: "List $listId",
                description = description?.trim().orEmpty(),
                identifiers = ids
            )
        }
    }
}
