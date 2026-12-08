package com.example.radioapp.feature.radiolive.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.adaptive.rememberIsLargeScreen
import com.example.radioapp.core.designsystem.atom.DSButton
import com.example.radioapp.core.designsystem.atom.DSCard
import com.example.radioapp.core.designsystem.atom.PlayingIndicator
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.colors.screenBackground
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.core.designsystem.token.typography.Typographies
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.presentation.generated.resources.Res
import com.example.radioapp.feature.radiolive.presentation.generated.resources.radio_list_error
import com.example.radioapp.feature.radiolive.presentation.generated.resources.radio_list_retry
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
        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
    }

    val artwork by produceState<ByteArray?>(initialValue = null) { value = readRadioLiveArtwork() }

    RadioListContent(
        uiState = uiState,
        onRadioClick = { radio -> viewModel.onHandleIntent(RadioListIntent.PlayRadio(radio, artwork)) },
        onRetryClick = { viewModel.onHandleIntent(RadioListIntent.LoadRadios) },
        modifier = modifier,
        isLargeScreen = rememberIsLargeScreen(),
    )
}

private const val LARGE_SCREEN_COLUMNS = 2

@Composable
internal fun RadioListContent(
    uiState: RadioListUiState,
    onRadioClick: (Radio) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLargeScreen: Boolean = false,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(Res.string.radio_list_title),
            style = Typographies.headline,
            modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.large),
        )
        // Le loader ne remplace que la liste vide : au retour sur l'écran, une liste déjà chargée reste affichée pendant le rechargement.
        if (uiState.isLoading && uiState.radios.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.hasError && uiState.radios.isEmpty()) {
            RadioListError(onRetryClick, Modifier.weight(1f).fillMaxWidth())
        } else if (isLargeScreen) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(LARGE_SCREEN_COLUMNS),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(Spacing.medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
            ) {
                items(uiState.radios, key = { it.id }) { radio ->
                    RadioItem(radio, uiState, onRadioClick)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(Spacing.medium),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium),
            ) {
                items(uiState.radios, key = { it.id }) { radio ->
                    RadioItem(radio, uiState, onRadioClick)
                }
            }
        }
    }
}

/** Message d'erreur centré, avec le bouton pour relancer le chargement en dessous. */
@Composable
private fun RadioListError(onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(Spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.medium, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(Res.string.radio_list_error),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        DSButton(text = stringResource(Res.string.radio_list_retry), onClick = onRetryClick)
    }
}

@Composable
private fun RadioItem(radio: Radio, uiState: RadioListUiState, onRadioClick: (Radio) -> Unit) {
    // La carte de la radio chargée dans le lecteur est la carte sélectionnée : contour vert et icône de lecture, comme la barre de
    // lecture (animée quand le son sort).
    val isCurrent = uiState.playingRadioId == radio.id
    val isPlaying = isCurrent && uiState.isPlaying
    DSCard(
        title = radio.title,
        description = radio.baseline,
        onClick = { onRadioClick(radio) },
        trailing = if (isCurrent) ({ PlayingIndicator(isPlaying = isPlaying) }) else null,
        isSelected = isCurrent,
    )
}

@LightDarkPreview
@Composable
fun RadioListScreenPreview() {
    RadioTheme {
        PreviewScreen {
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
                onRetryClick = {},
            )
        }
    }
}

@LightDarkPreview
@Composable
fun RadioListScreenLoadingPreview() {
    RadioTheme {
        PreviewScreen {
            RadioListContent(
                uiState = RadioListUiState(isLoading = true),
                onRadioClick = {},
                onRetryClick = {},
            )
        }
    }
}

/** La carte de la radio en cours porte l'icône de lecture. */
@LightDarkPreview
@Composable
fun RadioListScreenPlayingPreview() {
    RadioTheme {
        PreviewScreen {
            RadioListContent(
                uiState = RadioListUiState(
                    radios = persistentListOf(
                        previewRadio("France Inter", "Le direct de France Inter"),
                        previewRadio("franceinfo", "franceinfo : Vivons bien informés. Le réflexe info"),
                        previewRadio("ICI RCFM", baseline = null),
                        previewRadio("FIP", "La radio la plus éclectique du monde"),
                    ),
                    playingRadioId = "franceinfo",
                    isPlaying = true,
                ),
                onRadioClick = {},
                onRetryClick = {},
            )
        }
    }
}

@LightDarkPreview
@Composable
fun RadioListScreenErrorPreview() {
    RadioTheme {
        PreviewScreen {
            RadioListContent(
                uiState = RadioListUiState(hasError = true),
                onRadioClick = {},
                onRetryClick = {},
            )
        }
    }
}

@LightDarkPreview
@Composable
fun RadioListScreenGridPreview() {
    RadioTheme {
        PreviewScreen {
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
                    ),
                ),
                onRadioClick = {},
                onRetryClick = {},
                isLargeScreen = true,
            )
        }
    }
}

@Composable
private fun PreviewScreen(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.screenBackground(),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        content = content,
    )
}

private fun previewRadio(title: String, baseline: String?) = Radio(
    id = title,
    title = title,
    baseline = baseline,
    liveStream = "",
)
