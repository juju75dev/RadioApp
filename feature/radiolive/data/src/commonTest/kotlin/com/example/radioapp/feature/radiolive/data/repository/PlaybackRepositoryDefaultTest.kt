package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.PlaybackState
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PlaybackRepositoryDefaultTest {

    private class FakeAudioPlayer(initial: PlaybackState = PlaybackState()) : AudioPlayer {
        val mutableState = MutableStateFlow(initial)
        override val state: StateFlow<PlaybackState> = mutableState

        override fun play(media: PlayableMedia) = Unit

        override fun pause() = Unit

        override fun resume() = Unit

        override fun stop() = Unit
    }

    private val media = PlayableMedia(id = "FRANCEINTER", url = "", title = "France Inter", subtitle = null)

    @Test
    fun `nothing is playing when no media is loaded`() = runTest {
        val repository = PlaybackRepositoryDefault(FakeAudioPlayer())

        assertEquals(RadioPlayback(radioId = null, isPlaying = false), repository.playback.first())
    }

    @Test
    fun `reports the loaded radio as playing once the sound is out`() = runTest {
        val repository = PlaybackRepositoryDefault(FakeAudioPlayer(PlaybackState(media, isPlaying = true)))

        assertEquals(RadioPlayback("FRANCEINTER", isPlaying = true), repository.playback.first())
    }

    @Test
    fun `a radio that is buffering or paused is loaded but not playing`() = runTest {
        val buffering = PlaybackRepositoryDefault(FakeAudioPlayer(PlaybackState(media, isPlaying = true, isBuffering = true)))
        val paused = PlaybackRepositoryDefault(FakeAudioPlayer(PlaybackState(media, isPlaying = false)))

        assertEquals(RadioPlayback("FRANCEINTER", isPlaying = false), buffering.playback.first())
        assertEquals(RadioPlayback("FRANCEINTER", isPlaying = false), paused.playback.first())
    }

    @Test
    fun `follows the audio player`() = runTest {
        val audioPlayer = FakeAudioPlayer()
        val repository = PlaybackRepositoryDefault(audioPlayer)

        audioPlayer.mutableState.value = PlaybackState(media, isPlaying = true)

        assertEquals(RadioPlayback("FRANCEINTER", isPlaying = true), repository.playback.first())
    }
}
