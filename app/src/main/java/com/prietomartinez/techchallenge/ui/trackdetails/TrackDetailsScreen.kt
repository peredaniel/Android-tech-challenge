package com.prietomartinez.techchallenge.ui.trackdetails

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.prietomartinez.techchallenge.R
import com.prietomartinez.techchallenge.ui.components.ArtworkImage
import com.prietomartinez.techchallenge.ui.trackplayer.TrackPlayer

object TrackDetailsTestTags {
    const val INFORMATION = "trackInformation"
}

/** The details screen of [route]'s track, with its view model. */
@Composable
fun TrackDetailsScreen(
    route: TrackDetailsRoute,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TrackDetailsViewModel = hiltViewModel<TrackDetailsViewModel, TrackDetailsViewModel.Factory>(
        creationCallback = { factory -> factory.create(route) },
    ),
) {
    val isPlaybackStarted by viewModel.isPlaybackStarted.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.onStart()
        onStopOrDispose { viewModel.onStop() }
    }
    AllowRotationEffect()
    TrackDetailsScreen(
        state = viewModel.uiState,
        player = viewModel.player,
        isPlaybackStarted = isPlaybackStarted,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * The details screen: in portrait, the video above the track's information; in landscape, the video
 * alone, filling the screen with the system bars hidden.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(
    state: TrackDetailsUiState,
    player: Player?,
    isPlaybackStarted: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        HideSystemBarsEffect()
        TrackPlayer(
            previewUrl = state.previewUrl,
            player = player,
            isPlaybackStarted = isPlaybackStarted,
            modifier = modifier.fillMaxSize(),
        )
        return
    }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = state.trackName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.details_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            TrackPlayer(
                previewUrl = state.previewUrl,
                player = player,
                isPlaybackStarted = isPlaybackStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            )
            TrackInformation(
                state = state,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun TrackInformation(state: TrackDetailsUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.testTag(TrackDetailsTestTags.INFORMATION),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(5.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ArtworkImage(
                url = state.artworkUrl,
                modifier = Modifier
                    .size(60.dp)
                    .background(Color.White),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = state.trackName, style = MaterialTheme.typography.titleLarge)
                Text(text = state.artistName, style = MaterialTheme.typography.titleLarge)
            }
        }
        Text(text = stringResource(R.string.details_genre, state.trackGenre))
        Text(text = stringResource(R.string.details_country, state.trackCountry))
        Text(text = stringResource(R.string.details_release_date, state.releaseDate))
    }
}

/**
 * Lets the screen rotate while it's shown, like the iOS `OrientationController`: the activity is
 * locked to portrait in the manifest.
 */
@SuppressLint("SourceLockedOrientationActivity")
@Composable
private fun AllowRotationEffect() {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        // USER follows the sensor unless the user locked the rotation, and never turns a phone upside down.
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_USER
        onDispose {
            // Rotating recreates the activity, which keeps the requested orientation: restore it only
            // when leaving the screen.
            if (!activity.isChangingConfigurations) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
    }
}

/** Hides the status and navigation bars while it's in the composition. A swipe shows them for a moment. */
@Composable
private fun HideSystemBarsEffect() {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
    }
}
