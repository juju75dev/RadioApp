package com.example.radioapp.core.designsystem.atom

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.token.PlayingIndicatorTokens as Tokens

/**
 * Égaliseur animé : des barres qui montent et descendent tant que [isPlaying] est vrai, figées sinon.
 * Purement décoratif (pas de description) : le bouton lecture/pause porte déjà le sens pour l'accessibilité.
 * Dimensions et rythme : [Tokens].
 */
@Composable
fun PlayingIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    if (isPlaying) {
        AnimatedBars(color, modifier)
    } else {
        // Pas de transition infinie à l'arrêt : l'animation n'existe que pendant la lecture.
        Bars(color, modifier) { index -> Tokens.restFractions[index] }
    }
}

@Composable
private fun AnimatedBars(color: Color, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "PlayingIndicator")
    val fractions = Tokens.restFractions.indices.map { index ->
        transition.animateFloat(
            initialValue = Tokens.minAnimatedFraction,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(Tokens.durationsMillis[index], easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(Tokens.startOffsetsMillis[index], StartOffsetType.FastForward),
            ),
            label = "bar$index",
        )
    }
    // La valeur n'est lue que pendant le dessin : l'animation ne recompose pas à chaque image.
    Bars(color, modifier) { index -> fractions[index].value }
}

@Composable
private fun Bars(color: Color, modifier: Modifier, fractionOf: (index: Int) -> Float) {
    val barCount = Tokens.restFractions.size
    val width = Tokens.barWidth * barCount + Tokens.barSpacing * (barCount - 1)
    Canvas(modifier.size(width, Tokens.height)) {
        val barWidth = Tokens.barWidth.toPx()
        val step = barWidth + Tokens.barSpacing.toPx()
        repeat(barCount) { index ->
            val barHeight = size.height * fractionOf(index)
            drawRect(
                color = color,
                topLeft = Offset(x = index * step, y = size.height - barHeight),
                size = Size(barWidth, barHeight),
            )
        }
    }
}

@Preview
@Composable
fun PlayingIndicatorPlayingPreview() {
    RadioTheme {
        PlayingIndicator(isPlaying = true, modifier = Modifier.padding(8.dp))
    }
}

@Preview
@Composable
fun PlayingIndicatorPausedPreview() {
    RadioTheme {
        PlayingIndicator(isPlaying = false, modifier = Modifier.padding(8.dp))
    }
}
