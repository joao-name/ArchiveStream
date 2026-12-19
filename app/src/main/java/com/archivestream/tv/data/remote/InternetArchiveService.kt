package com.archivestream.tv.data.remote

import com.archivestream.tv.data.remote.dto.AccountDetailsResponseDto
import com.archivestream.tv.data.remote.dto.AdvancedSearchResponseDto
import com.archivestream.tv.data.remote.dto.ItemMetadataResponseDto
import com.archivestream.tv.data.remote.dto.RelatedItemsResponseDto
import com.archivestream.tv.data.remote.dto.UserListsResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface InternetArchiveService {

    @GET("advancedsearch.php")
    suspend fun searchMovies(
        @Query("q") query: String,
        @Query("fl[]") fields: List<String> = DEFAULT_SEARCH_FIELDS,
        @Query("sort[]") sort: List<String> = DEFAULT_SORT,
        @Query("rows") rows: Int = 20,
        @Query("page") page: Int = 1,
        @Query("output") output: String = "json"
    ): AdvancedSearchResponseDto

    @GET("metadata/{identifier}")
    suspend fun getItemMetadata(
        @Path("identifier") identifier: String
    ): ItemMetadataResponseDto

    @GET("services/search/beta/page_production/")
    suspend fun getAccountDetails(
        @Query("page_type") pageType: String = "account_details",
        @Query("page_target") pageTarget: String,
        @Query("hits_per_page") hitsPerPage: Int = 24,
        @Query("page") page: Int = 1
    ): AccountDetailsResponseDto

    /** Public lists of an archive.org account (the "Lists" tab of `archive.org/details/@username`). */
    @GET("services/users/@{username}/lists")
    suspend fun getUserLists(
        @Path("username") username: String
    ): UserListsResponseDto

    companion object {
        const val BASE_URL = "https://archive.org/"

        val DEFAULT_SEARCH_FIELDS = listOf(
            "identifier",
            "title",
            "year",
            "mediatype",
            "description",
            "collection",
            "subject",
            "creator",
            "downloads"
        )

        val DEFAULT_SORT = listOf("downloads desc")
    }
}

interface RelatedItemsService {

    @GET("mds/v1/get_related/all/{identifier}")
    suspend fun getRelatedItems(
        @Path("identifier") identifier: String
    ): RelatedItemsResponseDto

    companion object {
        const val BASE_URL = "https://be-api.us.archive.org/"
    }
}
