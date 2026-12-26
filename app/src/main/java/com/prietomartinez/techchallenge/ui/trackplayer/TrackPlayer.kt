package com.prietomartinez.techchallenge.ui.trackplayer

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.ContentFrame
import com.prietomartinez.techchallenge.R

object TrackPlayerTestTags {
    const val PLAYER = "trackPlayer"
    const val LOADING = "trackPlayerLoadingIndicator"
}

/**
 * The video preview on black, with no controls at all: the iOS `TrackPlayerView`. A white spinner
 * shows until the playback starts. With no [previewUrl], it says that the preview isn't available.
 *
 * [player] is `null` in previews and snapshot tests, which show the spinner instead of the video.
 */
// Media3's Compose UI is still marked unstable. It's the official way to show a player in Compose.
@OptIn(UnstableApi::class)
@Composable
fun TrackPlayer(previewUrl: String?, player: Player?, isPlaybackStarted: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color.Black).testTag(TrackPlayerTestTags.PLAYER),
        contentAlignment = Alignment.Center,
    ) {
        if (previewUrl == null) {
            Text(
                text = stringResource(R.string.player_unavailable),
                modifier = Modifier.padding(16.dp),
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
            )
            return@Box
        }
        if (player != null) {
            ContentFrame(player = player, modifier = Modifier.fillMaxSize())
        }
        if (!isPlaybackStarted) {
            val description = stringResource(R.string.player_loading)
            CircularProgressIndicator(
                modifier = Modifier
                    .semantics { contentDescription = description }
                    .testTag(TrackPlayerTestTags.LOADING),
                color = Color.White,
            )
        }
    }
}
