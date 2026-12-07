package com.example.radioapp.core.designsystem.atom

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.radioapp.core.designsystem.generated.resources.player_bar_on_air
import com.example.radioapp.core.designsystem.generated.resources.player_bar_pause
import com.example.radioapp.core.designsystem.generated.resources.player_bar_play
import com.example.radioapp.core.designsystem.generated.resources.player_bar_program_progress
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.preview.LightDarkTabletPreview
import com.example.radioapp.core.designsystem.token.colors.Colors
import com.example.radioapp.core.designsystem.token.dimensions.Elevation
import com.example.radioapp.core.designsystem.token.dimensions.Radius
import com.example.radioapp.core.designsystem.token.dimensions.Sizing
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import com.example.radioapp.core.designsystem.token.dimensions.Stroke
import com.example.radioapp.core.designsystem.token.typography.Typographies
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
    program: String? = null,
    programProgress: Float? = null,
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
            .widthIn(max = Sizing.maxContentWidth)
            .fillMaxWidth()
            .padding(all = Spacing.medium)
            .dropShadow(shape, shadow),
        shape = shape,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(Stroke.small, Colors.brand),
    ) {
        Box(Modifier.animateContentSize().clickable(onClickLabel = clickLabel, onClick = onClick)) {
            if (isExpanded) {
                ExpandedContent(title, description, program, programProgress, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
            } else {MiniContent(title, description, program, programProgress, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
            }
        }
    }
}

private const val PROGRESS_ANIMATION_MILLIS = 1_000

@Composable
private fun ProgramProgressBar(progress: Float, modifier: Modifier = Modifier) {
    val animatedProgress by animateFloatAsState(progress, animationSpec = tween(PROGRESS_ANIMATION_MILLIS, easing = LinearEasing))
    val description = stringResource(Res.string.player_bar_program_progress)
    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        color = Colors.brand,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        gapSize = Spacing.none,
        drawStopIndicator = {},
    )
}

@Composable
private fun playerBarBackground(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) Color.White else Color.Black

@Composable
private fun MiniContent(
    title: String,
    description: String?,
    program: String?,
    programProgress: Float?,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        ) {
            PlayerBarTexts(title, description = program, program = null, expanded = false, modifier = Modifier.weight(1f))
            PlayerBarControls(isPlaying, isLoading, onPlayPauseClick, onCloseClick)
        }
        if (programProgress != null) ProgramProgressBar(programProgress)
    }
}

@Composable
private fun ExpandedContent(
    title: String,
    description: String?,
    program: String?,
    programProgress: Float?,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        PlayerBarTexts(title, description, program, expanded = true, modifier = Modifier.fillMaxWidth())
        PlayerBarControls(isPlaying, isLoading, onPlayPauseClick, onCloseClick)
        if (programProgress != null) ProgramProgressBar(programProgress)
    }
}

@Composable
private fun PlayerBarControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xSmall),
    ) {
        PlayPauseButton(isPlaying, isLoading, onPlayPauseClick)
        CloseButton(onCloseClick)
        PlayerBarIndicator(isPlaying, isLoading)
    }
}

@Composable
private fun PlayerBarTexts(
    title: String,
    description: String?,
    program: String?,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val maxLines = if (expanded) Int.MAX_VALUE else 1
    val textAlign = if (expanded) TextAlign.Center else TextAlign.Start
    Column(
        modifier = modifier,
        horizontalAlignment = if (expanded) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = title,
            textAlign = textAlign,
            style = if (expanded) Typographies.title else MaterialTheme.typography.titleMedium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (description != null) {
            Text(
                text = description,
                textAlign = textAlign,
                style = if (expanded) Typographies.description else MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (program != null) {
            Text(
                text = stringResource(Res.string.player_bar_on_air, program),
                textAlign = textAlign,
                style = Typographies.normal,
                modifier = Modifier.padding(top = Spacing.xSmall),
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlayPauseButton(isPlaying: Boolean, isLoading: Boolean, onClick: () -> Unit) {
    val loadingDescription = stringResource(Res.string.player_bar_loading)
    IconButton(onClick = onClick, modifier = Modifier.size(Sizing.iconButton)) {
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
    IconButton(onClick = onClick, modifier = Modifier.size(Sizing.iconButton)) {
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

@LightDarkPreview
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

@LightDarkPreview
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

@LightDarkPreview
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

@LightDarkPreview
@Composable
fun PlayerBarWithoutDescriptionPreview() {
    RadioTheme {
        PlayerBar(title = "ICI RCFM", isPlaying = true, onPlayPauseClick = {}, onCloseClick = {}, onClick = {})
    }
}

@LightDarkPreview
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

private const val PREVIEW_PROGRESS = 0.4f

@LightDarkPreview
@Composable
fun PlayerBarWithProgramPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            program = "La Grande Table culture",
            programProgress = PREVIEW_PROGRESS,
            isPlaying = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@LightDarkPreview
@Composable
fun PlayerBarExpandedWithProgramPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            description = "Le direct de France Inter",
            program = "La Grande Table culture",
            programProgress = PREVIEW_PROGRESS,
            isPlaying = true,
            isExpanded = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
    }
}

@LightDarkTabletPreview
@Composable
fun PlayerBarTabletPreview() {
    RadioTheme {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PlayerBar(
                title = "France Inter",
                description = "Le direct de France Inter",
                program = "La Grande Table culture",
                programProgress = PREVIEW_PROGRESS,
                isPlaying = true,
                onPlayPauseClick = {},
                onCloseClick = {},
                onClick = {},
            )
        }
    }
}

@LightDarkPreview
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

