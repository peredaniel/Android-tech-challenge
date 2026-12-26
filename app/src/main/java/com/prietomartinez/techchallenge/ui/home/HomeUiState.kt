package com.prietomartinez.techchallenge.ui.home

import com.prietomartinez.techchallenge.model.Artist

/** Everything the home screen shows. */
data class HomeUiState(
    val searchTerm: String = "",
    val searchScope: SearchScope = SearchScope.ARTIST,
    val content: HomeContent = HomeContent.Welcome,
    val isLoading: Boolean = false,
    val isShowingError: Boolean = false,
)

/** What the home screen shows below the search field. */
sealed interface HomeContent {
    /** Nothing has been searched yet, or the term was cleared. */
    data object Welcome : HomeContent

    /** The last search for [term] found nothing. */
    data class NoMatches(val term: String) : HomeContent

    /** The artists found by the last search, sorted by name. */
    data class Results(val artists: List<Artist>) : HomeContent
}
