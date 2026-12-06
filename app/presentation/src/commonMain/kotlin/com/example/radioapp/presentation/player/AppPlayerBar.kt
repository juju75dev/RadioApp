package com.example.radioapp.presentation.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.atom.PlayerBar
import org.koin.compose.viewmodel.koinViewModel

/** Barre de lecture globale : n'affiche rien tant qu'aucun média n'est chargé dans le moteur de lecture. */
@Composable
fun AppPlayerBar(
    modifier: Modifier = Modifier,
    viewModel: PlayerBarViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState?.let { state ->
        PlayerBar(
            title = state.title,
            description = state.description,
            isPlaying = state.isPlaying,
            isLoading = state.isLoading,
            isExpanded = state.isExpanded,
            onClick = viewModel::onBarClick,
            onPlayPauseClick = viewModel::onPlayPauseClick,
            onCloseClick = viewModel::onCloseClick,
            modifier = modifier,
        )
    }
}
