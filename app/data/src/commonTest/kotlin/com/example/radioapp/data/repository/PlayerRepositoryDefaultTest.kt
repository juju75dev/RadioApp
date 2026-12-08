package com.example.radioapp.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.PlaybackState
import com.example.radioapp.core.player.ProgramSource
import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.PlayerMedia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.example.radioapp.core.player.Program as PlayerProgram
import com.example.radioapp.domain.entity.Program as DomainProgram

class PlayerRepositoryDefaultTest {

    private class FakeAudioPlayer(initial: PlaybackState = PlaybackState()) : AudioPlayer {
        val mutableState = MutableStateFlow(initial)
        override val state: StateFlow<PlaybackState> = mutableState

        val calls = mutableListOf<String>()

        override fun play(media: PlayableMedia) {
            calls += "play"
        }

        override fun pause() {
            calls += "pause"
        }

        override fun resume() {
            calls += "resume"
        }

        override fun stop() {
            calls += "stop"
        }
    }

    private val franceInter = PlayableMedia(id = "FRANCEINTER", url = "https://stream/inter", title = "France Inter", subtitle = "Le direct")

    @Test
    fun `nothing is loaded while the engine is empty`() = runTest {
        assertEquals(Player(), PlayerRepositoryDefault(FakeAudioPlayer()).player.first())
    }

    @Test
    fun `exposes the loaded media and the playing state of the engine`() = runTest {
        val audioPlayer = FakeAudioPlayer(PlaybackState(franceInter, isPlaying = true, isBuffering = true))

        assertEquals(
            Player(PlayerMedia(id = "FRANCEINTER", title = "France Inter", subtitle = "Le direct", hasProgram = false), isPlaying = true, isBuffering = true),
            PlayerRepositoryDefault(audioPlayer).player.first(),
        )
    }

    @Test
    fun `a media with a program source has a program`() = runTest {
        val audioPlayer = FakeAudioPlayer(PlaybackState(franceInter.copy(programSource = { Result.success(null) })))

        assertTrue(PlayerRepositoryDefault(audioPlayer).player.first().media!!.hasProgram)
    }

    @Test
    fun `follows the engine`() = runTest {
        val audioPlayer = FakeAudioPlayer(PlaybackState(franceInter, isPlaying = true))
        val repository = PlayerRepositoryDefault(audioPlayer)

        audioPlayer.mutableState.value = PlaybackState()

        assertEquals(Player(), repository.player.first())
    }

    @Test
    fun `commands are sent to the engine`() {
        val audioPlayer = FakeAudioPlayer()
        val repository = PlayerRepositoryDefault(audioPlayer)

        repository.pause()
        repository.resume()
        repository.stop()

        assertEquals(listOf("pause", "resume", "stop"), audioPlayer.calls)
    }

    @Test
    fun `reads the program from the source of the loaded media`() = runTest {
        val source = ProgramSource { Result.success(PlayerProgram("La Grande Table", elapsedMillis = 1_000, endsInMillis = 2_000)) }
        val repository = PlayerRepositoryDefault(FakeAudioPlayer(PlaybackState(franceInter.copy(programSource = source))))

        assertEquals(
            Result.success(DomainProgram("La Grande Table", elapsedMillis = 1_000, endsInMillis = 2_000)),
            repository.currentProgram("FRANCEINTER"),
        )
    }

    @Test
    fun `propagates the failure of the source`() = runTest {
        val failure = IllegalStateException("offline")
        val repository = PlayerRepositoryDefault(FakeAudioPlayer(PlaybackState(franceInter.copy(programSource = { Result.failure(failure) }))))

        assertEquals(failure, repository.currentProgram("FRANCEINTER").exceptionOrNull())
    }

    @Test
    fun `no program for a media which is no longer loaded`() = runTest {
        var calls = 0
        val source = ProgramSource {
            calls++
            Result.success(PlayerProgram("La Grande Table"))
        }
        val repository = PlayerRepositoryDefault(FakeAudioPlayer(PlaybackState(franceInter.copy(programSource = source))))

        assertEquals(Result.success(null), repository.currentProgram("FIP"))
        assertEquals(0, calls)
    }

    @Test
    fun `no program for a media without source`() = runTest {
        val repository = PlayerRepositoryDefault(FakeAudioPlayer(PlaybackState(franceInter)))

        assertEquals(Result.success(null), repository.currentProgram("FRANCEINTER"))
    }
}
