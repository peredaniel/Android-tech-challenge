package com.prietomartinez.techchallenge.repository

import com.prietomartinez.techchallenge.model.Artist

/**
 * The search use cases. Each one returns the music videos that have a preview, grouped by artist in
 * the order in which each artist first appears, and throws the errors of
 * [com.prietomartinez.techchallenge.service.SearchService].
 */
interface SearchRepository {
    suspend fun searchMusicVideosByArtist(artist: String): List<Artist>

    suspend fun searchMusicVideosBySong(song: String): List<Artist>

    suspend fun searchMusicVideosByAlbum(album: String): List<Artist>
}
