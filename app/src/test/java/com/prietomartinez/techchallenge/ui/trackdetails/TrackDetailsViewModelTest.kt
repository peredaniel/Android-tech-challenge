package com.prietomartinez.techchallenge.ui.trackdetails

import androidx.lifecycle.viewmodel.testing.viewModelScenario
import androidx.media3.common.Player
import com.prietomartinez.techchallenge.model.Artist
import com.prietomartinez.techchallenge.testing.TestData
import com.prietomartinez.techchallenge.ui.trackplayer.TrackPlayerFactory
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.junit.Test

class TrackDetailsViewModelTest {
    private val player = mockk<Player>(relaxed = true)
    private val listener = slot<Player.Listener>()
    private val requestedUrls = mutableListOf<String>()
    private val playerFactory = TrackPlayerFactory { previewUrl ->
        requestedUrls += previewUrl
        player
    }

    init {
        every { player.addListener(capture(listener)) } returns Unit
    }

    private fun scenario(route: TrackDetailsRoute = TestData.track(id = 1).toDetailsRoute()) =
        viewModelScenario { TrackDetailsViewModel(route, playerFactory) }

    @Test
    fun `the details of a track`() {
        val track = TestData.track(id = 1, artist = Artist(id = 1, name = "The Beatles"), name = "Lady Madonna")

        scenario(track.toDetailsRoute()).use {
            assertEquals("Lady Madonna", it.viewModel.uiState.trackName)
            assertEquals("The Beatles", it.viewModel.uiState.artistName)
        }
    }

    @Test
    fun `a track with a preview gets a player for it`() {
        scenario().use {
            assertSame(player, it.viewModel.player)
            assertEquals(listOf("https://example.com/1.m4v"), requestedUrls)
        }
    }

    @Test
    fun `a track without a preview has no player`() {
        scenario(TestData.track(id = 1, previewUrl = null).toDetailsRoute()).use {
            assertNull(it.viewModel.player)
            assertTrue(requestedUrls.isEmpty())
        }
    }

    @Test
    fun `the playback starts when the player starts playing`() {
        scenario().use {
            assertFalse(it.viewModel.isPlaybackStarted.value)

            listener.captured.onIsPlayingChanged(true)
            assertTrue(it.viewModel.isPlaybackStarted.value)

            // The spinner doesn't come back when the video pauses or ends.
            listener.captured.onIsPlayingChanged(false)
            assertTrue(it.viewModel.isPlaybackStarted.value)
        }
    }

    @Test
    fun `stopping pauses the video and starting resumes it`() {
        every { player.playWhenReady } returns true

        scenario().use {
            it.viewModel.onStop()
            verify { player.pause() }

            it.viewModel.onStart()
            verify { player.play() }
        }
    }

    @Test
    fun `starting doesn't resume a video that was already paused`() {
        every { player.playWhenReady } returns false

        scenario().use {
            it.viewModel.onStart()
            it.viewModel.onStop()
            it.viewModel.onStart()

            verify(exactly = 0) { player.play() }
        }
    }

    @Test
    fun `clearing the view model releases the player`() {
        val scenario = scenario()
        // The scenario creates the view model when it's first read.
        assertSame(player, scenario.viewModel.player)
        verify(exactly = 0) { player.release() }

        scenario.close()

        verify { player.removeListener(listener.captured) }
        verify { player.release() }
    }
}
