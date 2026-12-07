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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Sizing
import com.example.radioapp.core.designsystem.token.dimensions.Spacing

private val restFractions = listOf(0.4f, 0.7f, 0.5f)
private const val MIN_ANIMATED_FRACTION = 0.3f
private val durationsMillis = listOf(450, 600, 520)
private val startOffsetsMillis = listOf(0, 200, 350)

@Composable
fun PlayingIndicator(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    if (isPlaying) {
        AnimatedBars(color, modifier)
    } else {
        Bars(color, modifier) { index -> restFractions[index] }
    }
}

@Composable
private fun AnimatedBars(color: Color, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "PlayingIndicator")
    val fractions = restFractions.indices.map { index ->
        transition.animateFloat(
            initialValue = MIN_ANIMATED_FRACTION,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationsMillis[index], easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(startOffsetsMillis[index], StartOffsetType.FastForward),
            ),
            label = "bar$index",
        )
    }
    Bars(color, modifier) { index -> fractions[index].value }
}

@Composable
private fun Bars(color: Color, modifier: Modifier, fractionOf: (index: Int) -> Float) {
    val barCount = restFractions.size
    val width = Sizing.xxSmall * barCount + Spacing.xSmall * (barCount - 1)
    Canvas(modifier.size(width, Sizing.small)) {
        val barWidth = Sizing.xxSmall.toPx()
        val step = barWidth + Spacing.xSmall.toPx()
        repeat(barCount) { index ->
            val barHeight = size.height * fractionOf(index)
            drawRect(
                color = color,
                topLeft = Offset(x = index * step, y = (size.height - barHeight) / 2),
                size = Size(barWidth, barHeight),
            )
        }
    }
}

@LightDarkPreview
@Composable
fun PlayingIndicatorPlayingPreview() {
    RadioTheme {
        PlayingIndicator(isPlaying = true, modifier = Modifier.padding(Spacing.small))
    }
}

@LightDarkPreview
@Composable
fun PlayingIndicatorPausedPreview() {
    RadioTheme {
        PlayingIndicator(isPlaying = false, modifier = Modifier.padding(Spacing.small))
    }
}
