package com.example.radioapp.feature.radiolive.data.player

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.PlaybackState
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RadioPlayerImplTest {

    private class FakeAudioPlayer : AudioPlayer {
        val played = mutableListOf<PlayableMedia>()
        var stopped = false

        override val state: StateFlow<PlaybackState> = MutableStateFlow(PlaybackState())

        override fun play(media: PlayableMedia) {
            played += media
        }

        override fun pause() = Unit

        override fun resume() = Unit

        override fun stop() {
            stopped = true
        }
    }

    @Test
    fun `plays the radio stream with its title and baseline`() {
        val audioPlayer = FakeAudioPlayer()
        val radio = Radio(
            id = "FRANCEINTER",
            title = "France Inter",
            baseline = "Le direct de France Inter",
            liveStream = "https://icecast.radiofrance.fr/franceinter-midfi.mp3?id=openapi",
        )

        RadioPlayerImpl(audioPlayer).play(radio)

        assertEquals(
            listOf(
                PlayableMedia(
                    id = "FRANCEINTER",
                    url = "https://icecast.radiofrance.fr/franceinter-midfi.mp3?id=openapi",
                    title = "France Inter",
                    subtitle = "Le direct de France Inter",
                ),
            ),
            audioPlayer.played,
        )
    }

    @Test
    fun `stop stops the audio player`() {
        val audioPlayer = FakeAudioPlayer()

        RadioPlayerImpl(audioPlayer).stop()

        assertTrue(audioPlayer.stopped)
    }
}
