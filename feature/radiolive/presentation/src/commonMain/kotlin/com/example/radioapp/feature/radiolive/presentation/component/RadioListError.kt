package com.example.radioapp.feature.radiolive.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.atom.DSButton
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.feature.radiolive.presentation.generated.resources.Res
import com.example.radioapp.feature.radiolive.presentation.generated.resources.radio_list_error
import com.example.radioapp.feature.radiolive.presentation.generated.resources.radio_list_retry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RadioListError(onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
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

@LightDarkPreview
@Composable
fun RadioListErrorPreview() {
    RadioTheme {
        Surface(color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurface) {
            RadioListError(onRetryClick = {})
        }
    }
}
