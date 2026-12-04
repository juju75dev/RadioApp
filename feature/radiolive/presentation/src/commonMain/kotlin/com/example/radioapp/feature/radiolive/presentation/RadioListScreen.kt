package com.example.radioapp.feature.radiolive.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.atom.RadioCard
import com.example.radioapp.core.designsystem.token.Spacing
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import kotlinx.collections.immutable.persistentListOf
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RadioListScreen(
    modifier: Modifier = Modifier,
    onRadioClick: (Radio) -> Unit = {},
    viewModel: RadioListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadRadios()
    }

    RadioListContent(uiState, onRadioClick, modifier)
}

@Composable
internal fun RadioListContent(
    uiState: RadioListUiState,
    onRadioClick: (Radio) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
    ) {
        items(uiState.radios, key = { it.id }) { radio ->
            RadioCard(
                title = radio.title,
                description = radio.baseline,
                onClick = { onRadioClick(radio) },
            )
        }
    }
}

@Preview
@Composable
fun RadioListScreenPreview() {
    RadioTheme {
        RadioListContent(
            uiState = RadioListUiState(
                radios = persistentListOf(
                    previewRadio("France Inter", "Le direct de France Inter"),
                    previewRadio("franceinfo", "franceinfo : Vivons bien informés. Le réflexe info"),
                    previewRadio("ICI RCFM", baseline = null),
                    previewRadio("FIP", "La radio la plus éclectique du monde"),
                ),
            ),
            onRadioClick = {},
        )
    }
}

private fun previewRadio(title: String, baseline: String?) = Radio(
    id = title,
    title = title,
    baseline = baseline,
    liveStream = "",
)
