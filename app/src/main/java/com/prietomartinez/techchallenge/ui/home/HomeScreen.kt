package com.prietomartinez.techchallenge.ui.home

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prietomartinez.techchallenge.R
import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.model.Track
import com.prietomartinez.techchallenge.ui.components.SearchResultRow
import com.prietomartinez.techchallenge.ui.components.SearchResultRowModel
import kotlinx.coroutines.flow.first

/** Test tags of the home screen, like the iOS accessibility identifiers. */
object HomeTestTags {
    const val WELCOME = "welcomeLabel"
    const val NO_MATCHES = "emptyResponseLabel"
    const val SEARCH_FIELD = "searchField"
    const val LOADING = "loadingIndicator"
    const val RESULTS = "resultsList"
}

/** The home screen, connected to its [HomeViewModel]. */
@Composable
fun HomeScreen(
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onSearchTermChange = viewModel::onSearchTermChange,
        onSearchScopeChange = viewModel::onSearchScopeChange,
        onErrorDismissed = viewModel::onErrorDismissed,
        onTrackClick = onTrackClick,
        modifier = modifier,
    )
}

/** The home screen for a given [state]: the search field and scopes above the welcome message, no matches or results. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onSearchTermChange: (String) -> Unit,
    onSearchScopeChange: (SearchScope) -> Unit,
    onErrorDismissed: () -> Unit,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    actions = { if (state.isLoading) LoadingIndicator() },
                )
                SearchField(
                    term = state.searchTerm,
                    onTermChange = onSearchTermChange,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                SearchScopes(
                    selected = state.searchScope,
                    onSelect = onSearchScopeChange,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        },
    ) { padding ->
        val contentModifier =
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                // Centres the messages above the keyboard, and lets the list scroll above it.
                .imePadding()
        when (val content = state.content) {
            HomeContent.Welcome ->
                Message(
                    text = stringResource(R.string.home_welcome),
                    fontSize = 21.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = contentModifier.testTag(HomeTestTags.WELCOME),
                )

            is HomeContent.NoMatches ->
                Message(
                    text = stringResource(R.string.home_no_matches, content.term),
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = contentModifier.testTag(HomeTestTags.NO_MATCHES),
                )

            is HomeContent.Results ->
                Results(artists = content.artists, onTrackClick = onTrackClick, modifier = contentModifier)
        }
    }

    if (state.isShowingError) {
        AlertDialog(
            onDismissRequest = onErrorDismissed,
            title = { Text(stringResource(R.string.search_error_title)) },
            text = { Text(stringResource(R.string.search_error_message)) },
            confirmButton = {
                TextButton(onClick = onErrorDismissed) { Text(stringResource(R.string.search_error_ok)) }
            },
        )
    }
}

/** The search field. It's always visible, and focused with the keyboard up whenever the screen appears. */
@Composable
private fun SearchField(term: String, onTermChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val windowInfo = LocalWindowInfo.current
    // Runs whenever the screen enters the composition: at launch and when navigating back to it. The
    // keyboard only opens once the window has focus, so it waits for it.
    LaunchedEffect(Unit) {
        snapshotFlow { windowInfo.isWindowFocused }.first { it }
        focusRequester.requestFocus()
        keyboard?.show()
    }
    OutlinedTextField(
        value = term,
        onValueChange = onTermChange,
        modifier =
            modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .testTag(HomeTestTags.SEARCH_FIELD),
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (term.isNotEmpty()) {
                IconButton(onClick = { onTermChange("") }) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.search_clear),
                    )
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // The search runs as the user types: the search key only hides the keyboard, as on iOS.
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

@Composable
private fun SearchScopes(selected: SearchScope, onSelect: (SearchScope) -> Unit, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        SearchScope.entries.forEachIndexed { index, scope ->
            SegmentedButton(
                selected = scope == selected,
                onClick = { onSelect(scope) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = SearchScope.entries.size),
            ) {
                Text(stringResource(scope.title))
            }
        }
    }
}

private val SearchScope.title: Int
    get() =
        when (this) {
            SearchScope.ARTIST -> R.string.search_scope_artist
            SearchScope.SONG -> R.string.search_scope_song
            SearchScope.ALBUM -> R.string.search_scope_album
        }

@Composable
private fun LoadingIndicator() {
    val description = stringResource(R.string.home_loading)
    CircularProgressIndicator(
        modifier =
            Modifier
                .padding(end = 16.dp)
                .size(20.dp)
                .semantics { contentDescription = description }
                .testTag(HomeTestTags.LOADING),
        strokeWidth = 2.dp,
    )
}

@Composable
private fun Message(text: String, fontSize: TextUnit, color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
        Text(text = text, fontSize = fontSize, color = color, textAlign = TextAlign.Center)
    }
}

/** The artists, each with the rail of their tracks. Scrolling or tapping the list hides the keyboard. */
@Composable
private fun Results(artists: List<Artist>, onTrackClick: (Track) -> Unit, modifier: Modifier = Modifier) {
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) focusManager.clearFocus()
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier =
            modifier
                .testTag(HomeTestTags.RESULTS)
                // Sees every touch without consuming it, so that the cards still get their clicks.
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        focusManager.clearFocus()
                    }
                },
    ) {
        items(artists, key = { it.id }) { artist ->
            SearchResultRow(model = SearchResultRowModel(artist), onTrackClick = onTrackClick)
        }
    }
}
