package com.example.radioapp.core.player

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.mp.KoinPlatform

class PlaybackService : MediaLibraryService() {

    private var mediaSession: MediaLibrarySession? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var retryPlayback: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        player.addListener(RecoveryListener(player))
        val library = lazy { MediaLibrary(KoinPlatform.getKoin().getAll<MediaLibraryProvider>()) }
        mediaSession = MediaLibrarySession.Builder(this, player, LibraryCallback(library, scope)).build()
    }

    private fun scheduleRetry(player: Player) {
        if (retryPlayback != null) return
        val retry = Runnable {
            retryPlayback = null
            if (player.playerError?.isRecoverable() == true && player.playWhenReady && player.mediaItemCount > 0) {
                player.seekToDefaultPosition()
                player.prepare()
            }
        }
        retryPlayback = retry
        handler.postDelayed(retry, RETRY_DELAY_MILLIS)
    }

    private fun cancelRetry() {
        retryPlayback?.let(handler::removeCallbacks)
        retryPlayback = null
    }

    private inner class RecoveryListener(private val player: Player) : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
            if (error.isRecoverable() && player.playWhenReady) scheduleRetry(player)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState != Player.STATE_IDLE) cancelRetry()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? = mediaSession

    @OptIn(UnstableApi::class)
    override fun onTaskRemoved(rootIntent: Intent?) {
        mediaSession?.player?.run {
            stop()
            clearMediaItems()
        }
        pauseAllPlayersAndStopSelf()
    }

    override fun onDestroy() {
        cancelRetry()
        scope.cancel()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private companion object {
        const val RETRY_DELAY_MILLIS = 3_000L
    }
}
