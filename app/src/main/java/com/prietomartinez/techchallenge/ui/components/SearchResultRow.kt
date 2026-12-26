package com.prietomartinez.techchallenge.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prietomartinez.techchallenge.model.Track

private val HorizontalPadding = 16.dp

/** An artist's name above the horizontal rail of their tracks. */
@Composable
fun SearchResultRow(model: SearchResultRowModel, onTrackClick: (Track) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = model.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = HorizontalPadding),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            // The vertical padding leaves room for the cards' shadow, which the rail would clip.
            contentPadding = PaddingValues(horizontal = HorizontalPadding, vertical = 8.dp),
        ) {
            items(model.tracks, key = { it.id }) { track ->
                SearchResultCard(model = SearchResultCardModel(track), onClick = { onTrackClick(track) })
            }
        }
    }
}
