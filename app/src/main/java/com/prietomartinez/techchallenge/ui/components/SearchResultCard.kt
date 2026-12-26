package com.prietomartinez.techchallenge.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.prietomartinez.techchallenge.ui.theme.SystemGray

private val CardWidth = 132.dp
private val ArtworkSize = 108.dp
private val CardShape = RoundedCornerShape(10.dp)
private val ArtworkShape = RoundedCornerShape(5.dp)

/** A track in an artist's rail: its artwork, name and release date. */
@Composable
fun SearchResultCard(model: SearchResultCardModel, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .width(CardWidth)
                // A light gray shadow, as on iOS: it shows in dark mode too, where a black one wouldn't.
                .shadow(
                    elevation = 3.dp,
                    shape = CardShape,
                    ambientColor = SystemGray,
                    spotColor = SystemGray,
                ).background(MaterialTheme.colorScheme.surface, CardShape)
                .clip(CardShape)
                .clickable(onClick = onClick)
                .padding(12.dp)
                // One element for accessibility and UI tests, labelled with the track name and the date.
                .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ArtworkImage(
            url = model.artworkUrl,
            modifier = Modifier.size(ArtworkSize).clip(ArtworkShape),
        )
        Text(
            text = model.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = model.releaseDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
