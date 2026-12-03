package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetRadiosUseCaseTest {

    @Test
    fun `returns the radios exposed by the repository`() = runTest {
        val expected = Result.success(emptyList<Radio>())
        val repository = object : RadioLiveRepository {
            override suspend fun getRadios(): Result<List<Radio>> = expected
        }

        val result = GetRadiosUseCase(repository)()

        assertEquals(expected, result)
    }

    @Test
    fun `propagates the failure of the repository`() = runTest {
        val failure = IllegalStateException("boom")
        val repository = object : RadioLiveRepository {
            override suspend fun getRadios(): Result<List<Radio>> = Result.failure(failure)
        }

        val result = GetRadiosUseCase(repository)()

        assertEquals(failure, result.exceptionOrNull())
    }
}
