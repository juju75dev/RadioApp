package com.example.radioapp.data.repository

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlaybackState
import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.PlayerMedia
import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Singleton

@Singleton(binds = [PlayerRepository::class])
internal class PlayerRepositoryDefault(
    private val audioPlayer: AudioPlayer,
) : PlayerRepository {

    override val player: Flow<Player> = audioPlayer.state
        .map { it.toPlayer() }
        .distinctUntilChanged()

    override fun pause() = audioPlayer.pause()

    override fun resume() = audioPlayer.resume()

    override fun stop() = audioPlayer.stop()

    override suspend fun currentProgram(mediaId: String): Result<Program?> {
        val source = audioPlayer.state.value.media
            ?.takeIf { it.id == mediaId }
            ?.programSource
            ?: return Result.success(null)
        return source.current().map { program -> program?.let { Program(it.title, it.elapsedMillis, it.endsInMillis) } }
    }

    private fun PlaybackState.toPlayer() = Player(
        media = media?.let { PlayerMedia(id = it.id, title = it.title, subtitle = it.subtitle, hasProgram = it.programSource != null) },
        isPlaying = isPlaying,
        isBuffering = isBuffering,
    )
}
