package com.example.radioapp.presentation.player

import com.example.radioapp.core.player.AudioPlayer
import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.core.player.PlaybackState
import com.example.radioapp.core.player.Program
import com.example.radioapp.core.player.ProgramSource
import com.example.radioapp.domain.repository.CarConnectionRepository
import com.example.radioapp.domain.usecase.ObserveCarConnectionUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds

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
        val viewModel = PlayerBarViewModel(FakeAudioPlayer(), notInCar())
        val job = launch { viewModel.uiState.collect {} }

        assertNull(viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `exposes the title and playing state of the loaded media`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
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

        PlayerBarViewModel(player, notInCar()).onHandleIntent(PlayerBarIntent.TogglePlayPause)

        assertEquals(1, player.pauseCount)
        assertEquals(0, player.resumeCount)
    }

    @Test
    fun `click resumes when paused`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { emit(PlaybackState(franceInter, isPlaying = false)) }

        PlayerBarViewModel(player, notInCar()).onHandleIntent(PlayerBarIntent.TogglePlayPause)

        assertEquals(0, player.pauseCount)
        assertEquals(1, player.resumeCount)
    }

    @Test
    fun `close stops the player and hides the bar`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { play(franceInter) }
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        viewModel.onHandleIntent(PlayerBarIntent.Close)

        assertEquals(1, player.stopCount)
        assertNull(viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `shows the loader while the player is buffering`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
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
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        assertEquals(false, viewModel.uiState.value?.isExpanded)

        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)
        assertEquals(true, viewModel.uiState.value?.isExpanded)

        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)
        assertEquals(false, viewModel.uiState.value?.isExpanded)
        job.cancel()
    }

    @Test
    fun `the next media starts collapsed after the player was closed while expanded`() = runTest(dispatcher) {
        val player = FakeAudioPlayer().apply { play(franceInter) }
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)

        player.stop()
        assertNull(viewModel.uiState.value)

        player.play(franceInter)
        assertEquals(false, viewModel.uiState.value?.isExpanded)
        job.cancel()
    }

    private class FakeProgramSource(vararg answers: Any?) : ProgramSource {
        private val queue = ArrayDeque(answers.toList())
        var calls = 0
            private set

        override suspend fun current(): Result<Program?> {
            calls++
            return when (val answer = if (queue.size > 1) queue.removeFirst() else queue.first()) {
                is Throwable -> Result.failure(answer)
                else -> Result.success(answer as Program?)
            }
        }
    }

    private class FakeCarConnectionRepository(connected: Boolean = false) : CarConnectionRepository {
        val connected = MutableStateFlow(connected)
        override val isConnected: Flow<Boolean> = this.connected
    }

    private fun notInCar() = ObserveCarConnectionUseCase(FakeCarConnectionRepository(connected = false))

    private val laGrandeTable = Program("La Grande Table", endsInMillis = 120_000)

    private fun franceInterWith(source: ProgramSource?) = franceInter.copy(programSource = source)

    @Test
    fun `shows the program of the media once it is known`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(FakeProgramSource(laGrandeTable)))

        assertEquals("La Grande Table", viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `has no program until the source answers`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val answer = CompletableDeferred<Result<Program?>>()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith { answer.await() })
        assertNull(viewModel.uiState.value.program)

        answer.complete(Result.success(laGrandeTable))
        assertEquals("La Grande Table", viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `refreshes the program when it ends`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val source = FakeProgramSource(
            Program("La Grande Table", endsInMillis = 120_000),
            Program("Le Masque et la Plume", endsInMillis = 3_600_000),
        )
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInterWith(source))

        advanceTimeBy(100_000.milliseconds)
        runCurrent()
        assertEquals("La Grande Table", viewModel.uiState.value?.program)
        assertEquals(1, source.calls)

        advanceTimeBy(30_000.milliseconds)
        runCurrent()
        assertEquals("Le Masque et la Plume", viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `keeps the known program and retries after a failure`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val source = FakeProgramSource(
            Program("La Grande Table", endsInMillis = 120_000),
            IllegalStateException("offline"),
            Program("Le Masque et la Plume", endsInMillis = 3_600_000),
        )
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInterWith(source))

        advanceTimeBy(130_000.milliseconds)
        runCurrent()
        assertEquals(2, source.calls)
        assertEquals("La Grande Table", viewModel.uiState.value?.program)

        advanceTimeBy(61_000.milliseconds)
        runCurrent()
        assertEquals(3, source.calls)
        assertEquals("Le Masque et la Plume", viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `a media without program keeps no program`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val source = FakeProgramSource(null)
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(source))

        assertNull(viewModel.uiState.value?.program)
        assertEquals(1, source.calls)
        job.cancel()
    }

    @Test
    fun `a media without source has no program and nothing is requested`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInter)
        advanceTimeBy(700_000.milliseconds)
        runCurrent()

        assertNull(viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `each media uses the source given by its own feature`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val podcast = PlayableMedia(
            id = "PODCAST_1",
            url = "",
            title = "Un podcast",
            subtitle = null,
            programSource = FakeProgramSource(Program("Épisode 12")),
        )
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(FakeProgramSource(laGrandeTable)))
        assertEquals("La Grande Table", viewModel.uiState.value?.program)

        player.play(podcast)
        assertEquals("Épisode 12", viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `the program of the previous radio is never shown for the next one`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val fip = PlayableMedia(id = "FIP", url = "", title = "FIP", subtitle = null, programSource = FakeProgramSource(null))
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(FakeProgramSource(laGrandeTable)))
        assertEquals("La Grande Table", viewModel.uiState.value?.program)

        player.play(fip)
        assertNull(viewModel.uiState.value?.program)
        job.cancel()
    }

    @Test
    fun `the program is cleared when the player stops`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        val media = franceInterWith(FakeProgramSource(laGrandeTable))
        player.play(media)

        player.stop()
        assertNull(viewModel.uiState.value)

        player.play(media)
        assertEquals("La Grande Table", viewModel.uiState.value?.program)
        job.cancel()
    }

    private val halfWay = Program("La Grande Table", elapsedMillis = 1_800_000, endsInMillis = 1_800_000)

    @Test
    fun `shows how far the program has gone`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(FakeProgramSource(halfWay)))

        assertEquals(0.5f, viewModel.uiState.value?.programProgress)
        job.cancel()
    }

    @Test
    fun `the progress advances with time`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInterWith(FakeProgramSource(halfWay)))

        advanceTimeBy(590_000.milliseconds)
        runCurrent()

        assertEquals(0.664f, viewModel.uiState.value?.programProgress)
        job.cancel()
    }

    @Test
    fun `the progress is corrected when the program is read again`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val source = FakeProgramSource(
            Program("La Grande Table", elapsedMillis = 600_000, endsInMillis = 60_000),
            Program("Le Masque et la Plume", elapsedMillis = 0, endsInMillis = 3_600_000),
        )
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInterWith(source))
        assertEquals(0.909f, viewModel.uiState.value?.programProgress)

        advanceTimeBy(66_000.milliseconds)
        runCurrent()

        assertEquals("Le Masque et la Plume", viewModel.uiState.value?.program)
        assertEquals(0f, viewModel.uiState.value?.programProgress)
        job.cancel()
    }

    @Test
    fun `the progress never goes past the end`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val source = FakeProgramSource(Program("La Grande Table", elapsedMillis = 590_000, endsInMillis = 10_000), IllegalStateException("offline"))
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInterWith(source))

        advanceTimeBy(35_000.milliseconds)
        runCurrent()

        assertEquals(1f, viewModel.uiState.value?.programProgress)
        job.cancel()
    }

    @Test
    fun `keeps the progress going after a failed refresh`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val source = FakeProgramSource(halfWay, IllegalStateException("offline"))
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInterWith(source))

        advanceTimeBy(610_000.milliseconds)
        runCurrent()

        assertEquals("La Grande Table", viewModel.uiState.value?.program)
        assertEquals(0.669f, viewModel.uiState.value?.programProgress)
        job.cancel()
    }

    @Test
    fun `has no progress when the duration is unknown`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(FakeProgramSource(Program("La Grande Table", endsInMillis = 120_000))))

        assertEquals("La Grande Table", viewModel.uiState.value?.program)
        assertNull(viewModel.uiState.value?.programProgress)
        job.cancel()
    }

    @Test
    fun `has no progress without a program and clears it with the media`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val fip = PlayableMedia(id = "FIP", url = "", title = "FIP", subtitle = null, programSource = FakeProgramSource(null))
        val viewModel = PlayerBarViewModel(player, notInCar())
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInterWith(FakeProgramSource(halfWay)))
        assertEquals(0.5f, viewModel.uiState.value?.programProgress)

        player.play(fip)
        assertNull(viewModel.uiState.value?.programProgress)

        player.stop()
        assertNull(viewModel.uiState.value)
        job.cancel()
    }

    @Test
    fun `the car icon follows the connection to a car`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val car = FakeCarConnectionRepository(connected = false)
        val viewModel = PlayerBarViewModel(player, ObserveCarConnectionUseCase(car))
        val job = launch { viewModel.uiState.collect {} }
        player.play(franceInter)
        assertEquals(false, viewModel.uiState.value?.isCarConnected)

        car.connected.value = true
        assertEquals(true, viewModel.uiState.value?.isCarConnected)

        car.connected.value = false
        assertEquals(false, viewModel.uiState.value?.isCarConnected)
        job.cancel()
    }

    @Test
    fun `a car already connected when the player starts is shown at once`() = runTest(dispatcher) {
        val player = FakeAudioPlayer()
        val viewModel = PlayerBarViewModel(player, ObserveCarConnectionUseCase(FakeCarConnectionRepository(connected = true)))
        val job = launch { viewModel.uiState.collect {} }

        player.play(franceInter)

        assertEquals(true, viewModel.uiState.value?.isCarConnected)
        job.cancel()
    }

    @Test
    fun `connecting a car does not show the bar by itself`() = runTest(dispatcher) {
        val car = FakeCarConnectionRepository(connected = false)
        val viewModel = PlayerBarViewModel(FakeAudioPlayer(), ObserveCarConnectionUseCase(car))
        val job = launch { viewModel.uiState.collect {} }

        car.connected.value = true

        assertNull(viewModel.uiState.value)
        job.cancel()
    }
}
