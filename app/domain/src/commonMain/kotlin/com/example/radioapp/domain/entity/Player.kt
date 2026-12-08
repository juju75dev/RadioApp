package com.example.radioapp.domain.entity

data class Player(
    val media: PlayerMedia? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
)

data class PlayerMedia(
    val id: String,
    val title: String,
    val subtitle: String?,
    val hasProgram: Boolean = false,
)
