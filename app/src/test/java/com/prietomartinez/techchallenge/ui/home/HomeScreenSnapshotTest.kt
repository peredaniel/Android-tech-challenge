package com.prietomartinez.techchallenge.ui.home

import com.prietomartinez.techchallenge.repository.DefaultSearchRepository
import com.prietomartinez.techchallenge.testing.FakeSearchService
import com.prietomartinez.techchallenge.testing.SnapshotTest
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Ports the iOS `HomeViewTests`: the results come from the repository over [FakeSearchService], which serves
 * the iOS fixtures, sorted by name as [HomeViewModel] sorts them.
 */
class HomeScreenSnapshotTest : SnapshotTest() {
    private fun stateSearchingFor(term: String): HomeUiState {
        val artists = runBlocking { DefaultSearchRepository(FakeSearchService()).searchMusicVideosByArtist(term) }
        val content = if (artists.isEmpty()) {
            HomeContent.NoMatches(term)
        } else {
            HomeContent.Results(
                artists.sortedBy {
                    it.name
                },
            )
        }
        return HomeUiState(searchTerm = term, content = content)
    }

    private fun assertHomeSnapshot(state: HomeUiState = HomeUiState()) = assertScreenSnapshot {
        HomeScreen(
            state = state,
            onSearchTermChange = {},
            onSearchScopeChange = {},
            onErrorDismissed = {},
            onTrackClick = {},
        )
    }

    @Test
    fun initialState() = assertHomeSnapshot()

    @Test
    fun searchByArtistMultipleResults() = assertHomeSnapshot(stateSearchingFor("Jackson"))

    @Test
    @Config(qualifiers = "+night")
    fun searchByArtistMultipleResultsDarkMode() = assertHomeSnapshot(stateSearchingFor("Jackson"))

    @Test
    fun searchByArtistSingleResult() = assertHomeSnapshot(stateSearchingFor("Beatles"))

    @Test
    fun searchWithoutResults() = assertHomeSnapshot(stateSearchingFor("EmptyResponse"))
}
