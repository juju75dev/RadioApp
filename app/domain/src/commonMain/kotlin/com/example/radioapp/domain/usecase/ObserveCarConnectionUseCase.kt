package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.repository.CarConnectionRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

@Factory
class ObserveCarConnectionUseCase(
    private val repository: CarConnectionRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.isConnected
}
