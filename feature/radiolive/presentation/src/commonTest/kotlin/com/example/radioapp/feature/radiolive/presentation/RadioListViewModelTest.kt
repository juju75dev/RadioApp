package com.example.radioapp.feature.radiolive.presentation

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.ObserveRadioPlayerUseCase
import com.example.radioapp.feature.radiolive.domain.usecase.PlayRadioUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import kotlin.test.assertNull
import kotlin.test.assertSame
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

    private class FakePlayer : RadioPlayerRepository {
        /** Ce que joue le lecteur, piloté par les tests. */
        val state = MutableStateFlow(RadioPlayer())
        override val player: Flow<RadioPlayer> = state

        val played = mutableListOf<Radio>()
        val artworks = mutableListOf<ByteArray?>()

        override fun play(radio: Radio, artwork: ByteArray?) {
            played += radio
            artworks += artwork
        }

        override fun stop() = Unit
    }

    private fun viewModel(
        result: Result<List<Radio>> = Result.success(emptyList()),
        player: RadioPlayerRepository = FakePlayer(),
    ) = RadioListViewModel(
        GetRadiosUseCase(
            object : RadioLiveRepository {
                override suspend fun getRadios(): Result<List<Radio>> = result
            },
        ),
        PlayRadioUseCase(player),
        ObserveRadioPlayerUseCase(player),
    )

    @Test
    fun `starts with no radios`() = runTest(dispatcher) {
        assertTrue(viewModel(Result.success(emptyList())).uiState.value.radios.isEmpty())
    }

    @Test
    fun `loadRadios exposes the radios returned by the use case`() = runTest(dispatcher) {
        val radios = listOf(radio("A"), radio("B"))
        val viewModel = viewModel(Result.success(radios))

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        assertEquals(radios.toImmutableList(), viewModel.uiState.value.radios)
    }

    @Test
    fun `loadRadios keeps the list empty when the use case fails`() = runTest(dispatcher) {
        val viewModel = viewModel(Result.failure(IllegalStateException("boom")))

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.radios.isEmpty())
    }

    @Test
    fun `onRadioClick plays the clicked radio`() = runTest(dispatcher) {
        val player = FakePlayer()
        val radio = radio("A")

        viewModel(player = player).onHandleIntent(RadioListIntent.PlayRadio(radio))

        assertEquals(listOf(radio), player.played)
    }

    @Test
    fun `is not loading before loadRadios is called`() = runTest(dispatcher) {
        assertFalse(viewModel().uiState.value.isLoading)
    }

    @Test
    fun `is loading while the request is in flight then stops after success`() = runTest(dispatcher) {
        val response = CompletableDeferred<Result<List<Radio>>>()
        val player = FakePlayer()
        val viewModel = RadioListViewModel(
            GetRadiosUseCase(
                object : RadioLiveRepository {
                    override suspend fun getRadios(): Result<List<Radio>> = response.await()
                },
            ),
            PlayRadioUseCase(player),
            ObserveRadioPlayerUseCase(player),
        )

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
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

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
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

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.hasError)
    }

    @Test
    fun `reports an error after a failure`() = runTest(dispatcher) {
        val viewModel = viewModel(Result.failure(IllegalStateException("boom")))

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.hasError)
    }

    @Test
    fun `retrying clears the error while loading then shows the radios`() = runTest(dispatcher) {
        var response: Result<List<Radio>> = Result.failure(IllegalStateException("boom"))
        val gate = CompletableDeferred<Unit>()
        val player = FakePlayer()
        val viewModel = RadioListViewModel(
            GetRadiosUseCase(
                object : RadioLiveRepository {
                    override suspend fun getRadios(): Result<List<Radio>> {
                        if (response.isSuccess) gate.await()
                        return response
                    }
                },
            ),
            PlayRadioUseCase(player),
            ObserveRadioPlayerUseCase(player),
        )
        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.hasError)

        response = Result.success(listOf(radio("A")))
        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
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
        val player = FakePlayer()
        val viewModel = RadioListViewModel(
            GetRadiosUseCase(
                object : RadioLiveRepository {
                    override suspend fun getRadios(): Result<List<Radio>> = response
                },
            ),
            PlayRadioUseCase(player),
            ObserveRadioPlayerUseCase(player),
        )
        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        response = Result.failure(IllegalStateException("boom"))
        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.radios.size)
    }

    @Test
    fun `no radio is playing before the player has anything`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.playingRadioId)
        assertFalse(viewModel.uiState.value.isPlaying)
    }

    @Test
    fun `follows the radio loaded in the player`() = runTest(dispatcher) {
        val player = FakePlayer()
        val viewModel = viewModel(player = player)
        advanceUntilIdle()

        player.state.value = RadioPlayer("FRANCEINTER", isPlaying = true)
        advanceUntilIdle()
        assertEquals("FRANCEINTER", viewModel.uiState.value.playingRadioId)
        assertTrue(viewModel.uiState.value.isPlaying)

        player.state.value = RadioPlayer("FRANCEINTER", isPlaying = false)
        advanceUntilIdle()
        assertEquals("FRANCEINTER", viewModel.uiState.value.playingRadioId)
        assertFalse(viewModel.uiState.value.isPlaying)

        player.state.value = RadioPlayer()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.playingRadioId)
    }

    @Test
    fun `changing radio moves the playing radio`() = runTest(dispatcher) {
        val player = FakePlayer()
        val viewModel = viewModel(player = player)

        player.state.value = RadioPlayer("FRANCEINTER", isPlaying = true)
        advanceUntilIdle()
        player.state.value = RadioPlayer("FIP", isPlaying = true)
        advanceUntilIdle()

        assertEquals("FIP", viewModel.uiState.value.playingRadioId)
    }

    @Test
    fun `loading the radios keeps the playing radio`() = runTest(dispatcher) {
        val player = FakePlayer()
        val viewModel = viewModel(result = Result.success(listOf(radio("FIP"))), player = player)
        player.state.value = RadioPlayer("FIP", isPlaying = true)
        advanceUntilIdle()

        viewModel.onHandleIntent(RadioListIntent.LoadRadios)
        advanceUntilIdle()

        assertEquals("FIP", viewModel.uiState.value.playingRadioId)
        assertEquals(1, viewModel.uiState.value.radios.size)
    }

    @Test
    fun `onRadioClick hands the artwork to the player`() = runTest(dispatcher) {
        val player = FakePlayer()
        val artwork = byteArrayOf(1, 2, 3)

        viewModel(player = player).onHandleIntent(RadioListIntent.PlayRadio(radio("FRANCEINTER"), artwork))

        assertSame(artwork, player.artworks.single())
    }

    @Test
    fun `onRadioClick plays without artwork when there is none yet`() = runTest(dispatcher) {
        val player = FakePlayer()

        viewModel(player = player).onHandleIntent(RadioListIntent.PlayRadio(radio("FRANCEINTER")))

        assertNull(player.artworks.single())
        assertEquals(1, player.played.size)
    }
}
