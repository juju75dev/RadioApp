package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.Program
import com.example.radioapp.core.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.repository.ProgramRepository
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Singleton

@Singleton(binds = [RadioPlayerRepository::class])
internal class RadioPlayerRepositoryDefault(
    private val audioPlayer: AudioPlayer,
    private val programRepository: ProgramRepository,
) : RadioPlayerRepository {

    override val player: Flow<RadioPlayer> = audioPlayer.state
        .map { state -> RadioPlayer(radioId = state.media?.id, isPlaying = state.isPlaying && !state.isBuffering) }
        .distinctUntilChanged()

    override fun play(radio: Radio, artwork: ByteArray?) {
        audioPlayer.play(
            PlayableMedia(
                id = radio.id,
                url = radio.liveStream,
                title = radio.title,
                subtitle = radio.baseline,
                artwork = artwork,
                programSource = ProgramSource {
                    programRepository.currentProgram(radio.id)
                        .map { program -> program?.let { Program(it.title, it.elapsedMillis, it.endsInMillis) } }
                }
            )
        )
    }

    override fun stop() = audioPlayer.stop()
}
