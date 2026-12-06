package com.example.radioapp.core.player

import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class Media3AudioPlayer(
    private val context: Context,
) : AudioPlayer {

    private val mainExecutor = Executor { Handler(Looper.getMainLooper()).post(it) }
    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val controllerFuture: ListenableFuture<MediaController> = MediaController.Builder(
        context,
        SessionToken(context, ComponentName(context, PlaybackService::class.java)),
    ).buildAsync()

    init {
        controllerFuture.addListener({
            val controller = controllerFuture.get()
            controller.addListener(StateListener(controller))
            publishState(controller)
        }, mainExecutor)
    }

    override fun play(media: PlayableMedia) {
        withController { controller ->
            controller.setMediaItem(media.toMediaItem())
            controller.prepare()
            controller.play()
        }
    }

    override fun pause() = withController { it.pause() }

    override fun resume() = withController { it.play() }

    override fun stop() {
        withController { controller ->
            controller.stop()
            controller.clearMediaItems()
        }
    }

    private fun withController(action: (MediaController) -> Unit) {
        controllerFuture.addListener({ action(controllerFuture.get()) }, mainExecutor)
    }

    private fun publishState(controller: MediaController) {
        val isRecovering = controller.playerError?.isRecoverable() == true
        _state.value = PlaybackState(
            media = controller.currentMediaItem?.toPlayableMedia(),
            isPlaying = controller.playWhenReady,
            isBuffering = controller.playWhenReady &&
                (controller.playbackState == Player.STATE_BUFFERING || isRecovering),
        )
    }

    private inner class StateListener(private val controller: MediaController) : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = publishState(controller)
    }

    private fun PlayableMedia.toMediaItem() = MediaItem.Builder()
        .setMediaId(id)
        .setUri(url)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(subtitle)
                .setIsPlayable(true)
                .build(),
        )
        .build()

    private fun MediaItem.toPlayableMedia() = PlayableMedia(
        id = mediaId,
        url = localConfiguration?.uri?.toString().orEmpty(),
        title = mediaMetadata.title?.toString().orEmpty(),
        subtitle = mediaMetadata.artist?.toString(),
    )
}
