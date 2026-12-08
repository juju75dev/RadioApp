package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetPlayerProgramUseCaseTest {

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
    fun `gets the program of the media from the repository`() = runTest {
        val repository = FakePlayerRepository().apply { program = Result.success(Program("La Grande Table")) }

        val program = GetPlayerProgramUseCase(repository)("FRANCEINTER")

        assertEquals(Result.success(Program("La Grande Table")), program)
        assertEquals(listOf("FRANCEINTER"), repository.programRequests)
    }
}
