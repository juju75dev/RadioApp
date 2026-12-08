package com.example.radioapp.presentation.player

data class PlayerBarUiState(
    val isVisible: Boolean = false,
    val title: String = "",
    val description: String? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isExpanded: Boolean = false,
    val program: String? = null,
    val programProgress: Float? = null,
    val isCarConnected: Boolean = false,
)
