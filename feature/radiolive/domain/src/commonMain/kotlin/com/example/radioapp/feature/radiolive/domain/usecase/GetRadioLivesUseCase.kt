package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioLive
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class GetRadioLivesUseCase(
    private val repository: RadioLiveRepository
) {
    operator fun invoke(): Flow<List<RadioLive>> = repository.observeRadioLives()
}
