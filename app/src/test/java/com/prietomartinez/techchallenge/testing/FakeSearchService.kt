package com.prietomartinez.techchallenge.testing

import com.prietomartinez.techchallenge.di.NetworkModule
import com.prietomartinez.techchallenge.service.SearchService
import com.prietomartinez.techchallenge.service.SearchServiceException
import com.prietomartinez.techchallenge.service.model.SearchResponse

/**
 * Serves the fixtures named `<term>_<attribute>.json` (`EmptyResponse_<attribute>.json` for an empty
 * term), and fails with [SearchServiceException.ParsingError] when there's none for the term, like the
 * iOS `MockSearchService`. Set [response] to serve a response of your own instead. It records every
 * search in [searches].
 */
class FakeSearchService : SearchService {
    data class Search(val term: String, val media: String, val entity: String, val attribute: String, val limit: Int)

    val searches = mutableListOf<Search>()
    var response: SearchResponse? = null

    override suspend fun search(
        term: String,
        media: String,
        entity: String,
        attribute: String,
        limit: Int,
    ): SearchResponse {
        searches += Search(term, media, entity, attribute, limit)
        response?.let { return it }
        val fixture = "${term.ifEmpty { "EmptyResponse" }}_$attribute"
        val json =
            try {
                Fixtures.read(fixture)
            } catch (exception: IllegalStateException) {
                throw SearchServiceException.ParsingError(exception)
            }
        return NetworkModule.provideJson().decodeFromString(json)
    }
}
