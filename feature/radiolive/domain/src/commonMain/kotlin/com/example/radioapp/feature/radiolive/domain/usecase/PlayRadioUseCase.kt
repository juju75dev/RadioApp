package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.player.RadioPlayer
import org.koin.core.annotation.Factory

@Factory
class PlayRadioUseCase(
    private val player: RadioPlayer,
) {
    operator fun invoke(radio: Radio, programSource: ProgramSource? = null, artwork: ByteArray? = null) =
        player.play(radio, programSource, artwork)
}
