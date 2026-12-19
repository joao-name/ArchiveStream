package com.archivestream.tv.testing

import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.ArchiveUserList
import com.archivestream.tv.domain.repository.UserListsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** In-memory [UserListsRepository]: lists come from [lists], items are built from their identifiers. */
class FakeUserListsRepository(
    private val lists: List<ArchiveUserList> = emptyList(),
    private val failLists: Boolean = false
) : UserListsRepository {

    private val _cachedLists = MutableStateFlow<List<ArchiveUserList>>(emptyList())
    override val cachedLists: StateFlow<List<ArchiveUserList>> = _cachedLists

    val requestedPages = mutableListOf<Pair<Long, Int>>()

    override suspend fun fetchPublicLists(username: String): Result<List<ArchiveUserList>> {
        if (failLists) return Result.failure(IllegalStateException("offline"))
        val result = if (username.isBlank()) emptyList() else lists
        _cachedLists.value = result
        return Result.success(result)
    }

    override suspend fun getListItems(
        list: ArchiveUserList,
        page: Int,
        rows: Int
    ): Result<List<ArchiveMediaSummary>> {
        requestedPages += list.id to page
        val items = list.identifiers.drop((page - 1) * rows).take(rows).map { id ->
            ArchiveMediaSummary(
                identifier = id,
                title = "Title $id",
                year = null,
                cleanSynopsis = "",
                primaryCollection = list.name,
                thumbnailUrl = "https://archive.org/services/img/$id"
            )
        }
        return Result.success(items)
    }
}
