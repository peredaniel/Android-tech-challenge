package com.prietomartinez.techchallenge.model

import java.time.Instant

/**
 * A music video. Two tracks are equal when they have the same [id]. [artist] is the track's artist
 * without their tracks.
 */
class Track(
    val id: Long,
    val artist: Artist,
    val name: String,
    /** The video preview. The repository only returns tracks that have one. */
    val previewUrl: String?,
    val artworkUrl: String,
    val genre: String,
    val country: String,
    val releaseDate: Instant,
) {
    override fun equals(other: Any?): Boolean = other is Track && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Track(id=$id, name=$name, artist=${artist.name})"
}
