package com.prietomartinez.techchallenge.ui.components

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.testing.TestData
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class SearchResultRowModelTest {
    @Test
    fun `a model from an artist sorts the tracks newest first`() {
        val artist = Artist(id = 1, name = "The Beatles")
        val tracks =
            listOf("2001-01-01", "2019-10-15", "1968-03-15").mapIndexed { index, date ->
                TestData.track(id = index.toLong(), artist = artist, releaseDate = Instant.parse("${date}T00:00:00Z"))
            }

        val model = SearchResultRowModel(Artist(id = 1, name = "The Beatles", tracks = tracks))

        assertEquals("The Beatles", model.name)
        assertEquals(listOf(1L, 0L, 2L), model.tracks.map { it.id })
    }

    @Test
    fun `a model from an artist without tracks`() {
        val model = SearchResultRowModel(Artist(id = 0, name = ""))

        assertEquals("", model.name)
        assertTrue(model.tracks.isEmpty())
    }
}
