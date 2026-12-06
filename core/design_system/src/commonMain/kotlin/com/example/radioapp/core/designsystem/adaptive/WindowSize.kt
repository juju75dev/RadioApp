package com.example.radioapp.core.designsystem.adaptive

import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.toSize

internal fun WindowWidthSizeClass.isLargeScreen(): Boolean = this != WindowWidthSizeClass.Compact

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun rememberIsLargeScreen(): Boolean {
    val density = LocalDensity.current
    val size = with(density) { LocalWindowInfo.current.containerSize.toSize().toDpSize() }
    return WindowSizeClass.calculateFromSize(size).widthSizeClass.isLargeScreen()
}
