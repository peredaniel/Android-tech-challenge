package com.prietomartinez.techchallenge.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prietomartinez.techchallenge.model.Track
import com.prietomartinez.techchallenge.testing.SnapshotTest
import com.prietomartinez.techchallenge.testing.TestData
import org.junit.Test
import org.robolectric.annotation.Config

/** Ports the iOS `SearchResultCardViewTests`. */
class SearchResultCardSnapshotTest : SnapshotTest() {
    private fun assertCardSnapshot(track: Track) = assertComponentSnapshot {
        SearchResultCard(model = SearchResultCardModel(track), onClick = {}, modifier = Modifier.padding(16.dp))
    }

    @Test
    fun validModel() = assertCardSnapshot(TestData.mockArtist(0).tracks[0])

    @Test
    @Config(qualifiers = "+night")
    fun validModelDarkMode() = assertCardSnapshot(TestData.mockArtist(0).tracks[0])

    @Test
    fun fallbackModel() = assertCardSnapshot(TestData.fallbackTrack)
}
