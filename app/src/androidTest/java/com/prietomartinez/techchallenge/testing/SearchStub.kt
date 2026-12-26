package com.prietomartinez.techchallenge.testing

/**
 * A search response for the mock server, like the iOS `HttpStubInfo`: the server serves the response at [route]
 * in `SearchResponses.json` (the iOS file) to searches for [term] with [attribute].
 *
 * The iOS server matches its stubs on the path only, so each stub answers every search. These match the decoded
 * `term` and `attribute` query parameters, so they also check that the app searches the selected scope.
 */
data class SearchStub(val attribute: String, val term: String, val route: String, val statusCode: Int = 200) {
    /** The iOS `SearchStub`, by scope. */
    object Artist {
        private const val ATTRIBUTE = "artistTerm"
        val beatles = results(ATTRIBUTE, "Beatles")
        val jackson = results(ATTRIBUTE, "Jackson")

        fun emptyResponse(term: String) = emptyResponse(ATTRIBUTE, term)

        fun error(term: String) = error(ATTRIBUTE, term)
    }

    object Song {
        private const val ATTRIBUTE = "songTerm"
        val jackson = results(ATTRIBUTE, "Jackson")
        val ladyMadonna = results(ATTRIBUTE, "Lady Madonna")

        fun emptyResponse(term: String) = emptyResponse(ATTRIBUTE, term)

        fun error(term: String) = error(ATTRIBUTE, term)
    }

    object Album {
        private const val ATTRIBUTE = "albumTerm"
        val jackson = results(ATTRIBUTE, "Jackson")
        val rebirth = results(ATTRIBUTE, "Rebirth")

        fun emptyResponse(term: String) = emptyResponse(ATTRIBUTE, term)

        fun error(term: String) = error(ATTRIBUTE, term)
    }

    private companion object {
        fun results(attribute: String, term: String) = SearchStub(attribute, term, route = "$attribute/$term")

        fun emptyResponse(attribute: String, term: String) = SearchStub(attribute, term, route = "emptyResponse")

        fun error(attribute: String, term: String) =
            SearchStub(attribute, term, route = "errorResponse", statusCode = 400)
    }
}
