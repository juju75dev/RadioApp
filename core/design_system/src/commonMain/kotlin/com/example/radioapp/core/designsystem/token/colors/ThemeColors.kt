package com.example.radioapp.core.designsystem.token.colors

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.hypot

private const val SCREEN_TINT = 0.10f

object ThemeColors {

    val isLight: Boolean
        @Composable get() = MaterialTheme.colorScheme.surface.luminance() > 0.5f

    val card: Color
        @Composable get() = if (isLight) Color.White else MaterialTheme.colorScheme.surfaceContainerHigh

    val screenEdge: Color
        @Composable get() = if (isLight) Color.White else MaterialTheme.colorScheme.background

    val screenCenter: Color
        @Composable get() = lerp(screenEdge, Colors.brand, SCREEN_TINT)
}

@Composable
fun Modifier.screenBackground(): Modifier {
    val center = ThemeColors.screenCenter
    val edge = ThemeColors.screenEdge
    return fillMaxSize().drawBehind {
        val radius = hypot(size.width, size.height) / 2
        drawRect(Brush.radialGradient(colors = listOf(center, edge), center = Offset(size.width / 2, size.height / 2), radius = radius))
    }
}
