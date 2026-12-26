package com.prietomartinez.techchallenge.ui.components

import com.prietomartinez.techchallenge.model.Track
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** What a track card shows. */
data class SearchResultCardModel(
    /** The artwork, or `null` to show the placeholder. */
    val artworkUrl: String?,
    val name: String,
    /** The release date as `MMM dd, yyyy`, e.g. `Mar 15, 1968`. */
    val releaseDate: String,
) {
    constructor(
        track: Track,
        locale: Locale = Locale.getDefault(),
        zone: ZoneId = ZoneId.systemDefault(),
    ) : this(
        artworkUrl = track.artworkUrl.ifBlank { null },
        name = track.name,
        releaseDate = DateTimeFormatter.ofPattern(DATE_PATTERN, locale).withZone(zone).format(track.releaseDate),
    )

    private companion object {
        const val DATE_PATTERN = "MMM dd, yyyy"
    }
}
