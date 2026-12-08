package com.example.radioapp.feature.radiolive.presentation.component

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.atom.DSCard
import com.example.radioapp.core.designsystem.atom.PlayingIndicator
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.presentation.RadioListUiState

@Composable
internal fun RadioItem(radio: Radio, uiState: RadioListUiState, onRadioClick: (Radio) -> Unit, modifier: Modifier = Modifier) {
    val isCurrent = uiState.playingRadioId == radio.id
    val isPlaying = isCurrent && uiState.isPlaying
    DSCard(
        title = radio.title,
        description = radio.baseline,
        onClick = { onRadioClick(radio) },
        trailing = if (isCurrent) ({ PlayingIndicator(isPlaying = isPlaying) }) else null,
        modifier = modifier,
        isSelected = isCurrent,
    )
}

private val franceInter = Radio(id = "FRANCEINTER", title = "France Inter", baseline = "Le direct de France Inter", liveStream = "")

@LightDarkPreview
@Composable
fun RadioItemPreview() {
    RadioTheme {
        RadioItem(radio = franceInter, uiState = RadioListUiState(), onRadioClick = {}, modifier = Modifier.padding(Spacing.medium))
    }
}

@LightDarkPreview
@Composable
fun RadioItemWithoutBaselinePreview() {
    RadioTheme {
        RadioItem(
            radio = franceInter.copy(title = "ICI RCFM", baseline = null),
            uiState = RadioListUiState(),
            onRadioClick = {},
            modifier = Modifier.padding(Spacing.medium),
        )
    }
}

@LightDarkPreview
@Composable
fun RadioItemPlayingPreview() {
    RadioTheme {
        RadioItem(
            radio = franceInter,
            uiState = RadioListUiState(playingRadioId = franceInter.id, isPlaying = true),
            onRadioClick = {},
            modifier = Modifier.padding(Spacing.medium),
        )
    }
}

@LightDarkPreview
@Composable
fun RadioItemPausedPreview() {
    RadioTheme {
        RadioItem(
            radio = franceInter,
            uiState = RadioListUiState(playingRadioId = franceInter.id, isPlaying = false),
            onRadioClick = {},
            modifier = Modifier.padding(Spacing.medium),
        )
    }
}
