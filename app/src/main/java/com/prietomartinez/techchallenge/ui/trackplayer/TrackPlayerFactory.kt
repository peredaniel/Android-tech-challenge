package com.prietomartinez.techchallenge.ui.trackplayer

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** Creates the player for a video preview: the iOS `TrackPlayerViewModel`, which builds the `AVPlayerItem`. */
fun interface TrackPlayerFactory {
    /** Returns a player that's preparing [previewUrl] and plays it as soon as it can. */
    fun create(previewUrl: String): Player
}

class ExoTrackPlayerFactory @Inject constructor(@ApplicationContext private val context: Context) :
    TrackPlayerFactory {
    override fun create(previewUrl: String): Player = ExoPlayer.Builder(context)
        // Pauses when another app plays audio, and when headphones are unplugged.
        .setAudioAttributes(MOVIE_AUDIO, true)
        .setHandleAudioBecomingNoisy(true)
        .build()
        .apply {
            setMediaItem(MediaItem.fromUri(previewUrl))
            playWhenReady = true
            prepare()
        }

    private companion object {
        val MOVIE_AUDIO: AudioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
    }
}
