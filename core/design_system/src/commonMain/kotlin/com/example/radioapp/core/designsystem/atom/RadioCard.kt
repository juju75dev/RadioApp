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
import androidx.compose.ui.text.style.TextOverflow
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Elevation
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Spacing

/** Lignes réservées à la description : toutes les cartes ont ainsi la même hauteur, avec ou sans description. */
private const val DESCRIPTION_LINES = 2

/**
 * Carte cliquable (effet ripple) avec un titre et, en plus petit, une description facultative.
 * Hauteur constante : le titre tient sur une ligne et la description sur [DESCRIPTION_LINES] (tronquées par « … »),
 * l'espace de la description restant réservé quand elle est absente.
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = description.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = DESCRIPTION_LINES,
                maxLines = DESCRIPTION_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@LightDarkPreview
@Composable
fun RadioCardPreview() {
    RadioTheme {
        RadioCard(title = "France Inter", description = "Le direct de France Inter", onClick = {})
    }
}

@LightDarkPreview
@Composable
fun RadioCardWithoutDescriptionPreview() {
    RadioTheme {
        RadioCard(title = "ICI RCFM", onClick = {})
    }
}
