package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayback
import com.example.radioapp.feature.radiolive.domain.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Singleton

/** Ce que joue le moteur de lecture partagé, vu comme une radio : `radioId` est l'id du média chargé (celui de la `Radio`). */
@Singleton(binds = [PlaybackRepository::class])
internal class PlaybackRepositoryDefault(
    audioPlayer: AudioPlayer,
) : PlaybackRepository {

    /** Le son sort quand on veut jouer et que la mise en mémoire tampon est finie : même règle que l'égaliseur de la barre de lecture. */
    override val playback: Flow<RadioPlayback> = audioPlayer.state
        .map { state -> RadioPlayback(radioId = state.media?.id, isPlaying = state.isPlaying && !state.isBuffering) }
        .distinctUntilChanged()
}
