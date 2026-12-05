package com.example.radioapp.feature.radiolive.domain.player

import com.example.radioapp.feature.radiolive.domain.entity.Radio

/**
 * Lecteur de radio en direct. Contrat défini par le domaine, implémenté par chaque plateforme
 * (Media3 sur Android, AVPlayer sur iOS) : la lecture continue quand l'app passe en arrière-plan.
 */
interface RadioPlayer {
    /** Joue le flux de [radio] ; remplace la radio en cours de lecture. */
    fun play(radio: Radio)

    fun stop()
}
