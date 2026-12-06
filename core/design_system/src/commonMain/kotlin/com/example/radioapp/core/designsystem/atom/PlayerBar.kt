package com.example.radioapp.core.designsystem.atom

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.generated.resources.Res
import com.example.radioapp.core.designsystem.generated.resources.ic_close
import com.example.radioapp.core.designsystem.generated.resources.ic_pause
import com.example.radioapp.core.designsystem.generated.resources.ic_play
import com.example.radioapp.core.designsystem.generated.resources.player_bar_close
import com.example.radioapp.core.designsystem.generated.resources.player_bar_collapse
import com.example.radioapp.core.designsystem.generated.resources.player_bar_expand
import com.example.radioapp.core.designsystem.generated.resources.player_bar_loading
import com.example.radioapp.core.designsystem.generated.resources.player_bar_pause
import com.example.radioapp.core.designsystem.generated.resources.player_bar_play
import com.example.radioapp.core.designsystem.token.colors.Colors
import com.example.radioapp.core.designsystem.token.dimensions.Elevation
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Sizing
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.core.designsystem.token.dimensions.Stroke
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val SHADOW_ALPHA = 0.4f

@Composable
fun PlayerBar(
    title: String,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    isLoading: Boolean = false,
    description: String? = null,
) {
    val cornerRadius by animateDpAsState(
        if (isExpanded) Radius.large else Radius.medium,
    )
    val shadowRadius by animateDpAsState(
        if (isExpanded) Elevation.large else Elevation.medium,
    )
    val shape = RoundedCornerShape(cornerRadius)
    val shadow = Shadow(
        radius = shadowRadius,
        color = Colors.brand,
        offset = DpOffset(x = Spacing.none, y = Spacing.xSmall),
        alpha = SHADOW_ALPHA,
    )
    val clickLabel = stringResource(if (isExpanded) Res.string.player_bar_collapse else Res.string.player_bar_expand)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(all = Spacing.medium)
            .dropShadow(shape, shadow),
        shape = shape,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Stroke.small, Colors.brand),
    ) {
        Box(Modifier.animateContentSize().clickable(onClickLabel = clickLabel, onClick = onClick)) {
            if (isExpanded) {
                ExpandedContent(title, description, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
            } else {MiniContent(title, description, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
            }
        }
    }
}

@Composable
private fun playerBarBackground(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color.White else Color.Black

@Composable
private fun MiniContent(
    title: String,
    description: String?,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .heightIn(min = Sizing.large)
            .padding(horizontal = Spacing.medium, vertical = Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        PlayerBarTexts(title, description, expanded = false, modifier = Modifier.weight(1f))
        PlayPauseButton(isPlaying, isLoading, onPlayPauseClick)
        CloseButton(onCloseClick)
        PlayerBarIndicator(isPlaying, isLoading)
    }
}

@Composable
private fun ExpandedContent(
    title: String,
    description: String?,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        PlayerBarTexts(title, description, expanded = true, modifier = Modifier.fillMaxWidth())
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small, Alignment.End),
        ) {
            PlayPauseButton(isPlaying, isLoading, onPlayPauseClick)
            CloseButton(onCloseClick)
            PlayerBarIndicator(isPlaying, isLoading)
        }
    }
}

@Composable
private fun PlayerBarTexts(title: String, description: String?, expanded: Boolean, modifier: Modifier = Modifier) {
    val maxLines = if (expanded) Int.MAX_VALUE else 1
    Column(modifier = modifier) {
        Text(
            text = title,
            style = if (expanded) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (description != null) {
            Text(
                text = description,
                style = if (expanded) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlayPauseButton(isPlaying: Boolean, isLoading: Boolean, onClick: () -> Unit) {
    val loadingDescription = stringResource(Res.string.player_bar_loading)
    IconButton(onClick = onClick) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(Sizing.medium)
                    .semantics { contentDescription = loadingDescription },
                strokeWidth = Stroke.medium,
                color = Colors.brand,
            )
        } else {
            Icon(
                painter = painterResource(if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play),
                contentDescription = stringResource(
                    if (isPlaying) Res.string.player_bar_pause else Res.string.player_bar_play,
                ),
            )
        }
    }
}

@Composable
private fun CloseButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            painter = painterResource(Res.drawable.ic_close),
            contentDescription = stringResource(Res.string.player_bar_close),
        )
    }
}

@Composable
private fun PlayerBarIndicator(isPlaying: Boolean, isLoading: Boolean) {
    PlayingIndicator(
        modifier = Modifier
            .padding(all = Spacing.small)
            .size(Sizing.xSmall),
        isPlaying = isPlaying && !isLoading,
        color = Colors.brand,
    )
}

@Preview
@Composable
fun PlayerBarPlayingPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            isPlaying = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@Preview
@Composable
fun PlayerBarPausedPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            isPlaying = false,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@Preview
@Composable
fun PlayerBarLoadingPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            isPlaying = true,
            isLoading = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@Preview
@Composable
fun PlayerBarWithoutDescriptionPreview() {
    RadioTheme {
        PlayerBar(title = "ICI RCFM", isPlaying = true, onPlayPauseClick = {}, onCloseClick = {}, onClick = {})
    }
}

@Preview
@Composable
fun PlayerBarExpandedPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            isPlaying = true,
            isExpanded = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@Preview
@Composable
fun PlayerBarExpandedLongDescriptionPreview() {
    RadioTheme {
        PlayerBar(
            title = "franceinfo",
            description = "franceinfo : Vivons bien informés. Le réflexe info, en continu, avec toute l'actualité de la France et du monde",
            isPlaying = false,
            isExpanded = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@Preview
@Composable
fun PlayerBarDarkPreview() {
    RadioTheme(darkTheme = true) {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            isPlaying = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}
