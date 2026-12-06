package com.example.radioapp.core.designsystem.atom

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Spacing

@Composable
fun DSButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(Radius.medium),
        contentPadding = PaddingValues(horizontal = Spacing.large, vertical = Spacing.small),
    ) {
        Text(text)
    }
}

@LightDarkPreview
@Composable
fun DSButtonPreview() {
    RadioTheme {
        DSButton(text = "Réessayer", onClick = {}, modifier = Modifier.padding(Spacing.medium))
    }
}

@LightDarkPreview
@Composable
fun DSButtonDisabledPreview() {
    RadioTheme {
        DSButton(text = "Réessayer", onClick = {}, modifier = Modifier.padding(Spacing.medium), enabled = false)
    }
}
