package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObservePlayerUseCase(
    private val repository: PlayerRepository,
) {
    operator fun invoke(): Flow<Player> = repository.player
}
