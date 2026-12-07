package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayback
import com.example.radioapp.feature.radiolive.domain.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import org.koin.core.annotation.Factory

/** Suit ce que joue le lecteur, quelle que soit l'origine de la commande (l'app, la notification, Android Auto). */
@Factory
class ObserveRadioPlaybackUseCase(
    private val repository: PlaybackRepository,
) {
    operator fun invoke(): Flow<RadioPlayback> = repository.playback
}
