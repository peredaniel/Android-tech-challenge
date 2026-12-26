package com.prietomartinez.techchallenge.ui.trackdetails

import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

class TrackDetailsUiStateTest {
    private val route = TrackDetailsRoute(
        trackName = "Mock track number 1",
        artistName = "Mock artist number 1",
        artworkUrl = "https://mock-url.com/artwork.jpg",
        previewUrl = "https://mock-url.com/preview.m4v",
        genre = "Rock",
        country = "USA",
        releaseDateEpochSecond = Instant.parse("2019-10-15T12:00:00Z").epochSecond,
    )

    @Test
    fun `a state from a route`() {
        val state = TrackDetailsUiState(route, Locale.US, ZoneOffset.UTC)

        assertEquals("Mock artist number 1", state.artistName)
        assertEquals("https://mock-url.com/artwork.jpg", state.artworkUrl)
        assertEquals("https://mock-url.com/preview.m4v", state.previewUrl)
        assertEquals("October 15, 2019", state.releaseDate)
        assertEquals("USA", state.trackCountry)
        assertEquals("Rock", state.trackGenre)
        assertEquals("Mock track number 1", state.trackName)
    }

    @Test
    fun `a state from a route without URLs`() {
        val state = TrackDetailsUiState(route.copy(artworkUrl = null, previewUrl = null), Locale.US, ZoneOffset.UTC)

        assertNull(state.artworkUrl)
        assertNull(state.previewUrl)
    }

    @Test
    fun `the release date is shown in the device's time zone`() {
        val state = TrackDetailsUiState(route, Locale.US, ZoneOffset.ofHours(14))

        assertEquals("October 16, 2019", state.releaseDate)
    }
}
