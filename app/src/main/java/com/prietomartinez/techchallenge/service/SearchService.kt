package com.prietomartinez.techchallenge.service

import com.prietomartinez.techchallenge.service.model.SearchResponse

/** Searches the iTunes Search API. */
interface SearchService {
    /**
     * Searches for [term] and returns the decoded response.
     *
     * @throws SearchServiceException when the server answers with an unexpected status code or a body
     *   that can't be decoded.
     * @throws java.io.IOException on network errors, which are passed through as they are.
     */
    suspend fun search(term: String, media: String, entity: String, attribute: String, limit: Int): SearchResponse
}
