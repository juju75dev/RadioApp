package com.example.radioapp.feature.radiolive.domain.repository

import com.example.radioapp.feature.radiolive.domain.entity.RadioLive
import kotlinx.coroutines.flow.Flow

interface RadioLiveRepository {
    fun observeRadioLives(): Flow<List<RadioLive>>
}
