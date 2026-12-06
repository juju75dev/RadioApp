package com.example.radioapp.feature.radiolive.auto

import com.example.radioapp.core.player.MediaLibraryProvider
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.feature.radiolive.auto.generated.resources.Res
import com.example.radioapp.feature.radiolive.auto.generated.resources.radio_live_auto_title
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Singleton

/**
 * Les radios en direct vues depuis une voiture : un dossier « La radio en direct » dont chaque radio est un média jouable.
 * Aucun code propre à une plateforme : Android Auto, Android Automotive et CarPlay lisent la même [MediaLibraryProvider].
 */
@Singleton(binds = [MediaLibraryProvider::class])
internal class RadioLiveMediaLibraryProvider(
    private val getRadios: GetRadiosUseCase,
) : MediaLibraryProvider {

    override val id: String = FOLDER_ID

    override suspend fun title(): String = getString(Res.string.radio_live_auto_title)

    override suspend fun items(): Result<List<PlayableMedia>> = getRadios().map { radios -> radios.map(Radio::toPlayableMedia) }

    private companion object {
        const val FOLDER_ID = "live"
    }
}

private fun Radio.toPlayableMedia() = PlayableMedia(
    id = id,
    url = liveStream,
    title = title,
    subtitle = baseline,
)
