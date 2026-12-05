package com.example.radioapp.core.player

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVPlayerTimeControlStatusPaused
import platform.AVFoundation.AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate
import platform.AVFoundation.addPeriodicTimeObserverForInterval
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.AVFoundation.timeControlStatus
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoPropertyIsLiveStream
import platform.MediaPlayer.MPNowPlayingSession
import platform.MediaPlayer.nowPlayingInfo
import platform.MediaPlayer.MPRemoteCommandHandlerStatusCommandFailed
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess
import platform.darwin.dispatch_get_main_queue

@OptIn(ExperimentalForeignApi::class)
internal class AvAudioPlayer : AudioPlayer {

    private val player = AVPlayer()
    private val nowPlayingSession = MPNowPlayingSession(players = listOf(player)).apply {
        automaticallyPublishesNowPlayingInfo = true
    }
    private var current: PlayableMedia? = null
    private val _state = MutableStateFlow(PlaybackState())

    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val timeObserver = player.addPeriodicTimeObserverForInterval(
        interval = CMTimeMakeWithSeconds(STATE_REFRESH_SECONDS, preferredTimescale = 600),
        queue = dispatch_get_main_queue(),
    ) { _ -> publishState() }

    init {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(true, error = null)
        registerRemoteCommands()
    }

    override fun play(media: PlayableMedia) {
        val url = NSURL.URLWithString(media.url) ?: return
        val item = AVPlayerItem(uRL = url).apply {
            nowPlayingInfo = buildMap<Any?, Any?> {
                put(MPMediaItemPropertyTitle, media.title)
                media.subtitle?.let { put(MPMediaItemPropertyArtist, it) }
                put(MPNowPlayingInfoPropertyIsLiveStream, true)
            }
        }
        player.replaceCurrentItemWithPlayerItem(item)
        player.play()
        current = media
        publishState()
        nowPlayingSession.becomeActiveIfPossibleWithCompletion(null)
    }

    override fun stop() {
        player.pause()
        player.replaceCurrentItemWithPlayerItem(null)
        current = null
        publishState()
    }

    override fun resume() {
        if (current == null) return
        player.play()
        publishState()
    }

    override fun pause() {
        player.pause()
        publishState()
    }

    private fun publishState() {
        val media = current
        _state.value = if (media == null) {
            PlaybackState()
        } else {
            val status = player.timeControlStatus
            PlaybackState(
                media = media,
                isPlaying = status != AVPlayerTimeControlStatusPaused,
                isBuffering = status == AVPlayerTimeControlStatusWaitingToPlayAtSpecifiedRate,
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
    }
}
