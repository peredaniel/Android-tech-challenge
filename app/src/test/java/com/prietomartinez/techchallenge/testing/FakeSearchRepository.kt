package com.prietomartinez.techchallenge.testing

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.repository.SearchRepository
import com.prietomartinez.techchallenge.service.SearchServiceException
import com.prietomartinez.techchallenge.ui.home.SearchScope
import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * Like the iOS `MockSearchRepository`: "error" fails, "nothing" returns no artists, and any other term
 * returns 5 artists for artists, 1 for songs and 3 for albums, named in reverse alphabetical order. It
 * answers after [responseDelay] (virtual time in tests) and records every search in [searches].
 */
class FakeSearchRepository : SearchRepository {
    data class Search(val scope: SearchScope, val term: String)

    val searches = mutableListOf<Search>()
    var responseDelay: Duration = Duration.ZERO

    override suspend fun searchMusicVideosByArtist(artist: String): List<Artist> =
        search(SearchScope.ARTIST, artist, artistCount = 5)

    override suspend fun searchMusicVideosBySong(song: String): List<Artist> =
        search(SearchScope.SONG, song, artistCount = 1)

    override suspend fun searchMusicVideosByAlbum(album: String): List<Artist> =
        search(SearchScope.ALBUM, album, artistCount = 3)

    private suspend fun search(scope: SearchScope, term: String, artistCount: Int): List<Artist> {
        searches += Search(scope, term)
        delay(responseDelay)
        return when (term) {
            "error" -> throw SearchServiceException.UnexpectedStatusCode(500)
            "nothing" -> emptyList()
            else -> List(artistCount) { TestData.artist(id = it.toLong(), name = "$term ${artistCount - it}") }
        }
    }
}
