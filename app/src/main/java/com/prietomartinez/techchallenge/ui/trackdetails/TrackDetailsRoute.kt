package com.prietomartinez.techchallenge.ui.trackdetails

import com.prietomartinez.techchallenge.model.Track
import kotlinx.serialization.Serializable

/**
 * The navigation route to a track's details. It carries everything the screen shows, so the screen
 * needs no cache of the search results and survives process death.
 */
@Serializable
data class TrackDetailsRoute(
    val trackName: String,
    val artistName: String,
    val artworkUrl: String?,
    val previewUrl: String?,
    val genre: String,
    val country: String,
    val releaseDateEpochSecond: Long,
)

fun Track.toDetailsRoute() = TrackDetailsRoute(
    trackName = name,
    artistName = artist.name,
    artworkUrl = artworkUrl.ifBlank { null },
    previewUrl = previewUrl?.ifBlank { null },
    genre = genre,
    country = country,
    releaseDateEpochSecond = releaseDate.epochSecond,
)
