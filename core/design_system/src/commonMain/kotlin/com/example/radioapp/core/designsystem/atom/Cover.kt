package com.example.radioapp.core.designsystem.atom

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.generated.resources.Res
import com.example.radioapp.core.designsystem.generated.resources.ic_play
import com.example.radioapp.core.designsystem.preview.LightDarkPreview
import com.example.radioapp.core.designsystem.token.dimensions.Sizing
import com.example.radioapp.core.designsystem.token.dimensions.Spacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun Cover(
    image: DrawableResource,
    modifier: Modifier = Modifier,
    size: Dp = Sizing.cover,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    tint: Color = Color.Unspecified,
    contentPadding: Dp = Spacing.none,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            contentScale = ContentScale.Crop,
            colorFilter = if (tint == Color.Unspecified) null else ColorFilter.tint(tint),
        )
    }
}

@LightDarkPreview
@Composable
fun CoverPreview() {
    RadioTheme {
        Cover(
            image = Res.drawable.ic_play,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            contentPadding = Spacing.medium,
        )
    }
}
