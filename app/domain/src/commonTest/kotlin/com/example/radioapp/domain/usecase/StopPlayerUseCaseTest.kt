package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals

class StopPlayerUseCaseTest {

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

    @Test
    fun `stop stops the player`() {
        val repository = FakePlayerRepository()

        StopPlayerUseCase(repository)()

        assertEquals(1, repository.stopCount)
    }
}
