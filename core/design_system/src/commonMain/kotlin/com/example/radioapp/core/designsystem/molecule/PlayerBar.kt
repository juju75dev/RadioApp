package com.example.radioapp.core.designsystem.molecule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.atom.Cover
import com.example.radioapp.core.designsystem.atom.DSProgressBar
import com.example.radioapp.core.designsystem.atom.PlayingIndicator
import com.example.radioapp.core.designsystem.generated.resources.Res
import com.example.radioapp.core.designsystem.generated.resources.ic_car
import com.example.radioapp.core.designsystem.generated.resources.ic_close
import com.example.radioapp.core.designsystem.generated.resources.ic_pause
import com.example.radioapp.core.designsystem.generated.resources.ic_play
import com.example.radioapp.core.designsystem.generated.resources.player_bar_car_connected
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
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val BAR_CONTENT_COLOR = Color.White
private val BAR_SECONDARY_COLOR = BAR_CONTENT_COLOR.copy(alpha = 0.8f)
private val BAR_TRACK_COLOR = BAR_CONTENT_COLOR.copy(alpha = 0.3f)

private const val COVER_BACKGROUND_ALPHA = 0.2f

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
    cover: DrawableResource? = null,
    isCarConnected: Boolean = false,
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
        color = Colors.brand,
        contentColor = BAR_CONTENT_COLOR,
    ) {
        Box(Modifier.animateContentSize().clickable(onClickLabel = clickLabel, onClick = onClick)) {
            if (isExpanded) {
                ExpandedContent(title, description, program, programProgress, cover, isCarConnected, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
            } else {MiniContent(title, program, programProgress, isCarConnected, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
            }
        }
    }
}

@Composable
private fun ProgramProgress(progress: Float, modifier: Modifier = Modifier) {
    DSProgressBar(
        progress = progress,
        modifier = modifier,
        contentDescription = stringResource(Res.string.player_bar_program_progress),
        color = BAR_CONTENT_COLOR,
        trackColor = BAR_TRACK_COLOR,
    )
}

@Composable
private fun MiniContent(
    title: String,
    program: String?,
    programProgress: Float?,
    isCarConnected: Boolean,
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
            PlayerBarTexts(title, description = program, expanded = false, modifier = Modifier.weight(1f))
            PlayerBarControls(isCarConnected, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
        }
        if (programProgress != null) ProgramProgress(programProgress)
    }
}

@Composable
private fun ExpandedContent(
    title: String,
    description: String?,
    program: String?,
    programProgress: Float?,
    cover: DrawableResource?,
    isCarConnected: Boolean,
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
        PlayerBarTexts(title, description, expanded = true, modifier = Modifier.fillMaxWidth())
        if (cover != null) {
            Cover(
                image = cover,
                backgroundColor = BAR_CONTENT_COLOR.copy(alpha = COVER_BACKGROUND_ALPHA),
                tint = BAR_CONTENT_COLOR,
                contentPadding = Spacing.medium,
            )
        }
        if (program != null) PlayerBarProgram(program)
        PlayerBarControls(isCarConnected, isPlaying, isLoading, onPlayPauseClick, onCloseClick)
        if (programProgress != null) ProgramProgress(programProgress)
    }
}

@Composable
private fun PlayerBarControls(
    isCarConnected: Boolean,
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
        AnimatedVisibility(visible = isCarConnected, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
            ControlSlot {
                Icon(
                    painter = painterResource(Res.drawable.ic_car),
                    contentDescription = stringResource(Res.string.player_bar_car_connected),
                    modifier = Modifier.size(Sizing.medium),
                )
            }
        }
    }
}

@Composable
private fun ControlSlot(content: @Composable () -> Unit) {
    Box(modifier = Modifier.size(Sizing.iconButton), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun PlayerBarTexts(
    title: String,
    description: String?,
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
                color = BAR_SECONDARY_COLOR,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlayerBarProgram(program: String) {
    Text(
        text = stringResource(Res.string.player_bar_on_air, program),
        textAlign = TextAlign.Center,
        style = Typographies.normal,
    )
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
                color = BAR_CONTENT_COLOR,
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
    ControlSlot {
        PlayingIndicator(isPlaying = isPlaying && !isLoading, color = BAR_CONTENT_COLOR)
    }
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
fun PlayerBarCarConnectedPreview() {
    RadioTheme {
        PlayerBar(
            title = "France Inter",
            program = "La Grande Table culture",
            isPlaying = true,
            isCarConnected = true,
            onPlayPauseClick = {},
            onCloseClick = {},
            onClick = {},
        )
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
            cover = Res.drawable.ic_play,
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

