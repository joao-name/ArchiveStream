package com.archivestream.tv.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Response of `https://archive.org/services/users/@{username}/lists`.
 *
 * Success: `{ "success": true, "value": [ ...lists ] }`. Failure: `{ "success": false, "value": "<message>" }`,
 * so [value] stays raw JSON and is decoded into [UserListDto]s only when [success] is true.
 */
@Serializable
data class UserListsResponseDto(
    val success: Boolean = false,
    val value: JsonElement? = null
)

@Serializable
data class UserListDto(
    val id: Long? = null,
    @SerialName("list_name") val listName: String? = null,
    val description: String? = null,
    @SerialName("is_private") val isPrivate: Boolean? = null,
    @SerialName("date_updated") val dateUpdated: String? = null,
    val members: List<UserListMemberDto> = emptyList()
)

@Serializable
data class UserListMemberDto(
    val identifier: String? = null,
    @SerialName("member_id") val memberId: Long? = null,
    @SerialName("date_added") val dateAdded: String? = null
)
