package com.example.radioapp.feature.radiolive.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RadioListScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadRadios()
    }

    RadioListContent(uiState, modifier)
}

@Composable
internal fun RadioListContent(
    uiState: RadioListUiState,
    modifier: Modifier = Modifier,
) {
    Text(
        text = uiState.radios.joinToString(separator = "\n") { it.title },
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.fillMaxSize(),
    )
}

@Preview
@Composable
fun RadioListScreenPreview() {
    RadioTheme {
        RadioListContent(
            RadioListUiState(radios = listOf("France Inter", "franceinfo", "FIP").map(::previewRadio)),
        )
    }
}

private fun previewRadio(title: String) = Radio(
    id = title,
    title = title,
    baseline = null,
    liveStream = "",
)
