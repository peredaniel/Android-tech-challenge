package com.prietomartinez.techchallenge.repository

import com.prietomartinez.techchallenge.di.NetworkModule
import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.service.model.SearchResponse
import com.prietomartinez.techchallenge.testing.Fixtures
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class SearchResultMappersTest {
    private val result =
        NetworkModule
            .provideJson()
            .decodeFromString<SearchResponse>(Fixtures.read("Lady Madonna_songTerm"))
            .results
            .first()

    @Test
    fun `maps a result to its artist`() {
        val artist = result.toArtist()

        assertEquals(136975, artist.id)
        assertEquals("The Beatles", artist.name)
        assertTrue(artist.tracks.isEmpty())
    }

    @Test
    fun `maps a result to a track`() {
        val track = result.toTrack()

        assertEquals(1358426502, track.id)
        assertEquals(Artist(id = 136975, name = "The Beatles"), track.artist)
        assertEquals("The Beatles", track.artist.name)
        assertEquals("Lady Madonna", track.name)
        assertEquals(
            "https://video-ssl.itunes.apple.com/itunes-assets/Video118/v4/0e/05/be/0e05beee-f48c-852d-3c6d-770b24590fa0/mzvf_6324317284605897663.640x480.h264lc.U.p.m4v",
            track.previewUrl,
        )
        assertEquals(
            "https://is4-ssl.mzstatic.com/image/thumb/Video128/v4/0e/27/41/0e2741c1-a69d-81af-b337-021977875327/source/100x100bb.jpg",
            track.artworkUrl,
        )
        assertEquals("Rock", track.genre)
        assertEquals("USA", track.country)
        // 1968-03-15T08:00:00Z, as on iOS.
        assertEquals(Instant.ofEpochSecond(-56736000), track.releaseDate)
    }

    @Test
    fun `an invalid release date maps to the epoch`() {
        val track = result.copy(releaseDate = "not a date").toTrack()

        assertEquals(Instant.EPOCH, track.releaseDate)
    }
}
