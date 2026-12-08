package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import org.koin.core.annotation.Factory

@Factory
class PlayRadioUseCase(
    private val repository: RadioPlayerRepository,
) {
    operator fun invoke(radio: Radio, programSource: ProgramSource? = null, artwork: ByteArray? = null) =
        repository.play(radio, programSource, artwork)
}
