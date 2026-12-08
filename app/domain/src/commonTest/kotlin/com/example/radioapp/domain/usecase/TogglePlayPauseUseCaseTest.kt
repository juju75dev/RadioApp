package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.PlayerMedia
import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TogglePlayPauseUseCaseTest {

    private class FakePlayerRepository(initial: Player = Player()) : PlayerRepository {
        val state = MutableStateFlow(initial)
        override val player: Flow<Player> = state

        var pauseCount = 0
        var resumeCount = 0
        var stopCount = 0
        val programRequests = mutableListOf<String>()
        var program: Result<Program?> = Result.success(null)

        override fun pause() {
            pauseCount++
        }

        override fun resume() {
            resumeCount++
        }

        override fun stop() {
            stopCount++
        }

        override suspend fun currentProgram(mediaId: String): Result<Program?> {
            programRequests += mediaId
            return program
        }
    }

    private val franceInter = PlayerMedia(id = "FRANCEINTER", title = "France Inter", subtitle = null, hasProgram = true)

    @Test
    fun `toggle pauses when playing`() = runTest {
        val repository = FakePlayerRepository(Player(franceInter, isPlaying = true))

        TogglePlayPauseUseCase(repository)()

        assertEquals(1, repository.pauseCount)
        assertEquals(0, repository.resumeCount)
    }

    @Test
    fun `toggle resumes when paused`() = runTest {
        val repository = FakePlayerRepository(Player(franceInter, isPlaying = false))

        TogglePlayPauseUseCase(repository)()

        assertEquals(0, repository.pauseCount)
        assertEquals(1, repository.resumeCount)
    }
}
