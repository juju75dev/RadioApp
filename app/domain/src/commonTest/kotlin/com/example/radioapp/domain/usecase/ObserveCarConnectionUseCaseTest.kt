package com.example.radioapp.domain.usecase

import com.example.radioapp.domain.repository.CarConnectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObserveCarConnectionUseCaseTest {

    private class FakeCarConnectionRepository(override val isConnected: Flow<Boolean>) : CarConnectionRepository

    @Test
    fun `exposes the connection of the repository`() = runTest {
        val connected = MutableStateFlow(true)

        assertEquals(true, ObserveCarConnectionUseCase(FakeCarConnectionRepository(connected))().first())
    }

    @Test
    fun `follows the connection`() = runTest {
        val connected = MutableStateFlow(true)
        val useCase = ObserveCarConnectionUseCase(FakeCarConnectionRepository(connected))

        connected.value = false

        assertEquals(false, useCase().first())
    }
}
