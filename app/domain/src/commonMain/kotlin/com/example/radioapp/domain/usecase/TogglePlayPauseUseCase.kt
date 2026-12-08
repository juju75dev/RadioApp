package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

@Factory
class TogglePlayPauseUseCase(
    private val repository: PlayerRepository,
) {
    suspend operator fun invoke() {
        if (repository.player.first().isPlaying) repository.pause() else repository.resume()
    }
}
