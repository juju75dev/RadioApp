package com.example.radioapp.feature.radiolive.presentation

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class RadioListUiState(
    val radios: ImmutableList<Radio> = persistentListOf(),
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
    val playingRadioId: String? = null,
    val isPlaying: Boolean = false,
)
