package com.example.radioapp.feature.radiolive.auto

import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RadioLiveMediaLibraryProviderTest {

    private fun provider(result: Result<List<Radio>>) = RadioLiveMediaLibraryProvider(
        GetRadiosUseCase(
            object : RadioLiveRepository {
                override suspend fun getRadios(): Result<List<Radio>> = result
            },
        ),
    )

    @Test
    fun `exposes its radios as playable media`() = runTest {
        val radios = listOf(
            Radio(id = "inter", title = "France Inter", baseline = "Le direct", liveStream = "https://stream/inter"),
            Radio(id = "rcfm", title = "ICI RCFM", baseline = null, liveStream = "https://stream/rcfm"),
        )

        val items = provider(Result.success(radios)).items().getOrThrow()

        assertEquals(
            listOf(
                PlayableMedia(id = "inter", url = "https://stream/inter", title = "France Inter", subtitle = "Le direct"),
                PlayableMedia(id = "rcfm", url = "https://stream/rcfm", title = "ICI RCFM", subtitle = null),
            ),
            items,
        )
    }

    @Test
    fun `propagates the failure of the use case`() = runTest {
        val failure = IllegalStateException("boom")

        assertEquals(failure, provider(Result.failure(failure)).items().exceptionOrNull())
    }

    @Test
    fun `has a stable folder id`() {
        assertEquals("live", provider(Result.success(emptyList())).id)
        assertTrue(provider(Result.success(emptyList())).id.isNotBlank())
    }
}
