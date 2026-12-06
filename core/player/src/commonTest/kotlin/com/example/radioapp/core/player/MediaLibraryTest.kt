package com.example.radioapp.core.player

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MediaLibraryTest {

    private fun media(id: String) = PlayableMedia(id = id, url = "https://stream/$id", title = id, subtitle = null)

    private class FakeProvider(
        override val id: String,
        private val title: String,
        private val result: Result<List<PlayableMedia>>,
    ) : MediaLibraryProvider {
        var loads = 0
            private set

        override suspend fun title() = title

        override suspend fun items(): Result<List<PlayableMedia>> {
            loads++
            return result
        }
    }

    @Test
    fun `exposes one folder per provider`() = runTest {
        val library = MediaLibrary(
            listOf(
                FakeProvider("live", "Live", Result.success(emptyList())),
                FakeProvider("podcasts", "Podcasts", Result.success(emptyList())),
            ),
        )

        assertEquals(listOf(MediaFolder("live", "Live"), MediaFolder("podcasts", "Podcasts")), library.folders())
    }

    @Test
    fun `has no folder without provider`() = runTest {
        assertEquals(emptyList(), MediaLibrary(emptyList()).folders())
    }

    @Test
    fun `returns the items of a folder`() = runTest {
        val items = listOf(media("A"), media("B"))
        val library = MediaLibrary(listOf(FakeProvider("live", "Live", Result.success(items))))

        assertEquals(items, library.items("live").getOrThrow())
    }

    @Test
    fun `propagates the failure of a provider`() = runTest {
        val failure = IllegalStateException("boom")
        val library = MediaLibrary(listOf(FakeProvider("live", "Live", Result.failure(failure))))

        assertEquals(failure, library.items("live").exceptionOrNull())
    }

    @Test
    fun `fails for an unknown folder`() = runTest {
        val library = MediaLibrary(listOf(FakeProvider("live", "Live", Result.success(emptyList()))))

        assertTrue(library.items("nope").isFailure)
        assertNull(library.folder("nope"))
    }

    @Test
    fun `finds a media in any provider`() = runTest {
        val library = MediaLibrary(
            listOf(
                FakeProvider("live", "Live", Result.success(listOf(media("A")))),
                FakeProvider("podcasts", "Podcasts", Result.success(listOf(media("P")))),
            ),
        )

        assertEquals(media("P"), library.find("P"))
        assertEquals(media("A"), library.find("A"))
    }

    @Test
    fun `returns null for an unknown media`() = runTest {
        val library = MediaLibrary(listOf(FakeProvider("live", "Live", Result.success(listOf(media("A"))))))

        assertNull(library.find("Z"))
    }

    @Test
    fun `finds a browsed media without loading its folder again`() = runTest {
        val provider = FakeProvider("live", "Live", Result.success(listOf(media("A"))))
        val library = MediaLibrary(listOf(provider))
        library.items("live")

        assertEquals(media("A"), library.find("A"))
        assertEquals(1, provider.loads)
    }

    @Test
    fun `skips a provider that fails when looking for a media`() = runTest {
        val library = MediaLibrary(
            listOf(
                FakeProvider("broken", "Broken", Result.failure(IllegalStateException("boom"))),
                FakeProvider("live", "Live", Result.success(listOf(media("A")))),
            ),
        )

        assertEquals(media("A"), library.find("A"))
    }
}
