package com.prietomartinez.techchallenge.service.model

import kotlinx.serialization.Serializable

/** The response of the iTunes Search API, with the fields the app uses. Other keys are ignored. */
@Serializable
data class SearchResponse(val resultCount: Int, val results: List<Result>) {
    @Serializable
    data class Result(
        val artistId: Long,
        val artistName: String,
        val artworkUrl100: String,
        val country: String,
        val previewUrl: String? = null,
        val primaryGenreName: String,
        /** ISO 8601, e.g. `2013-03-29T07:00:00Z`. The mappers parse it. */
        val releaseDate: String,
        val trackId: Long,
        val trackName: String,
    )
}
