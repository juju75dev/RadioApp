package com.example.radioapp.core.player

import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor

internal class Media3AudioPlayer(
    private val context: Context,
) : AudioPlayer {

    private val mainExecutor = Executor { Handler(Looper.getMainLooper()).post(it) }
    private var controllerFuture: ListenableFuture<MediaController>? = null

    override fun play(media: PlayableMedia) {
        withController { controller ->
            controller.setMediaItem(media.toMediaItem())
            controller.prepare()
            controller.play()
        }
    }

    override fun stop() {
        withController { controller ->
            controller.stop()
            controller.clearMediaItems()
        }
    }

    private fun withController(action: (MediaController) -> Unit) {
        val future = controllerFuture ?: MediaController.Builder(
            context,
            SessionToken(context, ComponentName(context, PlaybackService::class.java)),
        ).buildAsync().also { controllerFuture = it }

        future.addListener({ action(future.get()) }, mainExecutor)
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
}
