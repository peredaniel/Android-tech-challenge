package com.prietomartinez.techchallenge.service

import com.prietomartinez.techchallenge.service.model.SearchResponse
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * [SearchService] on top of Retrofit. It turns Retrofit's errors into [SearchServiceException]s.
 * Network errors ([java.io.IOException]) and cancellation pass through untouched, and cancelling the
 * calling coroutine cancels the HTTP request.
 */
class DefaultSearchService @Inject constructor(private val api: SearchApi) : SearchService {
    override suspend fun search(
        term: String,
        media: String,
        entity: String,
        attribute: String,
        limit: Int,
    ): SearchResponse = try {
        // Retrofit encodes the term itself (spaces become %20), so it is passed as it is. The iOS app
        // replaces spaces with "+" by hand, which Retrofit would send as a literal "+" (%2B).
        api.search(term = term, media = media, entity = entity, attribute = attribute, limit = limit)
    } catch (exception: HttpException) {
        throw SearchServiceException.UnexpectedStatusCode(exception.code())
    } catch (exception: SerializationException) {
        throw SearchServiceException.ParsingError(exception)
    }
}
