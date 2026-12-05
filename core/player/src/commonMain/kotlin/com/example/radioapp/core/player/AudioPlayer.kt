package com.example.radioapp.core.player

interface AudioPlayer {
    fun play(media: PlayableMedia)

    fun stop()
}

data class PlayableMedia(
    val id: String,
    val url: String,
    val title: String,
    val subtitle: String?,
)
