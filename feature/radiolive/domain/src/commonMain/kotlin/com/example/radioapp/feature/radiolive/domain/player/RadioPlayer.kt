package com.example.radioapp.feature.radiolive.domain.player

import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import com.example.radioapp.feature.radiolive.domain.entity.Radio

/**
 * Lecteur de radio en direct. Contrat défini par le domaine, implémenté par chaque plateforme
 * (Media3 sur Android, AVPlayer sur iOS) : la lecture continue quand l'app passe en arrière-plan.
 */
interface RadioPlayer {
    /**
     * Joue le flux de [radio] ; remplace la radio en cours de lecture. [programSource] dit comment connaître son programme en cours,
     * pour que la barre de lecture l'affiche : le lecteur l'appelle quand il en a besoin.
     */
    fun play(radio: Radio, programSource: ProgramSource? = null)

    fun stop()
}

/** Comment obtenir le programme en cours d'une radio : `success(null)` quand elle n'en a pas, un échec pour une erreur réseau. */
fun interface ProgramSource {
    suspend fun current(): Result<RadioProgram?>
}
