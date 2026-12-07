package com.example.radioapp.feature.radiolive.data.player

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.Program
import com.example.radioapp.core.player.ProgramSource as PlayerProgramSource
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.player.RadioPlayer
import org.koin.core.annotation.Singleton

/** Joue les radios avec le moteur de lecture partagé : une autre feature qui lance une lecture remplacera la radio. */
@Singleton(binds = [RadioPlayer::class])
internal class RadioPlayerImpl(
    private val audioPlayer: AudioPlayer,
) : RadioPlayer {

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
