package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObserveRadioPlayerUseCase(
    private val repository: RadioPlayerRepository,
) {
    operator fun invoke(): Flow<RadioPlayer> = repository.player
}
