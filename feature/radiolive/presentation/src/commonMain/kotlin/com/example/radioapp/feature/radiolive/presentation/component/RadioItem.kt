package com.example.radioapp.feature.radiolive.presentation.component

import androidx.compose.runtime.Composable
import com.example.radioapp.core.designsystem.atom.DSCard
import com.example.radioapp.core.designsystem.atom.PlayingIndicator
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.presentation.RadioListUiState

@Composable
internal fun RadioItem(radio: Radio, uiState: RadioListUiState, onRadioClick: (Radio) -> Unit) {
    val isCurrent = uiState.playingRadioId == radio.id
    val isPlaying = isCurrent && uiState.isPlaying
    DSCard(
        title = radio.title,
        description = radio.baseline,
        onClick = { onRadioClick(radio) },
        trailing = if (isCurrent) ({ PlayingIndicator(isPlaying = isPlaying) }) else null,
        isSelected = isCurrent,
    )
}
