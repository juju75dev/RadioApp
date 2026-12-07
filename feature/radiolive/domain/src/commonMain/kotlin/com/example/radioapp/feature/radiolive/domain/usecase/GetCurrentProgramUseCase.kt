package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import com.example.radioapp.feature.radiolive.domain.repository.ProgramRepository
import org.koin.core.annotation.Factory

@Factory
class GetCurrentProgramUseCase(
    private val repository: ProgramRepository,
) {
    suspend operator fun invoke(radioId: String): Result<RadioProgram?> = repository.currentProgram(radioId)
}
