package com.example.radioapp.feature.radiolive.domain.repository

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import kotlinx.coroutines.flow.Flow

interface RadioPlayerRepository {
    val player: Flow<RadioPlayer>

    fun play(radio: Radio, artwork: ByteArray? = null)

    fun stop()
}
