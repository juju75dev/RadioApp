package com.example.radioapp.core.designsystem.token.typography

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

object Typographies {
    val headline: TextStyle
        @Composable get() = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)

    val title: TextStyle
        @Composable get() = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)

    val description: TextStyle
        @Composable get() = MaterialTheme.typography.bodySmall

    val normal: TextStyle
        @Composable get() = MaterialTheme.typography.bodyMedium
}
