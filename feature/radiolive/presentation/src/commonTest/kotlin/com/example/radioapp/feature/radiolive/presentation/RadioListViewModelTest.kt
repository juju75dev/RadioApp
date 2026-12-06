package com.example.radioapp.feature.radiolive.presentation

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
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

        override fun play(radio: Radio) {
            played += radio
        }

        override fun stop() = Unit
    }

    private fun viewModel(
        result: Result<List<Radio>> = Result.success(emptyList()),
        player: RadioPlayer = FakePlayer(),
    ) = RadioListViewModel(
        GetRadiosUseCase(
            object : RadioLiveRepository {
                override suspend fun getRadios(): Result<List<Radio>> = result
            },
        ),
        PlayRadioUseCase(player),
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
}
