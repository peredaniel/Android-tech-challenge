package com.prietomartinez.techchallenge.ui.trackdetails

import com.prietomartinez.techchallenge.testing.SnapshotTest
import org.junit.Test
import org.robolectric.annotation.Config

/**
 * Ports the iOS `TrackDetailsViewTests`, with the states of the iOS `MockTrackDetailsViewModel`. There's no
 * player, so a preview shows the spinner, as on iOS.
 */
class TrackDetailsScreenSnapshotTest : SnapshotTest() {
    private fun assertDetailsSnapshot(state: TrackDetailsUiState) = assertScreenSnapshot {
        TrackDetailsScreen(state = state, player = null, isPlaybackStarted = false, onBack = {})
    }

    @Test
    fun noUrls() = assertDetailsSnapshot(WITHOUT_URLS)

    @Test
    fun artworkUrl() = assertDetailsSnapshot(WITHOUT_URLS.copy(artworkUrl = MOCK_URL))

    @Test
    fun previewUrl() = assertDetailsSnapshot(WITHOUT_URLS.copy(previewUrl = MOCK_URL))

    @Test
    fun withBothUrls() = assertDetailsSnapshot(WITH_BOTH_URLS)

    @Test
    @Config(qualifiers = "+night")
    fun withBothUrlsDarkMode() = assertDetailsSnapshot(WITH_BOTH_URLS)

    @Test
    @Config(qualifiers = "+land")
    fun withBothUrlsLandscape() = assertDetailsSnapshot(WITH_BOTH_URLS)

    @Test
    fun longStrings() = assertDetailsSnapshot(
        TrackDetailsUiState(
            artistName = "Sufjan Stevens (dude, seriously, you need to learn to summarize your titles!)",
            artworkUrl = null,
            previewUrl = null,
            releaseDate = "June 15, 2018",
            trackCountry = "In the middle of nowhere... well, not really, he was born in Michigan, USA",
            trackGenre = "Indie folk, alternative rock, indie rock, indie pop, baroque pop, chamber pop, folk pop, " +
                "avant-garde folk, lo-fi folk, and electronica",
            trackName = "The Black Hawk War, or, How to Demolish an Entire Civilization and Still Feel Good About " +
                "Yourself in the Morning, or, We Apologize for the Inconvenience but You’re Going to Have to Leave " +
                "Now, or, ‘I Have Fought the Big Knives and Will Continue to Fight Them Until They Are Off Our Lands!’",
        ),
    )

    private companion object {
        const val MOCK_URL = "https://this-is-an-awesome-mock.com/rock-it"

        val WITHOUT_URLS =
            TrackDetailsUiState(
                artistName = "A Sound of Thunder",
                artworkUrl = null,
                previewUrl = null,
                releaseDate = "June 15, 2018",
                trackCountry = "USA",
                trackGenre = "Classic Hard Rock / Classic Power Metal",
                trackName = "It Was Metal",
            )
        val WITH_BOTH_URLS = WITHOUT_URLS.copy(artworkUrl = MOCK_URL, previewUrl = MOCK_URL)
    }
}
