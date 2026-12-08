package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.repository.PlayerRepository
import org.koin.core.annotation.Factory

@Factory
class GetPlayerProgramUseCase(
    private val repository: PlayerRepository,
) {
    suspend operator fun invoke(mediaId: String): Result<Program?> = repository.currentProgram(mediaId)
}
