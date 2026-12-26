package com.prietomartinez.techchallenge.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.prietomartinez.techchallenge.R

/** Remote artwork, with the local placeholder while it loads, if it fails or if there's no URL. */
@Composable
fun ArtworkImage(url: String?, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.track_placeholder)
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = ContentScale.Crop,
    )
}
