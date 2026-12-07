package com.example.radioapp.core.designsystem.atom

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.colors.Colors
import com.example.radioapp.core.designsystem.token.colors.ThemeColors
import com.example.radioapp.core.designsystem.token.dimensions.Elevation
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.core.designsystem.token.dimensions.Stroke

private const val DESCRIPTION_LINES = 2

@Composable
fun DSCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    isSelected: Boolean = false,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.small),
        colors = CardDefaults.cardColors(containerColor = ThemeColors.card),
        border = if (isSelected) BorderStroke(Stroke.medium, Colors.brand) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.small),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
        ) {
            Column(
                modifier = Modifier.weight(1f),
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
            trailing?.invoke()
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

@LightDarkPreview
@Composable
fun DSCardWithTrailingPreview() {
    RadioTheme {
        DSCard(
            title = "France Inter",
            description = "Le direct de France Inter",
            onClick = {},
            trailing = { PlayingIndicator(isPlaying = true) },
        )
    }
}

@LightDarkPreview
@Composable
fun DSCardSelectedPreview() {
    RadioTheme {
        DSCard(
            title = "France Inter",
            description = "Le direct de France Inter",
            onClick = {},
            trailing = { PlayingIndicator(isPlaying = true) },
            isSelected = true,
        )
    }
}
