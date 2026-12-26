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

    /**
     * An artist named `Mock artist number <index + 1>` with `index + 1` tracks, like the iOS
     * `Artist.generateArtist(index:)`.
     */
    fun mockArtist(index: Int): Artist {
        val artist = Artist(id = index.toLong(), name = "Mock artist number ${index + 1}")
        return Artist(id = artist.id, name = artist.name, tracks = List(index + 1) { mockTrack(artist, it) })
    }

    /** Like the iOS `Track.generateMock(artist:index:)`. */
    fun mockTrack(artist: Artist, index: Int) = Track(
        id = index.toLong(),
        artist = artist,
        name = "Mock track number ${index + 1}",
        previewUrl = "https://mock-url.com",
        artworkUrl = "https://mock-url.com",
        genre = "Rock",
        country = "USA",
        releaseDate = Instant.ofEpochSecond(1_571_122_800),
    )

    /** A track with no name, artwork or release date, like the iOS `Track.fallback`. */
    val fallbackTrack =
        Track(
            id = 0,
            artist = Artist(id = 0, name = ""),
            name = "",
            previewUrl = null,
            artworkUrl = "",
            genre = "",
            country = "",
            releaseDate = Instant.EPOCH,
        )
}
