package com.example.radioapp.feature.radiolive.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.radioapp.core.designsystem.RadioTheme

@Composable
fun RadioListScreen(
    modifier: Modifier = Modifier,
) {
    Text("Live Screen", modifier)
}

@Preview
@Composable
fun RadioListScreenPreview() {
    RadioTheme {
        RadioListScreen()
    }
}
