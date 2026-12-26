package com.prietomartinez.techchallenge.model

/**
 * An artist and the tracks found for them. Two artists are equal when they have the same [id],
 * whatever tracks each one holds.
 */
class Artist(val id: Long, val name: String, val tracks: List<Track> = emptyList()) {
    override fun equals(other: Any?): Boolean = other is Artist && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Artist(id=$id, name=$name, tracks=${tracks.size})"
}
