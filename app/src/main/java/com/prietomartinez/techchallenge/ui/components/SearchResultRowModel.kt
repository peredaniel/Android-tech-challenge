package com.prietomartinez.techchallenge.ui.components

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.model.Track

/** What an artist's row shows: their name and the rail of their tracks. */
data class SearchResultRowModel(
    val name: String,
    /** The artist's tracks, newest first. */
    val tracks: List<Track>,
) {
    constructor(artist: Artist) : this(
        name = artist.name,
        tracks = artist.tracks.sortedByDescending { it.releaseDate },
    )
}
