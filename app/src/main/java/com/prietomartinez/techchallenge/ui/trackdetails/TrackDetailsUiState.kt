package com.prietomartinez.techchallenge.ui.trackdetails

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What the details screen shows: the iOS `TrackDetailsViewModelType`. */
data class TrackDetailsUiState(
    val artistName: String,
    /** The artwork, or `null` to show the placeholder. */
    val artworkUrl: String?,
    /** The video preview, or `null` to show that it isn't available. */
    val previewUrl: String?,
    /** The release date as `MMMM dd, yyyy`, e.g. `March 15, 1968`. */
    val releaseDate: String,
    val trackCountry: String,
    val trackGenre: String,
    val trackName: String,
) {
    constructor(
        route: TrackDetailsRoute,
        locale: Locale = Locale.getDefault(),
        zone: ZoneId = ZoneId.systemDefault(),
    ) : this(
        artistName = route.artistName,
        artworkUrl = route.artworkUrl,
        previewUrl = route.previewUrl,
        releaseDate = DateTimeFormatter.ofPattern(DATE_PATTERN, locale)
            .withZone(zone)
            .format(Instant.ofEpochSecond(route.releaseDateEpochSecond)),
        trackCountry = route.country,
        trackGenre = route.genre,
        trackName = route.trackName,
    )

    private companion object {
        const val DATE_PATTERN = "MMMM dd, yyyy"
    }
}
