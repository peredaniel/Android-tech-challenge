package com.prietomartinez.techchallenge.repository

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.model.Track
import com.prietomartinez.techchallenge.service.model.SearchResponse
import java.time.Instant
import java.time.format.DateTimeParseException

/** The result's artist, without tracks. */
fun SearchResponse.Result.toArtist(): Artist = Artist(id = artistId, name = artistName)

/** The result as a track. A release date that can't be parsed becomes the epoch, as on iOS. */
fun SearchResponse.Result.toTrack(): Track = Track(
    id = trackId,
    artist = toArtist(),
    name = trackName,
    previewUrl = previewUrl,
    artworkUrl = artworkUrl100,
    genre = primaryGenreName,
    country = country,
    releaseDate = parseReleaseDate(releaseDate),
)

private fun parseReleaseDate(releaseDate: String): Instant = try {
    Instant.parse(releaseDate)
} catch (_: DateTimeParseException) {
    Instant.EPOCH
}
