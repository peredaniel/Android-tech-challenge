package com.prietomartinez.techchallenge.repository

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.service.SearchServiceException
import com.prietomartinez.techchallenge.service.model.SearchResponse
import com.prietomartinez.techchallenge.testing.FakeSearchService
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DefaultSearchRepositoryTest {
    private val service = FakeSearchService()
    private val repository = DefaultSearchRepository(service)

    // Search by artist

    @Test
    fun `an empty artist returns no artists`() = runTest {
        assertTrue(repository.searchMusicVideosByArtist("").isEmpty())
    }

    @Test
    fun `an artist search returns a single artist`() = runTest {
        val artists = repository.searchMusicVideosByArtist("Beatles")

        assertEquals(1, artists.size)
        assertAllNamesContain("beatles", artists)
        assertEquals(24, artists.flatMap { it.tracks }.size)
    }

    @Test
    fun `an artist search returns multiple artists`() = runTest {
        val artists = repository.searchMusicVideosByArtist("Jackson")

        assertEquals(10, artists.size)
        assertAllNamesContain("jackson", artists)
        assertEquals(110, artists.flatMap { it.tracks }.size)
    }

    @Test
    fun `an artist search throws the service error`() = runTest {
        assertFailsWith<SearchServiceException.ParsingError> {
            repository.searchMusicVideosByArtist("Some non valid string")
        }
    }

    // Search by album

    @Test
    fun `an empty album returns no artists`() = runTest {
        assertTrue(repository.searchMusicVideosByAlbum("").isEmpty())
    }

    @Test
    fun `an album search returns a single artist`() = runTest {
        val artists = repository.searchMusicVideosByAlbum("Rebirth")

        assertEquals(1, artists.size)
        assertEquals(1, artists.flatMap { it.tracks }.size)
    }

    @Test
    fun `an album search returns multiple artists`() = runTest {
        val artists = repository.searchMusicVideosByAlbum("Jackson")

        assertEquals(4, artists.size)
        assertEquals(44, artists.flatMap { it.tracks }.size)
    }

    @Test
    fun `an album search throws the service error`() = runTest {
        assertFailsWith<SearchServiceException.ParsingError> {
            repository.searchMusicVideosByAlbum("Some non valid string")
        }
    }

    // Search by song

    @Test
    fun `an empty song returns no artists`() = runTest {
        assertTrue(repository.searchMusicVideosBySong("").isEmpty())
    }

    @Test
    fun `a song search returns a single artist`() = runTest {
        val artists = repository.searchMusicVideosBySong("Lady Madonna")

        val tracks = artists.flatMap { it.tracks }
        assertEquals(1, artists.size)
        assertEquals(1, tracks.size)
        assertTrue(tracks.all { "Lady Madonna" in it.name })
    }

    @Test
    fun `a song search returns multiple artists`() = runTest {
        val artists = repository.searchMusicVideosBySong("Jackson")

        // The fixture has 32 results, 8 of them without a preview.
        val tracks = artists.flatMap { it.tracks }
        assertEquals(15, artists.size)
        assertEquals(24, tracks.size)
        assertTrue(tracks.all { "Jackson" in it.name })
    }

    @Test
    fun `a song search throws the service error`() = runTest {
        assertFailsWith<SearchServiceException.ParsingError> {
            repository.searchMusicVideosBySong("Some non valid string")
        }
    }

    // Request and grouping

    @Test
    fun `each use case searches music videos in its scope`() = runTest {
        repository.searchMusicVideosByArtist("Jackson")
        repository.searchMusicVideosBySong("Jackson")
        repository.searchMusicVideosByAlbum("Jackson")

        assertEquals(
            listOf("artistTerm", "songTerm", "albumTerm").map {
                FakeSearchService.Search(
                    term = "Jackson",
                    media = "musicVideo",
                    entity = "musicVideo",
                    attribute = it,
                    limit = 200,
                )
            },
            service.searches,
        )
    }

    @Test
    fun `results are grouped by artist in order of first appearance, without the ones with no preview`() = runTest {
        service.response =
            SearchResponse(
                resultCount = 5,
                results =
                    listOf(
                        result(artistId = 2, artistName = "B", trackId = 20),
                        result(artistId = 1, artistName = "A", trackId = 10),
                        result(artistId = 2, artistName = "B", trackId = 21),
                        result(artistId = 3, artistName = "C", trackId = 30, previewUrl = null),
                        result(artistId = 1, artistName = "A", trackId = 11, previewUrl = null),
                    ),
            )

        val artists = repository.searchMusicVideosByArtist("Any")

        assertEquals(listOf("B", "A"), artists.map { it.name })
        assertEquals(listOf(listOf(20L, 21L), listOf(10L)), artists.map { artist -> artist.tracks.map { it.id } })
        assertTrue(artists.all { artist -> artist.tracks.all { it.artist == artist && it.artist.tracks.isEmpty() } })
    }

    private fun assertAllNamesContain(term: String, artists: List<Artist>) {
        assertTrue(artists.all { term in it.name.lowercase() }, "Every artist name should contain '$term'")
    }

    private fun result(
        artistId: Long,
        artistName: String,
        trackId: Long,
        previewUrl: String? = "https://example.com/$trackId.m4v",
    ) = SearchResponse.Result(
        artistId = artistId,
        artistName = artistName,
        artworkUrl100 = "https://example.com/$trackId.jpg",
        country = "USA",
        previewUrl = previewUrl,
        primaryGenreName = "Rock",
        releaseDate = "2013-03-29T07:00:00Z",
        trackId = trackId,
        trackName = "Track $trackId",
    )
}
