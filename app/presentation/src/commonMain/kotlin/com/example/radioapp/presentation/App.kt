package com.example.radioapp.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.radioapp.core.designsystem.RadioTheme

@Composable
fun App() {
    RadioTheme {
        Surface(Modifier.fillMaxSize()) {
            Text("Home Screen", Modifier.safeContentPadding())
        }
    }
}
