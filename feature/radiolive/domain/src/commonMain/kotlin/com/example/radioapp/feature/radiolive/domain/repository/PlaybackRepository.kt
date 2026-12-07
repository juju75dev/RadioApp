package com.example.radioapp.feature.radiolive.domain.repository

import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayback
import kotlinx.coroutines.flow.Flow

/** Contrat défini par le domaine, implémenté par la couche `data` : ce que joue le lecteur. */
interface PlaybackRepository {
    /** Ce que joue le lecteur, mis à jour à chaque changement (aussi quand il est piloté depuis la notification ou Android Auto). */
    val playback: Flow<RadioPlayback>
}
