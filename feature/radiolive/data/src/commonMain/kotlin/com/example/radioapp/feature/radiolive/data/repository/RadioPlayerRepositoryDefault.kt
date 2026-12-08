package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.Program
import com.example.radioapp.core.player.ProgramSource as PlayerProgramSource
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Singleton

/**
 * Le lecteur de radio, branché sur le moteur de lecture partagé ([AudioPlayer]) : les commandes (`play`, `stop`) le pilotent, et son état
 * ([player]) en est la vue en radio. Une autre feature qui lance une lecture remplacera la radio.
 */
@Singleton(binds = [RadioPlayerRepository::class])
internal class RadioPlayerRepositoryDefault(
    private val audioPlayer: AudioPlayer,
) : RadioPlayerRepository {

    /**
     * Le moteur vu comme une radio : `radioId` est l'id du média chargé (celui de la `Radio`) ; le son sort quand on veut jouer et que la mise
     * en mémoire tampon est finie (même règle que l'égaliseur de la barre de lecture).
     */
    override val player: Flow<RadioPlayer> = audioPlayer.state
        .map { state -> RadioPlayer(radioId = state.media?.id, isPlaying = state.isPlaying && !state.isBuffering) }
        .distinctUntilChanged()

    override fun play(radio: Radio, programSource: ProgramSource?, artwork: ByteArray?) {
        audioPlayer.play(
            PlayableMedia(
                id = radio.id,
                url = radio.liveStream,
                title = radio.title,
                subtitle = radio.baseline,
                artwork = artwork,
                programSource = programSource?.let { source ->
                    PlayerProgramSource {
                        source.current().map { program -> program?.let { Program(it.title, it.elapsedMillis, it.endsInMillis) } }
                    }
                },
            ),
        )
    }

    override fun stop() = audioPlayer.stop()
}
