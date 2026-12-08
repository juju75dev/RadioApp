package com.example.radioapp.feature.radiolive.presentation.auto

import com.example.radioapp.core.player.PlayableMedia
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import com.example.radioapp.feature.radiolive.domain.usecase.GetRadiosUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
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
            items.map { it.copy(artwork = null) },
        )
    }

    @Test
    fun `every radio shares the same artwork`() = runTest {
        val radios = listOf(
            Radio(id = "inter", title = "France Inter", baseline = null, liveStream = "https://stream/inter"),
            Radio(id = "rcfm", title = "ICI RCFM", baseline = null, liveStream = "https://stream/rcfm"),
        )

        val items = provider(Result.success(radios)).items().getOrThrow()

        assertTrue(items.all { it.artwork === items.first().artwork })
    }

    @Test
    fun `the artwork is a png when it can be read`() = runTest {
        val items = provider(Result.success(listOf(Radio("inter", "France Inter", null, "https://stream/inter")))).items().getOrThrow()

        val artwork = items.single().artwork
        if (artwork != null) {
            assertEquals(listOf(0x89.toByte(), 0x50, 0x4E, 0x47), artwork.take(4))
        }
    }

    @Test
    fun `reads the artwork once`() = runTest {
        val provider = provider(Result.success(listOf(Radio("inter", "France Inter", null, "https://stream/inter"))))

        val first = provider.items().getOrThrow().single().artwork
        val second = provider.items().getOrThrow().single().artwork

        assertSame(first, second)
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
