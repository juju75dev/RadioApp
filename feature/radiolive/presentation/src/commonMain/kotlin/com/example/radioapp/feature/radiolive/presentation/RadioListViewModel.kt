package com.example.radioapp.feature.radiolive.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.usecase.GetCurrentProgramUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.ObserveRadioPlaybackUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.PlayRadioUseCase
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class RadioListUiState(
    val radios: ImmutableList<Radio> = persistentListOf(),
    val isLoading: Boolean = false,
    /** Le dernier chargement a échoué (effacé au chargement suivant) : l'écran propose de réessayer. */
    val hasError: Boolean = false,
    /** La radio chargée dans le lecteur (`Radio.id`) : sa carte affiche l'icône de lecture ; `null` si rien n'est chargé. */
    val playingRadioId: String? = null,
    /** Le son de [playingRadioId] sort : l'icône est animée (figée en pause ou pendant le chargement). */
    val isPlaying: Boolean = false,
)

@KoinViewModel
internal class RadioListViewModel(
    private val getRadiosUseCase: GetRadiosUseCase,
    private val playRadioUseCase: PlayRadioUseCase,
    private val getCurrentProgramUseCase: GetCurrentProgramUseCase,
    observeRadioPlaybackUseCase: ObserveRadioPlaybackUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RadioListUiState())
    val uiState: StateFlow<RadioListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeRadioPlaybackUseCase().collect { playback ->
                _uiState.update { it.copy(playingRadioId = playback.radioId, isPlaying = playback.isPlaying) }
            }
        }
    }

    fun onHandleIntent(intent: RadioListIntent) {
        when (intent) {
            RadioListIntent.LoadRadios -> loadRadios()
            is RadioListIntent.PlayRadio -> playRadio(intent.radio, intent.artwork)
        }
    }

    /**
     * Lance la lecture de la radio touchée, avec de quoi connaître son programme en cours : la barre de lecture (globale, qui ne
     * connaît pas cette feature) l'appelle pour l'afficher.
     */
    private fun playRadio(radio: Radio, artwork: ByteArray?) {
        playRadioUseCase(radio, ProgramSource { getCurrentProgramUseCase(radio.id) }, artwork)
    }

    private fun loadRadios() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            getRadiosUseCase()
                .onSuccess { radios -> _uiState.update { it.copy(radios = radios.toImmutableList()) } }
                .onFailure { _uiState.update { it.copy(hasError = true) } }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
