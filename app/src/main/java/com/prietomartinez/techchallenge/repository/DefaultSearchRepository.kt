package com.prietomartinez.techchallenge.repository

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.service.SearchService
import com.prietomartinez.techchallenge.service.model.SearchResponse
import javax.inject.Inject

class DefaultSearchRepository @Inject constructor(private val service: SearchService) : SearchRepository {
    override suspend fun searchMusicVideosByArtist(artist: String): List<Artist> = search(artist, Attribute.ARTIST)

    override suspend fun searchMusicVideosBySong(song: String): List<Artist> = search(song, Attribute.SONG)

    override suspend fun searchMusicVideosByAlbum(album: String): List<Artist> = search(album, Attribute.ALBUM)

    private suspend fun search(term: String, attribute: Attribute): List<Artist> {
        val response =
            service.search(
                term = term,
                media = MEDIA,
                entity = ENTITY,
                attribute = attribute.value,
                limit = LIMIT,
            )
        return groupByArtist(response.results)
    }

    /** Groups the results that have a preview by artist, keeping the order in which each artist first appears. */
    private fun groupByArtist(results: List<SearchResponse.Result>): List<Artist> = results
        .filter { it.previewUrl != null }
        // groupBy keeps the keys in the order in which they first appear.
        .groupBy { it.artistId }
        .map { (_, artistResults) ->
            val artist = artistResults.first().toArtist()
            Artist(id = artist.id, name = artist.name, tracks = artistResults.map { it.toTrack() })
        }

    /** The `attribute` query parameter of each search scope. */
    internal enum class Attribute(val value: String) {
        ARTIST("artistTerm"),
        SONG("songTerm"),
        ALBUM("albumTerm"),
    }

    internal companion object {
        const val MEDIA = "musicVideo"
        const val ENTITY = "musicVideo"
        const val LIMIT = 200
    }
}
