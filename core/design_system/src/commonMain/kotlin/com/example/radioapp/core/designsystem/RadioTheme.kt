package com.example.radioapp.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.radioapp.core.designsystem.token.colors.Colors

private val LightColors = lightColorScheme(primary = Colors.brand, onPrimary = Colors.onBrand)
private val DarkColors = darkColorScheme(primary = Colors.brand, onPrimary = Colors.onBrand)

@Composable
fun RadioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
