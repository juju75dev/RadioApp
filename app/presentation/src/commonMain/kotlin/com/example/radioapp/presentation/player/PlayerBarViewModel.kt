package com.example.radioapp.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.Program
import com.example.radioapp.domain.usecase.ObserveCarConnectionUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.math.roundToInt

data class PlayerBarUiState(
    val title: String,
    val description: String?,
    val isPlaying: Boolean,
    val isLoading: Boolean,
    val isExpanded: Boolean,
    val program: String? = null,
    val programProgress: Float? = null,
    val isCarConnected: Boolean = false,
)

@KoinViewModel
class PlayerBarViewModel(
    private val audioPlayer: AudioPlayer,
    observeCarConnection: ObserveCarConnectionUseCase,
) : ViewModel() {

    private val isExpanded = MutableStateFlow(false)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val program: Flow<MediaProgram?> = audioPlayer.state
        .map { it.media }
        .distinctUntilChangedBy { it?.id }
        .flatMapLatest { media -> if (media == null) flowOf(null) else programUpdates(media) }

    val uiState: StateFlow<PlayerBarUiState?> = combine(
        audioPlayer.state,
        isExpanded,
        program,
        observeCarConnection(),
    ) { state, expanded, program, isCarConnected ->
        state.media?.let {
            PlayerBarUiState(
                title = it.title,
                description = it.subtitle,
                isPlaying = state.isPlaying,
                isLoading = state.isBuffering,
                isExpanded = expanded,
                program = program?.takeIf { p -> p.mediaId == it.id }?.title,
                programProgress = program?.takeIf { p -> p.mediaId == it.id }?.progress,
                isCarConnected = isCarConnected,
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

    fun onHandleIntent(intent: PlayerBarIntent) {
        when (intent) {
            PlayerBarIntent.TogglePlayPause -> togglePlayPause()
            PlayerBarIntent.ToggleExpanded -> isExpanded.update { !it }
            PlayerBarIntent.Close -> audioPlayer.stop()
        }
    }

    private fun togglePlayPause() {
        if (audioPlayer.state.value.isPlaying) audioPlayer.pause() else audioPlayer.resume()
    }

    private fun programUpdates(media: PlayableMedia): Flow<MediaProgram?> = flow {
        emit(null)
        val source = media.programSource ?: return@flow
        var program: Program? = null
        var programAgeMillis = 0L
        var refreshInMillis = 0L
        while (true) {
            if (refreshInMillis <= 0) {
                source.current().fold(
                    onSuccess = { fetched ->
                        program = fetched
                        programAgeMillis = 0L
                        refreshInMillis = refreshDelayMillis(fetched)
                    },
                    onFailure = { refreshInMillis = RETRY_AFTER_FAILURE_MILLIS },
                )
            }
            emit(program?.let { MediaProgram(media.id, it.title, progressAt(it, programAgeMillis)) })
            delay(PROGRESS_TICK_MILLIS)
            programAgeMillis += PROGRESS_TICK_MILLIS
            refreshInMillis -= PROGRESS_TICK_MILLIS
        }
    }

    private fun progressAt(program: Program, ageMillis: Long): Float? {
        val elapsed = program.elapsedMillis ?: return null
        val endsIn = program.endsInMillis ?: return null
        val total = elapsed + endsIn
        if (total <= 0) return null
        val fraction = ((elapsed + ageMillis).toFloat() / total).coerceIn(0f, 1f)
        return (fraction * PROGRESS_PRECISION).roundToInt() / PROGRESS_PRECISION
    }

    private fun refreshDelayMillis(program: Program?): Long {
        val endsInMillis = program?.endsInMillis ?: return NO_PROGRAM_REFRESH_MILLIS
        return (endsInMillis + PROGRAM_END_MARGIN_MILLIS).coerceIn(MIN_REFRESH_MILLIS, MAX_REFRESH_MILLIS)
    }

    private data class MediaProgram(val mediaId: String, val title: String, val progress: Float?)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L

        const val PROGRAM_END_MARGIN_MILLIS = 5_000L
        const val MIN_REFRESH_MILLIS = 30_000L
        const val MAX_REFRESH_MILLIS = 600_000L
        const val NO_PROGRAM_REFRESH_MILLIS = 300_000L
        const val RETRY_AFTER_FAILURE_MILLIS = 60_000L
        const val PROGRESS_TICK_MILLIS = 1_000L
        const val PROGRESS_PRECISION = 1_000f
    }
}
