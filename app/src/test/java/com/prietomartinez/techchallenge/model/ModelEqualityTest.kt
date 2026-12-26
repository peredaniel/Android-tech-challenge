package com.prietomartinez.techchallenge.model

import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import org.junit.Test

class ModelEqualityTest {
    private val artist = Artist(id = 1, name = "The Beatles")

    @Test
    fun `artists are equal by id, whatever their name and tracks`() {
        val sameArtist = Artist(id = 1, name = "Beatles", tracks = listOf(track(id = 10)))

        assertEquals(artist, sameArtist)
        assertEquals(artist.hashCode(), sameArtist.hashCode())
        assertNotEquals(artist, Artist(id = 2, name = "The Beatles"))
    }

    @Test
    fun `tracks are equal by id, whatever their other properties`() {
        val sameTrack = track(id = 10, name = "Another name")

        assertEquals(track(id = 10), sameTrack)
        assertEquals(track(id = 10).hashCode(), sameTrack.hashCode())
        assertNotEquals(track(id = 10), track(id = 11))
    }

    private fun track(id: Long, name: String = "Lady Madonna") = Track(
        id = id,
        artist = artist,
        name = name,
        previewUrl = null,
        artworkUrl = "",
        genre = "Rock",
        country = "USA",
        releaseDate = Instant.EPOCH,
    )
}
