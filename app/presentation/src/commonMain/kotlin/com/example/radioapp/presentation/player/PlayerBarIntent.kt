package com.example.radioapp.presentation.player

sealed interface PlayerBarIntent {
    data object TogglePlayPause : PlayerBarIntent
    data object ToggleExpanded : PlayerBarIntent
    data object Close : PlayerBarIntent
}
