package com.archivestream.tv.data.repository

import com.archivestream.tv.data.remote.dto.UserListsResponseDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class UserListsRepositoryImplTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `maps public lists keeping member order and dropping private empty and duplicate entries`() {
        val raw = """
            {"success":true,"value":[
              {"id":1,"list_name":"Westerns","description":null,"is_private":false,
               "date_created":"2025-01-02T00:00:00Z","date_updated":"2025-01-02T00:00:00Z",
               "members":[
                 {"identifier":"rio_bravo","member_id":1,"date_added":"2025-01-02T00:00:00Z"},
                 {"identifier":"stagecoach","member_id":2,"date_added":"2025-01-02T00:00:00Z"},
                 {"identifier":"rio_bravo","member_id":3,"date_added":"2025-01-02T00:00:00Z"},
                 {"search_term":"westerns 1950","member_id":4,"date_added":"2025-01-02T00:00:00Z"}
               ]},
              {"id":2,"list_name":"Secret","is_private":true,"members":[{"identifier":"x","member_id":1}]},
              {"id":3,"list_name":"Empty","is_private":null,"members":[]},
              {"id":4,"list_name":"  ","members":[{"identifier":"noir_1","member_id":1}]}
            ]}
        """.trimIndent()
        val response = json.decodeFromString(UserListsResponseDto.serializer(), raw)

        val lists = UserListsRepositoryImpl.mapUserListsResponse(response, "blueoracle", json)

        assertEquals(listOf(1L, 4L), lists.map { it.id })
        assertEquals("Westerns", lists[0].name)
        assertEquals(listOf("rio_bravo", "stagecoach"), lists[0].identifiers)
        assertEquals("ialist_1", lists[0].homeRailKey)
        assertEquals("List 4", lists[1].name)
    }

    @Test
    fun `failure answer from archive org is an error`() {
        val raw = """{"success":false,"error":"Forbidden","value":"provided user does not exists or not authorized to execute request."}"""
        val response = json.decodeFromString(UserListsResponseDto.serializer(), raw)

        assertThrows(IllegalStateException::class.java) {
            UserListsRepositoryImpl.mapUserListsResponse(response, "nobody", json)
        }
    }

    @Test
    fun `normalizes usernames typed with an at sign and rejects unsafe ones`() {
        assertEquals("blueoracle", UserListsRepositoryImpl.normalizeUsername(" @blueoracle "))
        assertTrue(UserListsRepositoryImpl.normalizeUsername("bad/name").isEmpty())
    }
}
