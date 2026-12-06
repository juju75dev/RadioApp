package com.example.radioapp.presentation.player

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.PlaybackState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerBarViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val franceInter = PlayableMedia(id = "FRANCEINTER", url = "", title = "France Inter", subtitle = "Le direct de France Inter")

    private class FakeAudioPlayer : AudioPlayer {
        private val _state = MutableStateFlow(PlaybackState())
        override val state: StateFlow<PlaybackState> = _state

        var pauseCount = 0
        var resumeCount = 0
        var stopCount = 0

        fun emit(state: PlaybackState) {
            _state.value = state
        }

        override fun play(media: PlayableMedia) = emit(PlaybackState(media, isPlaying = true))

        override fun pause() {
            pauseCount++
        }

        override fun resume() {
            resumeCount++
        }

        override fun stop() {
            stopCount++
            emit(PlaybackState())
        }
    }

    @Test
    fun `no bar while nothing is loaded`() = runTest(dispatcher) {
        val viewModel = PlayerBarViewModel(FakeAudioPlayer())
        val job = launch { viewModel.uiState.collect {} }

        assertNull(viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `exposes the title and playing state of the loaded media`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player)
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInter)
        assertEquals(PlayerBarUiState("France Inter", "Le direct de France Inter", isPlaying = true, isLoading = false, isExpanded = false), viewModel.uiState.value)

        player.emit(PlaybackState(franceInter, isPlaying = false))
        assertEquals(PlayerBarUiState("France Inter", "Le direct de France Inter", isPlaying = false, isLoading = false, isExpanded = false), viewModel.uiState.value)

        player.stop()
        assertNull(viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `click pauses when playing`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { play(franceInter) }

        PlayerBarViewModel(player).onPlayPauseClick()

        assertEquals(1, player.pauseCount)
        assertEquals(0, player.resumeCount)
    }

    @Test
    fun `click resumes when paused`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { emit(PlaybackState(franceInter, isPlaying = false)) }

        PlayerBarViewModel(player).onPlayPauseClick()

        assertEquals(0, player.pauseCount)
        assertEquals(1, player.resumeCount)
    }

    @Test
    fun `close stops the player and hides the bar`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { play(franceInter) }
        val viewModel = PlayerBarViewModel(player)
        val job = launch { viewModel.uiState.collect {} }

        viewModel.onCloseClick()

        assertEquals(1, player.stopCount)
        assertNull(viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `shows the loader while the player is buffering`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player)
        val job = launch { viewModel.uiState.collect {} }

        player.emit(PlaybackState(franceInter, isPlaying = true, isBuffering = true))
        assertEquals(
            PlayerBarUiState("France Inter", "Le direct de France Inter", isPlaying = true, isLoading = true, isExpanded = false),
            viewModel.uiState.value,
        )

        player.emit(PlaybackState(franceInter, isPlaying = true, isBuffering = false))
        assertEquals(false, viewModel.uiState.value?.isLoading)
        job.cancel()
    }

    @Test
    fun `bar click expands then collapses the bar`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { play(franceInter) }
        val viewModel = PlayerBarViewModel(player)
        val job = launch { viewModel.uiState.collect {} }
        assertEquals(false, viewModel.uiState.value?.isExpanded)

        viewModel.onBarClick()
        assertEquals(true, viewModel.uiState.value?.isExpanded)

        viewModel.onBarClick()
        assertEquals(false, viewModel.uiState.value?.isExpanded)
        job.cancel()
    }

    @Test
    fun `the next media starts collapsed after the player was closed while expanded`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { play(franceInter) }
        val viewModel = PlayerBarViewModel(player)
        val job = launch { viewModel.uiState.collect {} }
        viewModel.onBarClick()

        player.stop()
        assertNull(viewModel.uiState.value)

        player.play(franceInter)
        assertEquals(false, viewModel.uiState.value?.isExpanded)
        job.cancel()
    }
}
