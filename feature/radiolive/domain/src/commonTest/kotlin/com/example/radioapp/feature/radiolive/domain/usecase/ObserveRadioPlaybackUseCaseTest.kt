package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayback
import com.example.radioapp.feature.radiolive.domain.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveRadioPlaybackUseCaseTest {

    private class FakePlaybackRepository(override val playback: Flow<RadioPlayback>) : PlaybackRepository

    @Test
    fun `exposes what the repository reports`() = runTest {
        val playback = MutableStateFlow(RadioPlayback(radioId = "FRANCEINTER", isPlaying = true))

        val observed = ObserveRadioPlaybackUseCase(FakePlaybackRepository(playback))().first()

        assertEquals(RadioPlayback("FRANCEINTER", isPlaying = true), observed)
    }

    @Test
    fun `follows the repository`() = runTest {
        val playback = MutableStateFlow(RadioPlayback())
        val useCase = ObserveRadioPlaybackUseCase(FakePlaybackRepository(playback))

        playback.value = RadioPlayback("FIP", isPlaying = false)

        assertEquals(RadioPlayback("FIP", isPlaying = false), useCase().first())
    }
}
