package com.prietomartinez.techchallenge.testing

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.model.Track
import java.time.Instant

/** Builds domain models for tests. */
object TestData {
    fun artist(id: Long, name: String = "Artist $id", trackCount: Int = 1): Artist {
        val artist = Artist(id = id, name = name)
        return Artist(id = id, name = name, tracks = List(trackCount) { track(id = id * 100 + it, artist = artist) })
    }

    fun track(
        id: Long,
        artist: Artist = Artist(id = 1, name = "Artist 1"),
        name: String = "Track $id",
        previewUrl: String? = "https://example.com/$id.m4v",
        artworkUrl: String = "https://example.com/$id.jpg",
        releaseDate: Instant = Instant.parse("2013-03-29T07:00:00Z"),
    ) = Track(
        id = id,
        artist = artist,
        name = name,
        previewUrl = previewUrl,
        artworkUrl = artworkUrl,
        genre = "Rock",
        country = "USA",
        releaseDate = releaseDate,
    )
}
