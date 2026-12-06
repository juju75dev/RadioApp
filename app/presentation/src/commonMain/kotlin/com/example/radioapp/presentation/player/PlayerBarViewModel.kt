package com.example.radioapp.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.core.player.AudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class PlayerBarUiState(
    val title: String,
    val description: String?,
    val isPlaying: Boolean,
    val isLoading: Boolean,
    val isExpanded: Boolean,
)

@KoinViewModel
class PlayerBarViewModel(
    private val audioPlayer: AudioPlayer,
) : ViewModel() {

    private val isExpanded = MutableStateFlow(false)

    val uiState: StateFlow<PlayerBarUiState?> = combine(audioPlayer.state, isExpanded) { state, expanded ->
        state.media?.let {
            PlayerBarUiState(
                title = it.title,
                description = it.subtitle,
                isPlaying = state.isPlaying,
                isLoading = state.isBuffering,
                isExpanded = expanded,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    init {
        viewModelScope.launch {
            audioPlayer.state
                .map { it.media == null }
                .distinctUntilChanged()
                .filter { it }
                .collect { isExpanded.value = false }
        }
    }

    fun onPlayPauseClick() {
        if (audioPlayer.state.value.isPlaying) audioPlayer.pause() else audioPlayer.resume()
    }

    fun onBarClick() = isExpanded.update { !it }

    fun onCloseClick() = audioPlayer.stop()

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
