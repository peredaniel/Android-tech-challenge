package com.prietomartinez.techchallenge.service

/** The errors of [SearchService]. Network errors are not wrapped, and cancellation is never an error. */
sealed class SearchServiceException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** The server answered with a status code outside 2xx. */
    class UnexpectedStatusCode(val statusCode: Int) : SearchServiceException("Unexpected status code: $statusCode")

    /** The body of the response couldn't be decoded. */
    class ParsingError(cause: Throwable) : SearchServiceException("The response couldn't be decoded", cause)
}
