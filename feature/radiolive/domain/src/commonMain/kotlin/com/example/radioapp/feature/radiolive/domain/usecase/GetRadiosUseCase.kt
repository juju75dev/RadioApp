package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import org.koin.core.annotation.Factory

@Factory
class GetRadiosUseCase(
    private val repository: RadioLiveRepository
) {
    suspend operator fun invoke(): Result<List<Radio>> = repository.getRadios()
}
