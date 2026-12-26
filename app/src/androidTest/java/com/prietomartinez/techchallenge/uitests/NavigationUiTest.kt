package com.prietomartinez.techchallenge.uitests

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import com.prietomartinez.techchallenge.testing.SearchStub
import com.prietomartinez.techchallenge.testing.UiTest
import com.prietomartinez.techchallenge.ui.trackplayer.TrackPlayerTestTags
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Test

/**
 * Ports the iOS `NavigationUITests`: from a search to the details screen, which shows only the video in landscape,
 * and back.
 */
@HiltAndroidTest
class NavigationUiTest : UiTest() {
    @Test
    fun navigationWhenSearchingByArtist() {
        server.stub(SearchStub.Artist.beatles)
        waitForHomeScreen()
        typeSearchTerm("Beatles")
        waitForText("The Beatles")

        tapTrack("Help!", artist = "The Beatles")
        assertDetailsScreen(
            track = "Help!",
            artist = "The Beatles",
            genre = "Rock",
            country = "USA",
            releaseDate = "June 22, 2018",
        )
    }

    @Test
    fun navigationWhenSearchingByAlbum() {
        waitForHomeScreen()
        selectScope("Album")

        server.stub(SearchStub.Album.rebirth)
        typeSearchTerm("Rebirth")
        waitForText("DJ Spooky & Kronos Quartet")
        tapText("DJ Spooky & Kronos Quartet")
        assertKeyboardDismissed()

        tapTrack("Rebirth of a Nation", artist = "DJ Spooky & Kronos Quartet")
        assertDetailsScreen(
            track = "Rebirth of a Nation",
            artist = "DJ Spooky & Kronos Quartet",
            genre = "Soundtrack",
            country = "USA",
            releaseDate = "August 28, 2015",
        )
    }

    @Test
    fun navigationWhenSearchingBySong() {
        waitForHomeScreen()
        selectScope("Song")

        server.stub(SearchStub.Song.ladyMadonna)
        typeSearchTerm("Lady Madonna")
        waitForText("The Beatles")
        tapText("The Beatles")
        assertKeyboardDismissed()

        tapTrack("Lady Madonna", artist = "The Beatles")
        assertDetailsScreen(
            track = "Lady Madonna",
            artist = "The Beatles",
            genre = "Rock",
            country = "USA",
            releaseDate = "March 15, 1968",
        )
    }

    /** Checks the details screen in portrait and landscape, then goes back to the home screen. */
    private fun assertDetailsScreen(
        track: String,
        artist: String,
        genre: String,
        country: String,
        releaseDate: String,
    ) {
        val information =
            listOf(track, artist, "Genre: $genre", "Country: $country", "Release date: $releaseDate")
        waitFor(hasTestTag(TrackPlayerTestTags.PLAYER))
        information.forEach(::waitForText)

        // In landscape, the video fills the screen and the information is gone.
        device.setOrientationLandscape()
        information.forEach(::waitForNoText)
        waitFor(hasTestTag(TrackPlayerTestTags.PLAYER))

        device.setOrientationPortrait()
        waitForText("Genre: $genre")
        composeRule.onNode(hasContentDescription("Back")).performClick()
        waitForHomeScreen()
        waitForNo(hasText("Genre: $genre"))
    }
}
