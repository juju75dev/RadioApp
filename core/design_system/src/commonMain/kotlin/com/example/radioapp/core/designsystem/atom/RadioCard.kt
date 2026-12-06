package com.example.radioapp.core.designsystem.atom

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.token.dimensions.Elevation
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Spacing

/**
 * Carte cliquable (effet ripple) avec un titre et, en plus petit, une description facultative.
 */
@Composable
fun RadioCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.small),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.small),
    ) {
        Column(
            modifier = Modifier.padding(Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.xSmall),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
fun RadioCardPreview() {
    RadioTheme {
        RadioCard(title = "France Inter", description = "Le direct de France Inter", onClick = {})
    }
}

@Preview
@Composable
fun RadioCardWithoutDescriptionPreview() {
    RadioTheme {
        RadioCard(title = "ICI RCFM", onClick = {})
    }
}
