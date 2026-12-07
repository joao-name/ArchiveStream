package com.archivestream.tv.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class AccountDetailsResponseDto(
    val response: AccountResponseContainerDto? = null
)

@Serializable
data class AccountResponseContainerDto(
    val body: AccountBodyDto? = null
)

@Serializable
data class AccountBodyDto(
    @SerialName("page_elements") val pageElements: AccountPageElementsDto? = null,
    @SerialName("account_extra_info") val accountExtraInfo: AccountExtraInfoDto? = null
)

@Serializable
data class AccountExtraInfoDto(
    @SerialName("account_details") val accountDetails: AccountIdentityDto? = null,
    @SerialName("user_item_metadata") val userItemMetadata: AccountUserItemMetadataDto? = null
)

@Serializable
data class AccountIdentityDto(
    val screenname: String? = null,
    @SerialName("user_item_identifier") val userItemIdentifier: String? = null,
    @SerialName("user_since") val userSince: String? = null
)

@Serializable
data class AccountUserItemMetadataDto(
    val title: String? = null,
    val description: JsonElement? = null
)

@Serializable
data class AccountPageElementsDto(
    val uploads: AccountTabElementDto? = null,
    val collections: AccountTabElementDto? = null,
    val favorites: AccountTabElementDto? = null
)

@Serializable
data class AccountTabElementDto(
    val hits: AccountHitsContainerDto? = null
)

@Serializable
data class AccountHitsContainerDto(
    val total: Int? = null,
    val hits: List<AccountHitDto> = emptyList()
)

@Serializable
data class AccountHitDto(
    val fields: AccountHitFieldsDto? = null
)

@Serializable
data class AccountHitFieldsDto(
    val identifier: String = "",
    val title: JsonElement? = null,
    val description: JsonElement? = null,
    val year: JsonElement? = null,
    val date: String? = null,
    val mediatype: String? = null,
    val collection: JsonElement? = null,
    val downloads: Long? = null
)
