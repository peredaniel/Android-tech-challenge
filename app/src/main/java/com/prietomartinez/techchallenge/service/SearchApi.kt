package com.prietomartinez.techchallenge.service

import com.prietomartinez.techchallenge.service.model.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** The iTunes Search API, implemented by Retrofit. Use it through [SearchService]. */
interface SearchApi {
    @GET("search")
    suspend fun search(
        @Query("term") term: String,
        @Query("media") media: String,
        @Query("entity") entity: String,
        @Query("attribute") attribute: String,
        @Query("limit") limit: Int,
    ): SearchResponse
}
