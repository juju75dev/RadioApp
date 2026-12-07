package com.example.radioapp.core.designsystem.atom

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.colors.Colors
import com.example.radioapp.core.designsystem.token.dimensions.Spacing

private const val DEFAULT_SMOOTHING_MILLIS = 1_000

@Composable
fun DSProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    smoothingMillis: Int = DEFAULT_SMOOTHING_MILLIS,
    color: Color = Colors.brand,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    val animatedProgress by animateFloatAsState(progress, animationSpec = tween(smoothingMillis, easing = LinearEasing))
    LinearProgressIndicator(
        progress = { animatedProgress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        color = color,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
        gapSize = Spacing.none,
        drawStopIndicator = {},
    )
}

@LightDarkPreview
@Composable
fun DSProgressBarPreview() {
    RadioTheme {
        DSProgressBar(progress = 0.4f, modifier = Modifier.padding(Spacing.medium))
    }
}

@LightDarkPreview
@Composable
fun DSProgressBarEmptyPreview() {
    RadioTheme {
        DSProgressBar(progress = 0f, modifier = Modifier.padding(Spacing.medium))
    }
}
