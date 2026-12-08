package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveRadioPlayerUseCaseTest {

    private class FakeRadioPlayerRepository(override val player: Flow<RadioPlayer>) : RadioPlayerRepository {
        override fun play(radio: Radio, programSource: ProgramSource?, artwork: ByteArray?) = Unit

        override fun stop() = Unit
    }

    @Test
    fun `exposes what the repository reports`() = runTest {
        val playback = MutableStateFlow(RadioPlayer(radioId = "FRANCEINTER", isPlaying = true))

        val observed = ObserveRadioPlayerUseCase(FakeRadioPlayerRepository(playback))().first()

        assertEquals(RadioPlayer("FRANCEINTER", isPlaying = true), observed)
    }

    @Test
    fun `follows the repository`() = runTest {
        val playback = MutableStateFlow(RadioPlayer())
        val useCase = ObserveRadioPlayerUseCase(FakeRadioPlayerRepository(playback))

        playback.value = RadioPlayer("FIP", isPlaying = false)

        assertEquals(RadioPlayer("FIP", isPlaying = false), useCase().first())
    }
}
