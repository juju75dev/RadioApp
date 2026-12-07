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
import com.example.radioapp.core.designsystem.token.colors.ThemeColors
import com.example.radioapp.core.designsystem.token.dimensions.Elevation
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Spacing

private const val DESCRIPTION_LINES = 2

@Composable
fun DSCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.small),
        colors = CardDefaults.cardColors(containerColor = ThemeColors.card),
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
fun DSCardPreview() {
    RadioTheme {
        DSCard(title = "France Inter", description = "Le direct de France Inter", onClick = {})
    }
}

@LightDarkPreview
@Composable
fun DSCardWithoutDescriptionPreview() {
    RadioTheme {
        DSCard(title = "ICI RCFM", onClick = {})
    }
}
