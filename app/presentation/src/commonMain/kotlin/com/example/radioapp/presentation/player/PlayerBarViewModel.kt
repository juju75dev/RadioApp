package com.example.radioapp.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.core.player.AudioPlayer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel

data class PlayerBarUiState(
    val title: String,
    val description: String?,
    val isPlaying: Boolean,
    val isLoading: Boolean,
)

@KoinViewModel
class PlayerBarViewModel(
    private val audioPlayer: AudioPlayer,
) : ViewModel() {

    val uiState: StateFlow<PlayerBarUiState?> = audioPlayer.state
        .map { state ->
            state.media?.let { PlayerBarUiState(
                title = it.title,
                description = it.subtitle,
                isPlaying = state.isPlaying,
                isLoading = state.isBuffering,
            ) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    fun onPlayPauseClick() {
        if (audioPlayer.state.value.isPlaying) audioPlayer.pause() else audioPlayer.resume()
    }

    fun onCloseClick() = audioPlayer.stop()

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
