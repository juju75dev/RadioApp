package com.example.radioapp.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.domain.entity.PlayerMedia
import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.usecase.GetPlayerProgramUseCase
import com.example.radioapp.domain.usecase.ObserveCarConnectionUseCase
import com.example.radioapp.domain.usecase.ObservePlayerUseCase
import com.example.radioapp.domain.usecase.StopPlayerUseCase
import com.example.radioapp.domain.usecase.TogglePlayPauseUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class PlayerBarViewModel(
    private val togglePlayPause: TogglePlayPauseUseCase,
    private val stopPlayer: StopPlayerUseCase,
    private val getPlayerProgram: GetPlayerProgramUseCase,
    observePlayer: ObservePlayerUseCase,
    observeCarConnection: ObserveCarConnectionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerBarUiState())
    val uiState: StateFlow<PlayerBarUiState> = _uiState.asStateFlow()

    init {
        val player = observePlayer()
        viewModelScope.launch {
            combine(
                player,
                player
                    .map { it.media }
                    .distinctUntilChangedBy { it?.id }
                    .flatMapLatest { media -> if (media == null) flowOf(null) else programUpdates(media) },
                observeCarConnection(),
            ) { state, program, isCarConnected -> Triple(state, program, isCarConnected) }
                .collect { (state, program, isCarConnected) ->
                    val media = state.media
                    val mediaProgram = program?.takeIf { media != null && it.mediaId == media.id }
                    _uiState.update { current ->
                        if (media == null) {
                            current.copy(isVisible = false, isCarConnected = isCarConnected)
                        } else {
                            current.copy(
                                isVisible = true,
                                isExpanded = current.isVisible && current.isExpanded,
                                title = media.title,
                                description = media.subtitle,
                                isPlaying = state.isPlaying,
                                isLoading = state.isBuffering,
                                program = mediaProgram?.title,
                                programProgress = mediaProgram?.progress,
                                isCarConnected = isCarConnected,
                            )
                        }
                    }
                }
        }
    }

    fun onHandleIntent(intent: PlayerBarIntent) {
        when (intent) {
            PlayerBarIntent.TogglePlayPause -> viewModelScope.launch { togglePlayPause() }
            PlayerBarIntent.ToggleExpanded -> _uiState.update { it.copy(isExpanded = !it.isExpanded) }
            PlayerBarIntent.Close -> stopPlayer()
        }
    }

    private fun programUpdates(media: PlayerMedia): Flow<MediaProgram?> = flow {
        emit(null)
        if (!media.hasProgram) return@flow
        var program: Program? = null
        var programAgeMillis = 0L
        var refreshInMillis = 0L
        while (true) {
            if (refreshInMillis <= 0) {
                getPlayerProgram(media.id).fold(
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
        const val PROGRAM_END_MARGIN_MILLIS = 5_000L
        const val MIN_REFRESH_MILLIS = 30_000L
        const val MAX_REFRESH_MILLIS = 600_000L
        const val NO_PROGRAM_REFRESH_MILLIS = 300_000L
        const val RETRY_AFTER_FAILURE_MILLIS = 60_000L
        const val PROGRESS_TICK_MILLIS = 1_000L
        const val PROGRESS_PRECISION = 1_000f
    }
}
