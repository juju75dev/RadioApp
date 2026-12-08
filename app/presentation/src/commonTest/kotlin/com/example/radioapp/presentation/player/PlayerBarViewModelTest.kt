package com.example.radioapp.presentation.player

import androidx.lifecycle.viewModelScope
import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.PlayerMedia
import com.example.radioapp.domain.entity.Program
import com.example.radioapp.domain.repository.CarConnectionRepository
import com.example.radioapp.domain.repository.PlayerRepository
import com.example.radioapp.domain.usecase.GetPlayerProgramUseCase
import com.example.radioapp.domain.usecase.ObserveCarConnectionUseCase
import com.example.radioapp.domain.usecase.ObservePlayerUseCase
import com.example.radioapp.domain.usecase.StopPlayerUseCase
import com.example.radioapp.domain.usecase.TogglePlayPauseUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerBarViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val franceInter = TestMedia(id = "FRANCEINTER", title = "France Inter", subtitle = "Le direct de France Inter")

    private fun interface ProgramSource {
        suspend fun current(): Result<Program?>
    }

    private data class TestMedia(val id: String, val title: String, val subtitle: String?, val programSource: ProgramSource? = null) {
        fun toPlayerMedia() = PlayerMedia(id = id, title = title, subtitle = subtitle, hasProgram = programSource != null)
    }

    private class FakePlayerRepository : PlayerRepository {
        private var loaded: TestMedia? = null
        private val state = MutableStateFlow(Player())
        override val player: Flow<Player> = state

        var pauseCount = 0
        var resumeCount = 0
        var stopCount = 0

        fun emit(media: TestMedia?, isPlaying: Boolean, isBuffering: Boolean = false) {
            loaded = media
            state.value = Player(media?.toPlayerMedia(), isPlaying, isBuffering)
        }

        fun play(media: TestMedia) = emit(media, isPlaying = true)

        override fun pause() {
            pauseCount++
        }

        override fun resume() {
            resumeCount++
        }

        override fun stop() {
            stopCount++
            emit(null, isPlaying = false)
        }

        override suspend fun currentProgram(mediaId: String): Result<Program?> =
            loaded?.takeIf { it.id == mediaId }?.programSource?.current() ?: Result.success(null)
    }

    private fun PlayerBarViewModel.clear() = viewModelScope.cancel()

    private fun barViewModel(
        player: FakePlayerRepository,
        observeCarConnection: ObserveCarConnectionUseCase = notInCar(),
    ) = PlayerBarViewModel(
        togglePlayPause = TogglePlayPauseUseCase(player),
        stopPlayer = StopPlayerUseCase(player),
        getPlayerProgram = GetPlayerProgramUseCase(player),
        observePlayer = ObservePlayerUseCase(player),
        observeCarConnection = observeCarConnection,
    )

    @Test
    fun `no bar while nothing is loaded`() = runTest(dispatcher) {
        val viewModel = barViewModel(FakePlayerRepository())

        assertFalse(viewModel.uiState.value.isVisible)
        viewModel.clear()
    }

    @Test
    fun `exposes the title and playing state of the loaded media`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)

        player.play(franceInter)
        assertEquals(PlayerBarUiState(isVisible = true, title = "France Inter", description = "Le direct de France Inter", isPlaying = true, isLoading = false, isExpanded = false), viewModel.uiState.value)

        player.emit(franceInter, isPlaying = false)
        assertEquals(PlayerBarUiState(isVisible = true, title = "France Inter", description = "Le direct de France Inter", isPlaying = false, isLoading = false, isExpanded = false), viewModel.uiState.value)

        player.stop()
        assertFalse(viewModel.uiState.value.isVisible)
        viewModel.clear()
    }

    @Test
    fun `click pauses when playing`() = runTest(dispatcher) {
        val player = FakePlayerRepository().apply { play(franceInter) }

        barViewModel(player).onHandleIntent(PlayerBarIntent.TogglePlayPause)

        assertEquals(1, player.pauseCount)
        assertEquals(0, player.resumeCount)
    }

    @Test
    fun `click resumes when paused`() = runTest(dispatcher) {
        val player = FakePlayerRepository().apply { emit(franceInter, isPlaying = false) }

        barViewModel(player).onHandleIntent(PlayerBarIntent.TogglePlayPause)

        assertEquals(0, player.pauseCount)
        assertEquals(1, player.resumeCount)
    }

    @Test
    fun `close stops the player and hides the bar`() = runTest(dispatcher) {
        val player = FakePlayerRepository().apply { play(franceInter) }
        val viewModel = barViewModel(player)

        viewModel.onHandleIntent(PlayerBarIntent.Close)

        assertEquals(1, player.stopCount)
        assertFalse(viewModel.uiState.value.isVisible)
        viewModel.clear()
    }

    @Test
    fun `shows the loader while the player is buffering`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)

        player.emit(franceInter, isPlaying = true, isBuffering = true)
        assertEquals(
            PlayerBarUiState(isVisible = true, title = "France Inter", description = "Le direct de France Inter", isPlaying = true, isLoading = true, isExpanded = false),
            viewModel.uiState.value,
        )

        player.emit(franceInter, isPlaying = true, isBuffering = false)
        assertEquals(false, viewModel.uiState.value.isLoading)
        viewModel.clear()
    }

    @Test
    fun `bar click expands then collapses the bar`() = runTest(dispatcher) {
        val player = FakePlayerRepository().apply { play(franceInter) }
        val viewModel = barViewModel(player)
        assertEquals(false, viewModel.uiState.value.isExpanded)

        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)
        assertEquals(true, viewModel.uiState.value.isExpanded)

        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)
        assertEquals(false, viewModel.uiState.value.isExpanded)
        viewModel.clear()
    }

    @Test
    fun `the content stays while the bar hides`() = runTest(dispatcher) {
        val player = FakePlayerRepository().apply { play(franceInter) }
        val viewModel = barViewModel(player)
        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)

        player.stop()

        assertFalse(viewModel.uiState.value.isVisible)
        assertEquals("France Inter", viewModel.uiState.value.title)
        assertEquals(true, viewModel.uiState.value.isExpanded)
        viewModel.clear()
    }

    @Test
    fun `the next media starts collapsed after the player was closed while expanded`() = runTest(dispatcher) {
        val player = FakePlayerRepository().apply { play(franceInter) }
        val viewModel = barViewModel(player)
        viewModel.onHandleIntent(PlayerBarIntent.ToggleExpanded)

        player.stop()
        assertFalse(viewModel.uiState.value.isVisible)

        player.play(franceInter)
        assertEquals(false, viewModel.uiState.value.isExpanded)
        viewModel.clear()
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
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)

        player.play(franceInterWith(FakeProgramSource(laGrandeTable)))

        assertEquals("La Grande Table", viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `has no program until the source answers`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val answer = CompletableDeferred<Result<Program?>>()
        val viewModel = barViewModel(player)

        player.play(franceInterWith { answer.await() })
        assertNull(viewModel.uiState.value.program)

        answer.complete(Result.success(laGrandeTable))
        assertEquals("La Grande Table", viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `refreshes the program when it ends`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val source = FakeProgramSource(
            Program("La Grande Table", endsInMillis = 120_000),
            Program("Le Masque et la Plume", endsInMillis = 3_600_000),
        )
        val viewModel = barViewModel(player)
        player.play(franceInterWith(source))

        advanceTimeBy(100_000.milliseconds)
        runCurrent()
        assertEquals("La Grande Table", viewModel.uiState.value.program)
        assertEquals(1, source.calls)

        advanceTimeBy(30_000.milliseconds)
        runCurrent()
        assertEquals("Le Masque et la Plume", viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `keeps the known program and retries after a failure`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val source = FakeProgramSource(
            Program("La Grande Table", endsInMillis = 120_000),
            IllegalStateException("offline"),
            Program("Le Masque et la Plume", endsInMillis = 3_600_000),
        )
        val viewModel = barViewModel(player)
        player.play(franceInterWith(source))

        advanceTimeBy(130_000.milliseconds)
        runCurrent()
        assertEquals(2, source.calls)
        assertEquals("La Grande Table", viewModel.uiState.value.program)

        advanceTimeBy(61_000.milliseconds)
        runCurrent()
        assertEquals(3, source.calls)
        assertEquals("Le Masque et la Plume", viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `a media without program keeps no program`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val source = FakeProgramSource(null)
        val viewModel = barViewModel(player)

        player.play(franceInterWith(source))

        assertNull(viewModel.uiState.value.program)
        assertEquals(1, source.calls)
        viewModel.clear()
    }

    @Test
    fun `a media without source has no program and nothing is requested`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)

        player.play(franceInter)
        advanceTimeBy(700_000.milliseconds)
        runCurrent()

        assertNull(viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `each media uses the source given by its own feature`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val podcast = TestMedia(
            id = "PODCAST_1",
            title = "Un podcast",
            subtitle = null,
            programSource = FakeProgramSource(Program("Épisode 12")),
        )
        val viewModel = barViewModel(player)

        player.play(franceInterWith(FakeProgramSource(laGrandeTable)))
        assertEquals("La Grande Table", viewModel.uiState.value.program)

        player.play(podcast)
        assertEquals("Épisode 12", viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `the program of the previous radio is never shown for the next one`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val fip = TestMedia(id = "FIP", title = "FIP", subtitle = null, programSource = FakeProgramSource(null))
        val viewModel = barViewModel(player)

        player.play(franceInterWith(FakeProgramSource(laGrandeTable)))
        assertEquals("La Grande Table", viewModel.uiState.value.program)

        player.play(fip)
        assertNull(viewModel.uiState.value.program)
        viewModel.clear()
    }

    @Test
    fun `the program is cleared when the player stops`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)
        val media = franceInterWith(FakeProgramSource(laGrandeTable))
        player.play(media)

        player.stop()
        assertFalse(viewModel.uiState.value.isVisible)

        player.play(media)
        assertEquals("La Grande Table", viewModel.uiState.value.program)
        viewModel.clear()
    }

    private val halfWay = Program("La Grande Table", elapsedMillis = 1_800_000, endsInMillis = 1_800_000)

    @Test
    fun `shows how far the program has gone`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)

        player.play(franceInterWith(FakeProgramSource(halfWay)))

        assertEquals(0.5f, viewModel.uiState.value.programProgress)
        viewModel.clear()
    }

    @Test
    fun `the progress advances with time`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)
        player.play(franceInterWith(FakeProgramSource(halfWay)))

        advanceTimeBy(590_000.milliseconds)
        runCurrent()

        assertEquals(0.664f, viewModel.uiState.value.programProgress)
        viewModel.clear()
    }

    @Test
    fun `the progress is corrected when the program is read again`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val source = FakeProgramSource(
            Program("La Grande Table", elapsedMillis = 600_000, endsInMillis = 60_000),
            Program("Le Masque et la Plume", elapsedMillis = 0, endsInMillis = 3_600_000),
        )
        val viewModel = barViewModel(player)
        player.play(franceInterWith(source))
        assertEquals(0.909f, viewModel.uiState.value.programProgress)

        advanceTimeBy(66_000.milliseconds)
        runCurrent()

        assertEquals("Le Masque et la Plume", viewModel.uiState.value.program)
        assertEquals(0f, viewModel.uiState.value.programProgress)
        viewModel.clear()
    }

    @Test
    fun `the progress never goes past the end`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val source = FakeProgramSource(Program("La Grande Table", elapsedMillis = 590_000, endsInMillis = 10_000), IllegalStateException("offline"))
        val viewModel = barViewModel(player)
        player.play(franceInterWith(source))

        advanceTimeBy(35_000.milliseconds)
        runCurrent()

        assertEquals(1f, viewModel.uiState.value.programProgress)
        viewModel.clear()
    }

    @Test
    fun `keeps the progress going after a failed refresh`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val source = FakeProgramSource(halfWay, IllegalStateException("offline"))
        val viewModel = barViewModel(player)
        player.play(franceInterWith(source))

        advanceTimeBy(610_000.milliseconds)
        runCurrent()

        assertEquals("La Grande Table", viewModel.uiState.value.program)
        assertEquals(0.669f, viewModel.uiState.value.programProgress)
        viewModel.clear()
    }

    @Test
    fun `has no progress when the duration is unknown`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player)

        player.play(franceInterWith(FakeProgramSource(Program("La Grande Table", endsInMillis = 120_000))))

        assertEquals("La Grande Table", viewModel.uiState.value.program)
        assertNull(viewModel.uiState.value.programProgress)
        viewModel.clear()
    }

    @Test
    fun `has no progress without a program and clears it with the media`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val fip = TestMedia(id = "FIP", title = "FIP", subtitle = null, programSource = FakeProgramSource(null))
        val viewModel = barViewModel(player)

        player.play(franceInterWith(FakeProgramSource(halfWay)))
        assertEquals(0.5f, viewModel.uiState.value.programProgress)

        player.play(fip)
        assertNull(viewModel.uiState.value.programProgress)

        player.stop()
        assertFalse(viewModel.uiState.value.isVisible)
        viewModel.clear()
    }

    @Test
    fun `the car icon follows the connection to a car`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val car = FakeCarConnectionRepository(connected = false)
        val viewModel = barViewModel(player, ObserveCarConnectionUseCase(car))
        player.play(franceInter)
        assertEquals(false, viewModel.uiState.value.isCarConnected)

        car.connected.value = true
        assertEquals(true, viewModel.uiState.value.isCarConnected)

        car.connected.value = false
        assertEquals(false, viewModel.uiState.value.isCarConnected)
        viewModel.clear()
    }

    @Test
    fun `a car already connected when the player starts is shown at once`() = runTest(dispatcher) {
        val player = FakePlayerRepository()
        val viewModel = barViewModel(player, ObserveCarConnectionUseCase(FakeCarConnectionRepository(connected = true)))

        player.play(franceInter)

        assertEquals(true, viewModel.uiState.value.isCarConnected)
        viewModel.clear()
    }

    @Test
    fun `connecting a car does not show the bar by itself`() = runTest(dispatcher) {
        val car = FakeCarConnectionRepository(connected = false)
        val viewModel = barViewModel(FakePlayerRepository(), ObserveCarConnectionUseCase(car))

        car.connected.value = true

        assertFalse(viewModel.uiState.value.isVisible)
        viewModel.clear()
    }
}
