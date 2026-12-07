package com.example.radioapp.feature.radiolive.data.remote.mapper

import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import com.example.radioapp.feature.radiolive.data.remote.dto.DiffusionDto
import com.example.radioapp.feature.radiolive.data.remote.dto.RadioLiveShowDto
import com.example.radioapp.feature.radiolive.data.remote.dto.ShowDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RadioLiveShowMapperTest {

    @Test
    fun `uses the show title as the program`() {
        val show = RadioLiveShowDto(start = 700, end = 1_100, diffusion = DiffusionDto("Épisode du jour", ShowDto("La Grande Table")))

        assertEquals(
            RadioProgram("La Grande Table", elapsedMillis = 300_000, endsInMillis = 100_000),
            show.toProgram(nowSeconds = 1_000),
        )
    }

    @Test
    fun `falls back to the diffusion title without a show`() {
        val show = RadioLiveShowDto(diffusion = DiffusionDto("Épisode du jour", show = null))

        assertEquals(RadioProgram("Épisode du jour"), show.toProgram(nowSeconds = 1_000))
    }

    @Test
    fun `has no program without a diffusion`() {
        assertNull(RadioLiveShowDto(start = 1, end = 2, diffusion = null).toProgram(nowSeconds = 1_000))
    }

    @Test
    fun `never reports a negative remaining time`() {
        val show = RadioLiveShowDto(end = 900, diffusion = DiffusionDto("X", ShowDto("Émission")))

        assertEquals(0L, show.toProgram(nowSeconds = 1_000)?.endsInMillis)
    }

    @Test
    fun `never reports a negative elapsed time`() {
        val show = RadioLiveShowDto(start = 1_100, diffusion = DiffusionDto("X", ShowDto("Émission")))

        assertEquals(0L, show.toProgram(nowSeconds = 1_000)?.elapsedMillis)
    }

    @Test
    fun `has no elapsed time without a start`() {
        val show = RadioLiveShowDto(end = 1_100, diffusion = DiffusionDto("X", ShowDto("Émission")))

        assertNull(show.toProgram(nowSeconds = 1_000)?.elapsedMillis)
    }
}
