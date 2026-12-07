package com.example.radioapp.feature.radiolive.presentation

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.player.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.repository.ProgramRepository
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import com.example.radioapp.feature.radiolive.domain.usecase.GetCurrentProgramUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.PlayRadioUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
internal class RadioListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun radio(id: String) = Radio(
        id = id,
        title = id,
        baseline = null,
        liveStream = "",
    )

    private class FakePlayer : RadioPlayer {
        val played = mutableListOf<Radio>()
        val sources = mutableListOf<ProgramSource?>()

        override fun play(radio: Radio, programSource: ProgramSource?) {
            played += radio
            sources += programSource
        }

        override fun stop() = Unit
    }

    /** Répond [result] et garde les identifiants de radio demandés. */
    private class FakeProgramRepository(
        private val result: Result<RadioProgram?> = Result.success(null),
    ) : ProgramRepository {
        val requested = mutableListOf<String>()

        override suspend fun currentProgram(radioId: String): Result<RadioProgram?> {
            requested += radioId
            return result
        }
    }

    private fun viewModel(
        result: Result<List<Radio>> = Result.success(emptyList()),
        player: RadioPlayer = FakePlayer(),
        programs: ProgramRepository = FakeProgramRepository(),
    ) = RadioListViewModel(
        GetRadiosUseCase(
            object : RadioLiveRepository {
                override suspend fun getRadios(): Result<List<Radio>> = result
            },
        ),
        PlayRadioUseCase(player),
        GetCurrentProgramUseCase(programs),
    )

    @Test
    fun `starts with no radios`() = runTest(dispatcher) {
        assertTrue(viewModel(Result.success(emptyList())).uiState.value.radios.isEmpty())
    }

    @Test
    fun `loadRadios exposes the radios returned by the use case`() = runTest(dispatcher) {
        val radios = listOf(radio("A"), radio("B"))
        val viewModel = viewModel(Result.success(radios))

        viewModel.loadRadios()
        advanceUntilIdle()

        assertEquals(radios.toImmutableList(), viewModel.uiState.value.radios)
    }

    @Test
    fun `loadRadios keeps the list empty when the use case fails`() = runTest(dispatcher) {
        val viewModel = viewModel(Result.failure(IllegalStateException("boom")))

        viewModel.loadRadios()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.radios.isEmpty())
    }

    @Test
    fun `onRadioClick plays the clicked radio`() = runTest(dispatcher) {
        val player = FakePlayer()
        val radio = radio("A")

        viewModel(player = player).onRadioClick(radio)

        assertEquals(listOf(radio), player.played)
    }

    @Test
    fun `is not loading before loadRadios is called`() = runTest(dispatcher) {
        assertFalse(viewModel().uiState.value.isLoading)
    }

    @Test
    fun `is loading while the request is in flight then stops after success`() = runTest(dispatcher) {
        val response = CompletableDeferred<Result<List<Radio>>>()
        val viewModel = RadioListViewModel(
            GetRadiosUseCase(
                object : RadioLiveRepository {
                    override suspend fun getRadios(): Result<List<Radio>> = response.await()
                },
            ),
            PlayRadioUseCase(FakePlayer()),
            GetCurrentProgramUseCase(FakeProgramRepository()),
        )

        viewModel.loadRadios()
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoading)

        response.complete(Result.success(listOf(radio("A"))))
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.radios.size)
    }

    @Test
    fun `stops loading after a failure`() = runTest(dispatcher) {
        val viewModel = viewModel(Result.failure(IllegalStateException("boom")))

        viewModel.loadRadios()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `has no error before loadRadios is called`() = runTest(dispatcher) {
        assertFalse(viewModel().uiState.value.hasError)
    }

    @Test
    fun `has no error after a success`() = runTest(dispatcher) {
        val viewModel = viewModel(Result.success(listOf(radio("A"))))

        viewModel.loadRadios()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hasError)
    }

    @Test
    fun `reports an error after a failure`() = runTest(dispatcher) {
        val viewModel = viewModel(Result.failure(IllegalStateException("boom")))

        viewModel.loadRadios()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.hasError)
    }

    @Test
    fun `retrying clears the error while loading then shows the radios`() = runTest(dispatcher) {
        var response: Result<List<Radio>> = Result.failure(IllegalStateException("boom"))
        val gate = CompletableDeferred<Unit>()
        val viewModel = RadioListViewModel(
            GetRadiosUseCase(
                object : RadioLiveRepository {
                    override suspend fun getRadios(): Result<List<Radio>> {
                        if (response.isSuccess) gate.await()
                        return response
                    }
                },
            ),
            PlayRadioUseCase(FakePlayer()),
            GetCurrentProgramUseCase(FakeProgramRepository()),
        )
        viewModel.loadRadios()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.hasError)

        response = Result.success(listOf(radio("A")))
        viewModel.loadRadios()
        runCurrent()
        assertFalse(viewModel.uiState.value.hasError)
        assertTrue(viewModel.uiState.value.isLoading)

        gate.complete(Unit)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.hasError)
        assertEquals(1, viewModel.uiState.value.radios.size)
    }

    @Test
    fun `a failed reload keeps the radios already loaded`() = runTest(dispatcher) {
        var response: Result<List<Radio>> = Result.success(listOf(radio("A")))
        val viewModel = RadioListViewModel(
            GetRadiosUseCase(
                object : RadioLiveRepository {
                    override suspend fun getRadios(): Result<List<Radio>> = response
                },
            ),
            PlayRadioUseCase(FakePlayer()),
            GetCurrentProgramUseCase(FakeProgramRepository()),
        )
        viewModel.loadRadios()
        advanceUntilIdle()

        response = Result.failure(IllegalStateException("boom"))
        viewModel.loadRadios()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.radios.size)
    }

    @Test
    fun `onRadioClick hands the player a source for the program of that radio`() = runTest(dispatcher) {
        val player = FakePlayer()
        val programs = FakeProgramRepository(Result.success(RadioProgram("La Grande Table", endsInMillis = 120_000)))

        viewModel(player = player, programs = programs).onRadioClick(radio("FRANCEINTER"))

        val source = player.sources.single()
        assertEquals(RadioProgram("La Grande Table", endsInMillis = 120_000), source?.current()?.getOrThrow())
        assertEquals(listOf("FRANCEINTER"), programs.requested)
    }

    @Test
    fun `the program source only asks when the player calls it`() = runTest(dispatcher) {
        val player = FakePlayer()
        val programs = FakeProgramRepository()

        viewModel(player = player, programs = programs).onRadioClick(radio("FIP"))

        assertTrue(programs.requested.isEmpty())
    }

    @Test
    fun `the program source passes a failure on`() = runTest(dispatcher) {
        val player = FakePlayer()
        val failure = IllegalStateException("offline")

        viewModel(player = player, programs = FakeProgramRepository(Result.failure(failure))).onRadioClick(radio("FIP"))

        assertEquals(failure, player.sources.single()?.current()?.exceptionOrNull())
    }
}
