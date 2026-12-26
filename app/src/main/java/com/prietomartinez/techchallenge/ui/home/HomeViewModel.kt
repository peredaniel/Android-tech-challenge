package com.prietomartinez.techchallenge.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The home screen's state. Typing searches [SEARCH_DELAY] after the last keystroke, changing the scope
 * searches at once, and each new search cancels the one in flight, including its HTTP request.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: SearchRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** The search in flight, if any, including its delay. */
    private var searchJob: Job? = null

    fun onSearchTermChange(term: String) {
        if (term == _uiState.value.searchTerm) return
        _uiState.update { it.copy(searchTerm = term) }
        scheduleSearch(after = SEARCH_DELAY)
    }

    fun onSearchScopeChange(scope: SearchScope) {
        if (scope == _uiState.value.searchScope) return
        _uiState.update { it.copy(searchScope = scope) }
        scheduleSearch(after = Duration.ZERO)
    }

    fun onErrorDismissed() {
        _uiState.update { it.copy(isShowingError = false) }
    }

    /** Cancels any pending search and starts a new one after [after], so that typing quickly only searches for the last term. */
    private fun scheduleSearch(after: Duration) {
        searchJob?.cancel()
        searchJob =
            viewModelScope.launch {
                delay(after)
                search()
            }
    }

    private suspend fun search() {
        val (term, scope) = _uiState.value.let { it.searchTerm to it.searchScope }
        if (term.isEmpty()) {
            _uiState.update { it.copy(content = HomeContent.Welcome, isLoading = false) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        try {
            val artists = search(term, scope).sortedBy { it.name }
            val content = if (artists.isEmpty()) HomeContent.NoMatches(term) else HomeContent.Results(artists)
            _uiState.update { it.copy(content = content, isLoading = false) }
        } catch (exception: CancellationException) {
            // A newer search replaced this one: that isn't an error to show, and the new search updates the state.
            throw exception
        } catch (exception: Exception) {
            Log.w(TAG, "The search failed", exception)
            // The previous results stay on screen.
            _uiState.update { it.copy(isShowingError = true, isLoading = false) }
        }
    }

    private suspend fun search(term: String, scope: SearchScope): List<Artist> = when (scope) {
        SearchScope.ARTIST -> repository.searchMusicVideosByArtist(term)
        SearchScope.SONG -> repository.searchMusicVideosBySong(term)
        SearchScope.ALBUM -> repository.searchMusicVideosByAlbum(term)
    }

    companion object {
        /** How long typing waits after the last keystroke before searching. */
        val SEARCH_DELAY = 500.milliseconds
        private const val TAG = "HomeViewModel"
    }
}
