package com.prietomartinez.techchallenge.ui.trackdetails

import androidx.lifecycle.ViewModel
import androidx.media3.common.Player
import com.prietomartinez.techchallenge.ui.trackplayer.TrackPlayerFactory
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The details screen's view model: the iOS `TrackDetailsViewModel`. It owns the video player, so
 * that rotating the screen, which recreates the activity, doesn't restart the playback.
 */
@HiltViewModel(assistedFactory = TrackDetailsViewModel.Factory::class)
class TrackDetailsViewModel @AssistedInject constructor(
    @Assisted route: TrackDetailsRoute,
    playerFactory: TrackPlayerFactory,
) : ViewModel() {
    val uiState = TrackDetailsUiState(route)

    /** The player of the video preview, or `null` when the track has none. */
    val player: Player? = route.previewUrl?.let(playerFactory::create)

    private val _isPlaybackStarted = MutableStateFlow(false)

    /** Whether the video has started playing: the screen shows a spinner until it does. */
    val isPlaybackStarted: StateFlow<Boolean> = _isPlaybackStarted.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isPlaying) _isPlaybackStarted.value = true
        }
    }

    private var resumeOnStart = false

    init {
        player?.addListener(playerListener)
    }

    /** Resumes the video if [onStop] paused it. */
    fun onStart() {
        if (resumeOnStart) player?.play()
        resumeOnStart = false
    }

    /** Pauses the video while the screen isn't visible. */
    fun onStop() {
        val player = player ?: return
        resumeOnStart = player.playWhenReady
        player.pause()
    }

    override fun onCleared() {
        player?.removeListener(playerListener)
        player?.release()
    }

    @AssistedFactory
    interface Factory {
        fun create(route: TrackDetailsRoute): TrackDetailsViewModel
    }
}
