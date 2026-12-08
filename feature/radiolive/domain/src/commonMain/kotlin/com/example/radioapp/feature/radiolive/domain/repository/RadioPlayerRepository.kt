package com.example.radioapp.feature.radiolive.domain.repository

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import kotlinx.coroutines.flow.Flow

interface RadioPlayerRepository {
    val player: Flow<RadioPlayer>

    /**
     * Joue le flux de [radio] ; remplace la radio en cours de lecture. [programSource] dit comment connaître son programme en cours,
     * pour que la barre de lecture l'affiche : le lecteur l'appelle quand il en a besoin. [artwork] : la pochette de la radio (octets
     * d'une image), affichée par le système (notification, écran verrouillé) ; `null` quand il n'y en a pas.
     */
    fun play(radio: Radio, programSource: ProgramSource? = null, artwork: ByteArray? = null)

    fun stop()
}
