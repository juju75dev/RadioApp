package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.RadioLive
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetRadioLivesUseCaseTest {

    @Test
    fun `returns the lives exposed by the repository`() = runTest {
        val expected = listOf(RadioLive(id = "1", title = "Title", author = "Author"))
        val repository = object : RadioLiveRepository {
            override fun observeRadioLives(): Flow<List<RadioLive>> = flowOf(expected)
        }

        val result = GetRadioLivesUseCase(repository)().first()

        assertEquals(expected, result)
    }
}
