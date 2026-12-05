package com.example.radioapp.core.designsystem.atom

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.generated.resources.Res
import com.example.radioapp.core.designsystem.generated.resources.ic_close
import com.example.radioapp.core.designsystem.generated.resources.ic_pause
import com.example.radioapp.core.designsystem.generated.resources.ic_play
import com.example.radioapp.core.designsystem.generated.resources.player_bar_close
import com.example.radioapp.core.designsystem.generated.resources.player_bar_loading
import com.example.radioapp.core.designsystem.generated.resources.player_bar_pause
import com.example.radioapp.core.designsystem.generated.resources.player_bar_play
import com.example.radioapp.core.designsystem.token.PlayerBarTokens
import com.example.radioapp.core.designsystem.token.Spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun PlayerBar(
    title: String,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    description: String? = null,
) {
    val loadingDescription = stringResource(Res.string.player_bar_loading)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = PlayerBarTokens.floatingMargin, end = PlayerBarTokens.floatingMargin, bottom = PlayerBarTokens.floatingMargin),
        shape = RoundedCornerShape(PlayerBarTokens.cornerRadius),
        tonalElevation = PlayerBarTokens.tonalElevation,
        shadowElevation = PlayerBarTokens.shadowElevation,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = PlayerBarTokens.minHeight)
                .padding(horizontal = PlayerBarTokens.horizontalPadding, vertical = PlayerBarTokens.verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (description != null) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onPlayPauseClick) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(PlayerBarTokens.loaderSize)
                            .semantics { contentDescription = loadingDescription },
                        strokeWidth = PlayerBarTokens.loaderStrokeWidth,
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
            IconButton(onClick = onCloseClick) {
                Icon(
                    painter = painterResource(Res.drawable.ic_close),
                    contentDescription = stringResource(Res.string.player_bar_close),
                )
            }

            PlayingIndicator(
                modifier = Modifier
                    .padding(all = Spacing.small)
                    .size(10.dp),
                isPlaying = isPlaying && !isLoading
            )
        }
    }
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
        )
    }
}

@Preview
@Composable
fun PlayerBarWithoutDescriptionPreview() {
    RadioTheme {
        PlayerBar(title = "ICI RCFM", isPlaying = true, onPlayPauseClick = {}, onCloseClick = {})
    }
}
