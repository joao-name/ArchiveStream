package com.archivestream.tv.data.remote.dto

import com.archivestream.tv.data.remote.serializer.FlexibleStringListSerializer
import com.archivestream.tv.data.remote.serializer.FlexibleStringSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdvancedSearchResponseDto(
    @SerialName("response")
    val response: SearchBodyDto = SearchBodyDto()
)

@Serializable
data class SearchBodyDto(
    @SerialName("numFound")
    val numFound: Int = 0,
    @SerialName("start")
    val start: Int = 0,
    @SerialName("docs")
    val docs: List<SearchDocDto> = emptyList()
)

@Serializable
data class SearchDocDto(
    @SerialName("identifier")
    val identifier: String = "",
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("title")
    val title: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("year")
    val year: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("mediatype")
    val mediatype: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("description")
    val description: String? = null,
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("collection")
    val collection: List<String> = emptyList(),
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("subject")
    val subject: List<String> = emptyList(),
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("creator")
    val creator: List<String> = emptyList()
)

@Serializable
data class ItemMetadataResponseDto(
    @SerialName("metadata")
    val metadata: ItemMetadataHeaderDto? = null,
    @SerialName("files")
    val files: List<ItemFileDto> = emptyList()
)

@Serializable
data class ItemMetadataHeaderDto(
    @SerialName("identifier")
    val identifier: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("mediatype")
    val mediatype: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("title")
    val title: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("year")
    val year: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("date")
    val date: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("creator")
    val creator: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("director")
    val director: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("uploader")
    val uploader: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("runtime")
    val runtime: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("description")
    val description: String? = null,
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("collection")
    val collection: List<String> = emptyList()
)

@Serializable
data class ItemFileDto(
    @SerialName("name")
    val name: String = "",
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("source")
    val source: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("format")
    val format: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("title")
    val title: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("track")
    val track: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("width")
    val width: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("height")
    val height: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("length")
    val length: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("size")
    val size: String? = null
)

@Serializable
data class RelatedItemsResponseDto(
    @SerialName("hits")
    val hits: RelatedHitsContainerDto = RelatedHitsContainerDto()
)

@Serializable
data class RelatedHitsContainerDto(
    @SerialName("hits")
    val hits: List<RelatedHitDto> = emptyList()
)

@Serializable
data class RelatedHitDto(
    @SerialName("_id")
    val id: String = "",
    @SerialName("_source")
    val source: RelatedSourceDto = RelatedSourceDto()
)

@Serializable
data class RelatedSourceDto(
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("title")
    val title: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("mediatype")
    val mediatype: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("year")
    val year: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    @SerialName("description")
    val description: String? = null,
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("collection")
    val collection: List<String> = emptyList(),
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("subject")
    val subject: List<String> = emptyList(),
    @Serializable(with = FlexibleStringListSerializer::class)
    @SerialName("creator")
    val creator: List<String> = emptyList()
)
