package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.PlaybackState
import com.example.radioapp.core.player.Program
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import kotlinx.coroutines.test.runTest
import kotlin.test.assertNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RadioPlayerRepositoryDefaultTest {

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

        RadioPlayerRepositoryDefault(audioPlayer).play(radio)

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

        RadioPlayerRepositoryDefault(audioPlayer).stop()

        assertTrue(audioPlayer.stopped)
    }

    private val franceInter = Radio(id = "FRANCEINTER", title = "France Inter", baseline = null, liveStream = "https://stream")

    @Test
    fun `a radio played without program source has none`() {
        val audioPlayer = FakeAudioPlayer()

        RadioPlayerRepositoryDefault(audioPlayer).play(franceInter)

        assertNull(audioPlayer.played.single().programSource)
    }

    @Test
    fun `hands the program of the radio to the audio player`() = runTest {
        val audioPlayer = FakeAudioPlayer()
        val source = ProgramSource { Result.success(RadioProgram("La Grande Table", elapsedMillis = 60_000, endsInMillis = 120_000)) }

        RadioPlayerRepositoryDefault(audioPlayer).play(franceInter, source)

        val program = audioPlayer.played.single().programSource?.current()?.getOrThrow()
        assertEquals(Program("La Grande Table", elapsedMillis = 60_000, endsInMillis = 120_000), program)
    }

    @Test
    fun `passes on a radio without program and a failure`() = runTest {
        val noProgram = FakeAudioPlayer().apply {
            RadioPlayerRepositoryDefault(this).play(franceInter, ProgramSource { Result.success(null) })
        }
        val failure = IllegalStateException("offline")
        val failing = FakeAudioPlayer().apply {
            RadioPlayerRepositoryDefault(this).play(franceInter, ProgramSource { Result.failure(failure) })
        }

        assertNull(noProgram.played.single().programSource?.current()?.getOrThrow())
        assertEquals(failure, failing.played.single().programSource?.current()?.exceptionOrNull())
    }

    @Test
    fun `hands the artwork to the audio player`() {
        val audioPlayer = FakeAudioPlayer()
        val artwork = byteArrayOf(1, 2, 3)

        RadioPlayerRepositoryDefault(audioPlayer).play(franceInter, programSource = null, artwork = artwork)

        assertSame(artwork, audioPlayer.played.single().artwork)
    }

    @Test
    fun `a radio played without artwork has none`() {
        val audioPlayer = FakeAudioPlayer()

        RadioPlayerRepositoryDefault(audioPlayer).play(franceInter)

        assertNull(audioPlayer.played.single().artwork)
    }
}
