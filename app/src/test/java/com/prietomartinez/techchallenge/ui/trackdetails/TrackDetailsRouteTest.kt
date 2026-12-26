package com.prietomartinez.techchallenge.ui.trackdetails

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.testing.TestData
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

class TrackDetailsRouteTest {
    @Test
    fun `a route from a track`() {
        val track = TestData.track(
            id = 1,
            artist = Artist(id = 1, name = "The Beatles"),
            name = "Lady Madonna",
            releaseDate = Instant.parse("1968-03-15T08:00:00Z"),
        )

        val route = track.toDetailsRoute()

        assertEquals(
            TrackDetailsRoute(
                trackName = "Lady Madonna",
                artistName = "The Beatles",
                artworkUrl = "https://example.com/1.jpg",
                previewUrl = "https://example.com/1.m4v",
                genre = "Rock",
                country = "USA",
                releaseDateEpochSecond = Instant.parse("1968-03-15T08:00:00Z").epochSecond,
            ),
            route,
        )
    }

    @Test
    fun `a route from a track without URLs`() {
        val route = TestData.track(id = 1, previewUrl = null, artworkUrl = "").toDetailsRoute()

        assertNull(route.artworkUrl)
        assertNull(route.previewUrl)
    }
}
