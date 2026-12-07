package com.example.radioapp.presentation.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.molecule.PlayerBar
import org.koin.compose.viewmodel.koinViewModel

private val PopOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
private const val POP_IN_INITIAL_SCALE = 0.6f
private const val POP_OUT_TARGET_SCALE = 0.8f
private const val POP_OUT_DURATION_MILLIS = 150
private val popIn = scaleIn(
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    initialScale = POP_IN_INITIAL_SCALE,
    transformOrigin = PopOrigin,
) + fadeIn()

private val popOut = scaleOut(
    animationSpec = tween(POP_OUT_DURATION_MILLIS),
    targetScale = POP_OUT_TARGET_SCALE,
    transformOrigin = PopOrigin,
) + fadeOut(tween(POP_OUT_DURATION_MILLIS))

@Composable
fun AppPlayerBar(
    modifier: Modifier = Modifier,
    viewModel: PlayerBarViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Quand le média s'arrête, l'état passe à `null` alors que l'animation de sortie tourne encore : on garde le dernier
    // état affiché pour que la barre conserve son contenu pendant qu'elle rétrécit (mis à jour après la composition, sans
    // la relancer).
    val lastState = remember { LastState() }
    SideEffect { uiState?.let { lastState.value = it } }
    val state = uiState ?: lastState.value

    AnimatedVisibility(
        visible = uiState != null,
        modifier = modifier,
        enter = popIn,
        exit = popOut,
    ) {
        if (state != null) {
            PlayerBar(
                title = state.title,
                description = state.description,
                program = state.program,
                programProgress = state.programProgress,
                isPlaying = state.isPlaying,
                isLoading = state.isLoading,
                isExpanded = state.isExpanded,
                onClick = viewModel::onBarClick,
                onPlayPauseClick = viewModel::onPlayPauseClick,
                onCloseClick = viewModel::onCloseClick,
            )
        }
    }
}

/** Dernier état non nul affiché : un simple conteneur, qui ne déclenche aucune recomposition quand on l'écrit. */
private class LastState {
    var value: PlayerBarUiState? = null
}
