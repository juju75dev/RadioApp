package com.example.radioapp.feature.radiolive.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.atom.PlayerBar
import com.example.radioapp.core.designsystem.atom.RadioCard
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.presentation.generated.resources.Res
import com.example.radioapp.feature.radiolive.presentation.generated.resources.radio_list_title
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun RadioListScreen(
    modifier: Modifier = Modifier,
    viewModel: RadioListViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadRadios()
    }

    RadioListContent(uiState, viewModel::onRadioClick, modifier)
}

@Composable
internal fun RadioListContent(
    uiState: RadioListUiState,
    onRadioClick: (Radio) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(Res.string.radio_list_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(start = Spacing.medium, top = Spacing.medium, end = Spacing.medium),
        )
        // Le loader ne remplace que la liste vide : au retour sur l'écran, une liste déjà chargée reste affichée pendant le rechargement.
        if (uiState.isLoading && uiState.radios.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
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
    }
}

@LightDarkPreview
@Composable
fun RadioListScreenPreview() {
    RadioTheme {
        Surface(Modifier.fillMaxSize()) {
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
}

@LightDarkPreview
@Composable
fun RadioListScreenLoadingPreview() {
    RadioTheme {
        Surface(Modifier.fillMaxSize()) {
            RadioListContent(
                uiState = RadioListUiState(isLoading = true),
                onRadioClick = {},
            )
        }
    }
}

/** Même assemblage que `App` : la barre de lecture flotte par-dessus la liste, qui défile derrière elle. */
@LightDarkPreview
@Composable
fun RadioListScreenWithPlayerBarPreview() {
    RadioTheme {
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                RadioListContent(
                    uiState = RadioListUiState(
                        radios = persistentListOf(
                            previewRadio("France Inter", "Le direct de France Inter"),
                            previewRadio("franceinfo", "franceinfo : Vivons bien informés. Le réflexe info"),
                            previewRadio("ICI RCFM", baseline = null),
                            previewRadio("FIP", "La radio la plus éclectique du monde"),
                            previewRadio("France Culture", "L'esprit d'ouverture"),
                            previewRadio("Mouv'", "Le son urbain"),
                            previewRadio("France Musique", "La musique classique"),
                            previewRadio("ICI Alsace", baseline = null),
                            previewRadio("ICI Armorique", baseline = null),
                            previewRadio("ICI Auxerre", baseline = null),
                            previewRadio("ICI Azur", baseline = null),
                            previewRadio("ICI Béarn Bigorre", baseline = null),
                        ),
                    ),
                    onRadioClick = {},
                )
                PlayerBar(
                    title = "France Inter",
                    description = "Le direct de France Inter",
                    isPlaying = true,
                    onPlayPauseClick = {},
                    onCloseClick = {},
                    onClick = {},
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

private fun previewRadio(title: String, baseline: String?) = Radio(
    id = title,
    title = title,
    baseline = baseline,
    liveStream = "",
)
