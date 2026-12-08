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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.molecule.PlayerBar
import com.example.radioapp.feature.radiolive.presentation.RadioLiveCoverImage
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

    AnimatedVisibility(
        visible = uiState.isVisible,
        modifier = modifier,
        enter = popIn,
        exit = popOut,
    ) {
        PlayerBar(
            title = uiState.title,
            description = uiState.description,
            program = uiState.program,
            programProgress = uiState.programProgress,
            isCarConnected = uiState.isCarConnected,
            cover = RadioLiveCoverImage,
            isPlaying = uiState.isPlaying,
            isLoading = uiState.isLoading,
            isExpanded = uiState.isExpanded,
            onClick = { viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded) },
            onPlayPauseClick = { viewModel.onHandleIntent(PlayerBarIntent.TogglePlayPause) },
            onCloseClick = { viewModel.onHandleIntent(PlayerBarIntent.Close) },
        )
    }
}
