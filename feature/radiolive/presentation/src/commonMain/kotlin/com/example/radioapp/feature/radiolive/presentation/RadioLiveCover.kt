package com.example.radioapp.feature.radiolive.presentation

import com.example.radioapp.feature.radiolive.presentation.generated.resources.Res
import com.example.radioapp.feature.radiolive.presentation.generated.resources.ic_album
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.DrawableResource

val RadioLiveCoverImage: DrawableResource
    get() = Res.drawable.ic_album

internal suspend fun readRadioLiveArtwork(): ByteArray? = try {
    Res.readBytes("files/album_artwork.png")
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}
