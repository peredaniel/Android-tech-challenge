package com.prietomartinez.techchallenge.ui.components

import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.testing.SnapshotTest
import com.prietomartinez.techchallenge.testing.TestData
import org.junit.Test
import org.robolectric.annotation.Config

/** Ports the iOS `SearchResultRowViewTests`. Rows are rendered on a whole screen, as the home screen shows them. */
class SearchResultRowSnapshotTest : SnapshotTest() {
    private fun assertRowSnapshot(artist: Artist) = assertScreenSnapshot {
        SearchResultRow(model = SearchResultRowModel(artist), onTrackClick = {})
    }

    @Test
    fun noTracks() = assertRowSnapshot(TestData.fallbackTrack.artist)

    @Test
    fun singleTrack() = assertRowSnapshot(TestData.mockArtist(0))

    @Test
    fun multipleTracks() = assertRowSnapshot(TestData.mockArtist(5))

    @Test
    @Config(qualifiers = "+night")
    fun multipleTracksDarkMode() = assertRowSnapshot(TestData.mockArtist(5))
}
