package com.example.radioapp.core.player

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerItemStatusFailed
import platform.AVFoundation.AVPlayerTimeControlStatusPaused
import platform.AVFoundation.AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate
import platform.AVFoundation.addPeriodicTimeObserverForInterval
import platform.AVFoundation.currentItem
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.status
import platform.AVFoundation.timeControlStatus
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSTimer
import platform.Foundation.NSURL
import platform.Foundation.dataWithBytes
import platform.Foundation.timeIntervalSinceReferenceDate
import platform.MediaPlayer.MPMediaItemArtwork
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyArtwork
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoPropertyIsLiveStream
import platform.MediaPlayer.MPNowPlayingSession
import platform.MediaPlayer.nowPlayingInfo
import platform.MediaPlayer.MPRemoteCommandHandlerStatusCommandFailed
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess
import platform.UIKit.UIImage
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
internal class AvAudioPlayer : AudioPlayer {

    private val player = AVPlayer()
    private val nowPlayingSession = MPNowPlayingSession(players = listOf(player)).apply {
        automaticallyPublishesNowPlayingInfo = true
    }
    private var current: PlayableMedia? = null

    private var wantsToPlay = false
    private var lastRetryTime = 0.0
    private val _state = MutableStateFlow(PlaybackState())

    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val timeObserver = player.addPeriodicTimeObserverForInterval(
        interval = CMTimeMakeWithSeconds(STATE_REFRESH_SECONDS, preferredTimescale = 600),
        queue = dispatch_get_main_queue(),
    ) { _ -> publishState() }

    private val recoveryTimer = NSTimer.scheduledTimerWithTimeInterval(interval = 1.0, repeats = true) { _ ->
        retryIfFailed()
        publishState()
    }

    init {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(true, error = null)
        registerRemoteCommands()
    }

    override fun play(media: PlayableMedia) {
        val item = createItem(media) ?: return
        player.replaceCurrentItemWithPlayerItem(item)
        player.play()
        current = media
        wantsToPlay = true
        publishState()
        nowPlayingSession.becomeActiveIfPossibleWithCompletion(null)
    }

    private fun createItem(media: PlayableMedia): AVPlayerItem? {
        val url = NSURL.URLWithString(media.url) ?: return null
        return AVPlayerItem(uRL = url).apply {
            nowPlayingInfo = buildMap<Any?, Any?> {
                put(MPMediaItemPropertyTitle, media.title)
                media.subtitle?.let { put(MPMediaItemPropertyArtist, it) }
                put(MPNowPlayingInfoPropertyIsLiveStream, true)
                media.artwork?.let(::artworkOf)?.let { put(MPMediaItemPropertyArtwork, it) }
            }
        }
    }

    private fun artworkOf(bytes: ByteArray): MPMediaItemArtwork? {
        val image = bytes.usePinned { pinned ->
            UIImage.imageWithData(NSData.dataWithBytes(pinned.addressOf(0), bytes.size.toULong()))
        } ?: return null
        return MPMediaItemArtwork(boundsSize = image.size) { _ -> image }
    }

    private fun isRecovering(): Boolean =
        wantsToPlay && current != null && player.currentItem?.status == AVPlayerItemStatusFailed

    private fun retryIfFailed() {
        val media = current ?: return
        val now = NSDate().timeIntervalSinceReferenceDate
        if (!isRecovering() || now - lastRetryTime < RETRY_SECONDS) return
        lastRetryTime = now
        val item = createItem(media) ?: return
        player.replaceCurrentItemWithPlayerItem(item)
        player.play()
    }

    override fun stop() {
        player.pause()
        player.replaceCurrentItemWithPlayerItem(null)
        current = null
        wantsToPlay = false
        publishState()
    }

    override fun resume() {
        if (current == null) return
        wantsToPlay = true
        player.play()
        publishState()
    }

    override fun pause() {
        wantsToPlay = false
        player.pause()
        publishState()
    }

    private fun publishState() {
        val media = current
        _state.value = if (media == null) {
            PlaybackState()
        } else {
            val status = player.timeControlStatus
            val recovering = isRecovering()
            PlaybackState(
                media = media,
                isPlaying = recovering || status != AVPlayerTimeControlStatusPaused,
                isBuffering = recovering || status == AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate,
            )
        }
    }

    private fun registerRemoteCommands() {
        val commands = nowPlayingSession.remoteCommandCenter
        commands.playCommand.addTargetWithHandler { _ ->
            if (current == null) {
                MPRemoteCommandHandlerStatusCommandFailed
            } else {
                resume()
                MPRemoteCommandHandlerStatusSuccess
            }
        }
        commands.pauseCommand.addTargetWithHandler { _ ->
            pause()
            MPRemoteCommandHandlerStatusSuccess
        }
        commands.togglePlayPauseCommand.addTargetWithHandler { _ ->
            if (player.rate > 0f) pause() else resume()
            MPRemoteCommandHandlerStatusSuccess
        }
        listOf(
            commands.nextTrackCommand,
            commands.previousTrackCommand,
            commands.skipForwardCommand,
            commands.skipBackwardCommand,
            commands.seekForwardCommand,
            commands.seekBackwardCommand,
            commands.changePlaybackPositionCommand,
        ).forEach { it.enabled = false }
    }

    private companion object {
        const val STATE_REFRESH_SECONDS = 0.25

        const val RETRY_SECONDS = 3.0
    }
}
