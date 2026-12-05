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
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.replaceCurrentItemWithPlayerItem
import platform.Foundation.NSURL
import platform.MediaPlayer.MPMediaItemPropertyArtist
import platform.MediaPlayer.MPMediaItemPropertyTitle
import platform.MediaPlayer.MPNowPlayingInfoPropertyIsLiveStream
import platform.MediaPlayer.MPNowPlayingSession
import platform.MediaPlayer.nowPlayingInfo
import platform.MediaPlayer.MPRemoteCommandHandlerStatusCommandFailed
import platform.MediaPlayer.MPRemoteCommandHandlerStatusSuccess

@OptIn(ExperimentalForeignApi::class)
internal class AvAudioPlayer : AudioPlayer {

    private val player = AVPlayer()
    private val nowPlayingSession = MPNowPlayingSession(players = listOf(player)).apply {
        automaticallyPublishesNowPlayingInfo = true
    }
    private var current: PlayableMedia? = null
    private val _state = MutableStateFlow(PlaybackState())

    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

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
        _state.value = PlaybackState(media = media, isPlaying = true)
        nowPlayingSession.becomeActiveIfPossibleWithCompletion(null)
    }

    override fun stop() {
        player.pause()
        player.replaceCurrentItemWithPlayerItem(null)
        current = null
        _state.value = PlaybackState()
    }

    override fun resume() {
        if (current == null) return
        player.play()
        _state.value = _state.value.copy(isPlaying = true)
    }

    override fun pause() {
        player.pause()
        _state.value = _state.value.copy(isPlaying = false)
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
}
