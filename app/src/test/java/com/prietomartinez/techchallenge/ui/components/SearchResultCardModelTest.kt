package com.prietomartinez.techchallenge.ui.components

import com.prietomartinez.techchallenge.testing.TestData
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

class SearchResultCardModelTest {
    @Test
    fun `a model from a track`() {
        val track = TestData.track(id = 1, name = "Lady Madonna", releaseDate = Instant.parse("1968-03-15T08:00:00Z"))

        val model = SearchResultCardModel(track, Locale.US, ZoneOffset.UTC)

        assertEquals("https://example.com/1.jpg", model.artworkUrl)
        assertEquals("Lady Madonna", model.name)
        assertEquals("Mar 15, 1968", model.releaseDate)
    }

    @Test
    fun `a model from a track without artwork or release date`() {
        val track = TestData.track(id = 1, name = "", artworkUrl = "", releaseDate = Instant.EPOCH)

        val model = SearchResultCardModel(track, Locale.US, ZoneOffset.UTC)

        assertNull(model.artworkUrl)
        assertEquals("", model.name)
        assertEquals("Jan 01, 1970", model.releaseDate)
    }

    @Test
    fun `the release date is shown in the device's time zone`() {
        val track = TestData.track(id = 1, releaseDate = Instant.parse("2019-10-15T02:00:00Z"))

        val model = SearchResultCardModel(track, Locale.US, ZoneOffset.ofHours(-7))

        assertEquals("Oct 14, 2019", model.releaseDate)
    }
}
