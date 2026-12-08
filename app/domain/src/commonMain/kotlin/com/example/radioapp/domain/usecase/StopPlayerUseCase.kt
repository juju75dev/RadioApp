package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.repository.PlayerRepository
import org.koin.core.annotation.Factory

@Factory
class StopPlayerUseCase(
    private val repository: PlayerRepository,
) {
    operator fun invoke() = repository.stop()
}
