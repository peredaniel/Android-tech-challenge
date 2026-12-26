package com.prietomartinez.techchallenge.ui.home

import com.prietomartinez.techchallenge.testing.FakeSearchRepository
import com.prietomartinez.techchallenge.testing.FakeSearchRepository.Search
import com.prietomartinez.techchallenge.testing.MainDispatcherRule
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

// runCurrent() and advanceTimeBy() are still experimental in kotlinx-coroutines-test.
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSearchRepository()
    private val viewModel = HomeViewModel(repository)
    private val state get() = viewModel.uiState.value

    // Initial state

    @Test
    fun `the initial state shows the welcome message`() {
        assertEquals(HomeContent.Welcome, state.content)
        assertEquals("", state.searchTerm)
        assertEquals(SearchScope.ARTIST, state.searchScope)
        assertFalse(state.isLoading)
        assertFalse(state.isShowingError)
        assertTrue(repository.searches.isEmpty())
    }

    // Search by scope

    @Test
    fun `searches by artist`() = runTest {
        viewModel.onSearchTermChange("Jackson")
        advanceUntilIdle()

        assertEquals(listOf(Search(SearchScope.ARTIST, "Jackson")), repository.searches)
        assertEquals(5, results().size)
        assertFalse(state.isLoading)
    }

    @Test
    fun `searches by song`() = runTest {
        viewModel.onSearchScopeChange(SearchScope.SONG)
        advanceUntilIdle()
        viewModel.onSearchTermChange("Lady Madonna")
        advanceUntilIdle()

        assertEquals(listOf(Search(SearchScope.SONG, "Lady Madonna")), repository.searches)
        assertEquals(1, results().size)
    }

    @Test
    fun `searches by album`() = runTest {
        viewModel.onSearchScopeChange(SearchScope.ALBUM)
        advanceUntilIdle()
        viewModel.onSearchTermChange("Rebirth")
        advanceUntilIdle()

        assertEquals(listOf(Search(SearchScope.ALBUM, "Rebirth")), repository.searches)
        assertEquals(3, results().size)
    }

    @Test
    fun `results are sorted by artist name`() = runTest {
        viewModel.onSearchTermChange("Jackson")
        advanceUntilIdle()

        val names = results().map { it.name }
        assertEquals(listOf("Jackson 1", "Jackson 2", "Jackson 3", "Jackson 4", "Jackson 5"), names)
    }

    // Debounce and cancellation

    @Test
    fun `typing waits half a second after the last keystroke`() = runTest {
        viewModel.onSearchTermChange("Jackson")

        advanceTimeBy(499.milliseconds)
        runCurrent()
        assertTrue(repository.searches.isEmpty())

        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertEquals(listOf(Search(SearchScope.ARTIST, "Jackson")), repository.searches)
    }

    @Test
    fun `typing quickly only searches for the last term`() = runTest {
        viewModel.onSearchTermChange("J")
        advanceTimeBy(100.milliseconds)
        viewModel.onSearchTermChange("Jack")
        advanceTimeBy(100.milliseconds)
        viewModel.onSearchTermChange("Jackson")
        advanceUntilIdle()

        assertEquals(listOf(Search(SearchScope.ARTIST, "Jackson")), repository.searches)
    }

    @Test
    fun `changing the scope searches at once`() = runTest {
        viewModel.onSearchTermChange("Jackson")
        viewModel.onSearchScopeChange(SearchScope.SONG)
        runCurrent()

        assertEquals(listOf(Search(SearchScope.SONG, "Jackson")), repository.searches)
        assertEquals(1, results().size)
    }

    @Test
    fun `a new search cancels the one in flight`() = runTest {
        repository.responseDelay = 1.seconds
        viewModel.onSearchTermChange("Jackson")
        advanceTimeBy(600.milliseconds)
        runCurrent()
        assertTrue(state.isLoading)

        // The new search answers at once, so the first one would finish last and overwrite it if it wasn't cancelled.
        repository.responseDelay = Duration.ZERO
        viewModel.onSearchScopeChange(SearchScope.SONG)
        advanceUntilIdle()

        assertEquals(
            listOf(Search(SearchScope.ARTIST, "Jackson"), Search(SearchScope.SONG, "Jackson")),
            repository.searches,
        )
        // Only the song search's result is shown, and the cancelled one isn't an error.
        assertEquals(1, results().size)
        assertFalse(state.isShowingError)
        assertFalse(state.isLoading)
    }

    @Test
    fun `the loading flag is set while a search runs`() = runTest {
        repository.responseDelay = 1.seconds
        viewModel.onSearchTermChange("Jackson")
        advanceTimeBy(600.milliseconds)
        runCurrent()

        assertTrue(state.isLoading)

        advanceUntilIdle()
        assertFalse(state.isLoading)
    }

    // Empty results and errors

    @Test
    fun `a search without results shows no matches`() = runTest {
        viewModel.onSearchTermChange("nothing")
        advanceUntilIdle()

        assertEquals(HomeContent.NoMatches("nothing"), state.content)
    }

    @Test
    fun `clearing the search term shows the welcome message`() = runTest {
        viewModel.onSearchTermChange("Jackson")
        advanceUntilIdle()
        viewModel.onSearchTermChange("")
        advanceUntilIdle()

        assertEquals(HomeContent.Welcome, state.content)
        // An empty term doesn't reach the repository.
        assertEquals(listOf(Search(SearchScope.ARTIST, "Jackson")), repository.searches)
    }

    @Test
    fun `an error shows the dialog and keeps the previous results`() = runTest {
        viewModel.onSearchTermChange("Jackson")
        advanceUntilIdle()
        viewModel.onSearchTermChange("error")
        advanceUntilIdle()

        assertTrue(state.isShowingError)
        assertFalse(state.isLoading)
        assertEquals(5, results().size)
        assertEquals("error", state.searchTerm)
    }

    @Test
    fun `dismissing the error hides the dialog`() = runTest {
        viewModel.onSearchTermChange("error")
        advanceUntilIdle()

        viewModel.onErrorDismissed()

        assertFalse(state.isShowingError)
    }

    private fun results() = assertIs<HomeContent.Results>(state.content).artists
}
