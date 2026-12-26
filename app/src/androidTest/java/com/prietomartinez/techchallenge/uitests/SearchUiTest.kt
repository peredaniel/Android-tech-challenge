package com.prietomartinez.techchallenge.uitests

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.prietomartinez.techchallenge.testing.SearchStub
import com.prietomartinez.techchallenge.testing.UiTest
import com.prietomartinez.techchallenge.ui.home.HomeTestTags
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Test

/**
 * Ports the iOS `SearchUITests`: results, empty responses, errors, dismissing the keyboard and changing the scope.
 *
 * The iOS tests stub an empty response before selecting a scope, in case the change searches for the empty term.
 * The app never searches for an empty term, so these don't.
 */
@HiltAndroidTest
class SearchUiTest : UiTest() {
    @Test
    fun scrollingVerticallyAndHorizontallyWithMultipleResults() {
        server.stub(SearchStub.Artist.jackson)
        waitForHomeScreen()
        typeSearchTerm("Jackson")
        waitForText("Alan Jackson")
        tapText("Alan Jackson")
        assertKeyboardDismissed()

        composeRule.onNodeWithText("Amazing Grace").assertIsDisplayed()
        composeRule
            .onNode(
                hasScrollAction() and
                    hasAnyAncestor(hasTestTag(HomeTestTags.RESULTS)) and
                    hasAnyDescendant(hasText("Amazing Grace")),
            ).performTouchInput { swipeLeft() }
        composeRule.waitUntil(TIMEOUT_MILLIS) { !isOnScreen("Amazing Grace") }

        composeRule.onNode(hasTestTag(HomeTestTags.RESULTS)).performScrollToNode(hasText("Wanda Jackson"))
        composeRule.onNodeWithText("Wanda Jackson").assertIsDisplayed()
    }

    // Single search and empty response

    @Test
    fun searchArtistWithEmptyResponse() {
        server.stub(SearchStub.Artist.emptyResponse("Jackson"))
        waitForHomeScreen()
        typeSearchTerm("Jackson")
        waitFor(hasTestTag(HomeTestTags.NO_MATCHES))
    }

    @Test
    fun searchAlbumWithEmptyResponse() {
        server.stub(SearchStub.Album.emptyResponse("Jackson"))
        waitForHomeScreen()
        selectScope("Album")
        typeSearchTerm("Jackson")
        waitFor(hasTestTag(HomeTestTags.NO_MATCHES))
    }

    @Test
    fun searchSongWithEmptyResponse() {
        server.stub(SearchStub.Song.emptyResponse("Jackson"))
        waitForHomeScreen()
        selectScope("Song")
        typeSearchTerm("Jackson")
        waitFor(hasTestTag(HomeTestTags.NO_MATCHES))
    }

    // Single search and trigger error

    @Test
    fun searchArtistWithErrorResponseAndRetry() {
        server.stub(SearchStub.Artist.error("Jackson"))
        waitForHomeScreen()
        typeSearchTerm("Jackson")
        dismissErrorDialog()

        server.stub(SearchStub.Artist.jackson)
        clearSearchTerm()
        typeSearchTerm("Jackson")
        waitForText("Alan Jackson")
        searchField.performImeAction()
        assertKeyboardDismissed()
    }

    @Test
    fun searchAlbumWithErrorResponseAndRetry() {
        waitForHomeScreen()
        selectScope("Album")

        server.stub(SearchStub.Album.error("Jackson"))
        typeSearchTerm("Jackson")
        dismissErrorDialog()

        server.stub(SearchStub.Album.jackson)
        composeRule.onNode(hasTestTag(HomeTestTags.WELCOME)).performClick()
        clearSearchTerm()
        typeSearchTerm("Jackson")
        waitForText("3T")
        assertNoText("APEK & Shanahan")

        searchField.performImeAction()
        assertKeyboardDismissed()
    }

    @Test
    fun searchSongWithErrorResponseAndRetry() {
        waitForHomeScreen()
        selectScope("Song")

        server.stub(SearchStub.Song.error("Jackson"))
        typeSearchTerm("Jackson")
        dismissErrorDialog()

        server.stub(SearchStub.Song.jackson)
        clearSearchTerm()
        typeSearchTerm("Jackson")
        waitForText("APEK & Shanahan")
        searchField.performImeAction()
        assertKeyboardDismissed()
    }

    // Single search and dismiss keyboard

    @Test
    fun searchArtistAndDismissKeyboard() {
        server.stub(SearchStub.Artist.jackson)
        waitForHomeScreen()
        typeSearchTerm("Jackson")
        waitForText("Alan Jackson")
        tapText("Alan Jackson")
        assertKeyboardDismissed()
    }

    @Test
    fun searchAlbumAndDismissKeyboard() {
        waitForHomeScreen()
        selectScope("Album")

        server.stub(SearchStub.Album.jackson)
        typeSearchTerm("Jackson")
        waitForText("3T")
        assertNoText("APEK & Shanahan")

        tapText("3T")
        assertKeyboardDismissed()
    }

    @Test
    fun searchSongAndDismissKeyboard() {
        waitForHomeScreen()
        selectScope("Song")

        server.stub(SearchStub.Song.jackson)
        typeSearchTerm("Jackson")
        waitForText("APEK & Shanahan")
        tapText("3T")
        assertKeyboardDismissed()
    }

    // Multiple searches

    @Test
    fun searchMultipleArtistsAndDismissKeyboard() {
        server.stub(SearchStub.Artist.beatles)
        waitForHomeScreen()
        typeSearchTerm("Beatles")
        waitForText("The Beatles")

        clearSearchTerm()
        waitForNoText("The Beatles")

        server.stub(SearchStub.Artist.jackson)
        typeSearchTerm("Jackson")
        waitForText("Alan Jackson")
        tapText("Alan Jackson")
        assertKeyboardDismissed()
    }

    @Test
    fun searchMultipleAlbumsAndDismissKeyboard() {
        waitForHomeScreen()
        selectScope("Album")

        server.stub(SearchStub.Album.jackson)
        typeSearchTerm("Jackson")
        waitForText("3T")
        assertNoText("APEK & Shanahan")

        clearSearchTerm()
        waitForNoText("3T")

        server.stub(SearchStub.Album.rebirth)
        typeSearchTerm("Rebirth")
        waitForText("DJ Spooky & Kronos Quartet")
        tapText("DJ Spooky & Kronos Quartet")
        assertKeyboardDismissed()
    }

    @Test
    fun searchMultipleSongsAndDismissKeyboard() {
        waitForHomeScreen()
        selectScope("Song")

        server.stub(SearchStub.Song.ladyMadonna)
        typeSearchTerm("Lady Madonna")
        waitForText("The Beatles")

        clearSearchTerm()
        waitForNoText("Lady Madonna")

        server.stub(SearchStub.Song.jackson)
        typeSearchTerm("Jackson")
        waitForText("APEK & Shanahan")
        tapText("3T")
        assertKeyboardDismissed()
    }

    // Change scope after search

    @Test
    fun searchArtistAndChangeScopeToSong() {
        server.stub(SearchStub.Artist.jackson)
        waitForHomeScreen()
        typeSearchTerm("Jackson")
        waitForText("Alan Jackson")

        server.stub(SearchStub.Song.jackson)
        selectScope("Song")
        waitForText("APEK & Shanahan")
        tapText("3T")
        assertKeyboardDismissed()
    }

    @Test
    fun searchArtistAndChangeScopeToAlbum() {
        server.stub(SearchStub.Artist.jackson)
        waitForHomeScreen()
        typeSearchTerm("Jackson")
        waitForText("Alan Jackson")

        server.stub(SearchStub.Album.jackson)
        selectScope("Album")
        waitForText("3T")
        assertNoText("APEK & Shanahan")
        tapText("3T")
        assertKeyboardDismissed()
    }

    @Test
    fun searchAlbumAndChangeScopeToSong() {
        waitForHomeScreen()
        selectScope("Album")

        server.stub(SearchStub.Album.jackson)
        typeSearchTerm("Jackson")
        waitForText("3T")
        assertNoText("APEK & Shanahan")

        server.stub(SearchStub.Song.jackson)
        selectScope("Song")
        waitForText("APEK & Shanahan")
        tapText("3T")
        assertKeyboardDismissed()
    }

    @Test
    fun searchAlbumAndChangeScopeToArtist() {
        waitForHomeScreen()
        selectScope("Album")

        server.stub(SearchStub.Album.jackson)
        typeSearchTerm("Jackson")
        waitForText("3T")
        assertNoText("APEK & Shanahan")

        server.stub(SearchStub.Artist.jackson)
        selectScope("Artist")
        waitForText("Alan Jackson")
        tapText("Alan Jackson")
        assertKeyboardDismissed()
    }

    @Test
    fun searchSongAndChangeScopeToArtist() {
        waitForHomeScreen()
        selectScope("Song")

        server.stub(SearchStub.Song.jackson)
        typeSearchTerm("Jackson")
        waitForText("APEK & Shanahan")

        server.stub(SearchStub.Artist.jackson)
        selectScope("Artist")
        waitForText("Alan Jackson")
        tapText("Alan Jackson")
        assertKeyboardDismissed()
    }

    @Test
    fun searchSongAndChangeScopeToAlbum() {
        waitForHomeScreen()
        selectScope("Song")

        server.stub(SearchStub.Song.jackson)
        typeSearchTerm("Jackson")
        waitForText("APEK & Shanahan")

        server.stub(SearchStub.Album.jackson)
        selectScope("Album")
        waitForText("3T")
        assertNoText("APEK & Shanahan")
        tapText("3T")
        assertKeyboardDismissed()
    }

    /** Waits for the error dialog, taps its `Ok` button and waits for it to go. */
    private fun dismissErrorDialog() {
        waitForText("Something went wrong")
        composeRule.onNodeWithText("Ok").performClick()
        waitForNoText("Something went wrong")
    }

    /** Checks no result shows [text]: the results are already loaded, so there's nothing to wait for. */
    private fun assertNoText(text: String) {
        composeRule.onAllNodesWithText(text).assertCountEquals(0)
    }

    private fun isOnScreen(text: String): Boolean {
        val nodes = composeRule.onAllNodesWithText(text)
        return nodes.fetchSemanticsNodes().indices.any { nodes[it].isDisplayed() }
    }
}
