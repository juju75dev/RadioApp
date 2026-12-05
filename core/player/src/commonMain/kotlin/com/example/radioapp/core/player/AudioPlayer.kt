package com.example.radioapp.core.player

import kotlinx.coroutines.flow.StateFlow

interface AudioPlayer {
    val state: StateFlow<PlaybackState>

    fun play(media: PlayableMedia)

    fun pause()

    fun resume()

    fun stop()
}

data class PlaybackState(
    val media: PlayableMedia? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
)

data class PlayableMedia(
    val id: String,
    val url: String,
    val title: String,
    val subtitle: String?,
)
