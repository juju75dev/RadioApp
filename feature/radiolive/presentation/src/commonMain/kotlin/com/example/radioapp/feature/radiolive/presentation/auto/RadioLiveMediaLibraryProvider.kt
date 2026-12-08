package com.example.radioapp.feature.radiolive.presentation.auto

import com.example.radioapp.core.player.MediaLibraryProvider
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.feature.radiolive.presentation.generated.resources.Res
import com.example.radioapp.feature.radiolive.presentation.generated.resources.radio_live_auto_title
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Singleton

@Singleton(binds = [MediaLibraryProvider::class])
internal class RadioLiveMediaLibraryProvider(
    private val getRadios: GetRadiosUseCase,
) : MediaLibraryProvider {

    override val id: String = FOLDER_ID

    override suspend fun title(): String = getString(Res.string.radio_live_auto_title)

    private var artwork: ByteArray? = null
    private var artworkRead = false

    override suspend fun items(): Result<List<PlayableMedia>> {
        val artwork = artwork()
        return getRadios().map { radios -> radios.map { it.toPlayableMedia(artwork) } }
    }

    private suspend fun artwork(): ByteArray? {
        if (!artworkRead) {
            artwork = readArtwork()
            artworkRead = true
        }
        return artwork
    }

    private companion object {
        const val FOLDER_ID = "live"
    }
}

private fun Radio.toPlayableMedia(artwork: ByteArray?) = PlayableMedia(
    id = id,
    url = liveStream,
    title = title,
    subtitle = baseline,
    artwork = artwork,
)

private suspend fun readArtwork(): ByteArray? = try {
    Res.readBytes("files/album_artwork_car.png")
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}
