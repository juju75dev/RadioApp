package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.entity.RadioPlayer
import com.example.radioapp.feature.radiolive.domain.player.ProgramSource
import com.example.radioapp.feature.radiolive.domain.repository.RadioPlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class PlayRadioUseCaseTest {

    private class FakePlayer : RadioPlayerRepository {
        override val player: Flow<RadioPlayer> = emptyFlow()
        val played = mutableListOf<Radio>()
        val sources = mutableListOf<ProgramSource?>()
        val artworks = mutableListOf<ByteArray?>()

        override fun play(radio: Radio, programSource: ProgramSource?, artwork: ByteArray?) {
            played += radio
            sources += programSource
            artworks += artwork
        }

        override fun stop() = Unit
    }

    private val radio = Radio(id = "1", title = "Title", baseline = null, liveStream = "https://example.com/stream")

    @Test
    fun `plays the radio on the player`() {
        val player = FakePlayer()

        PlayRadioUseCase(player)(radio)

        assertEquals(listOf(radio), player.played)
        assertNull(player.sources.single())
    }

    @Test
    fun `hands the program source to the player`() {
        val player = FakePlayer()
        val source = ProgramSource { Result.success(null) }

        PlayRadioUseCase(player)(radio, source)

        assertSame(source, player.sources.single())
    }

    @Test
    fun `hands the artwork to the player`() {
        val player = FakePlayer()
        val artwork = byteArrayOf(1, 2, 3)

        PlayRadioUseCase(player)(radio, artwork = artwork)

        assertSame(artwork, player.artworks.single())
    }

    @Test
    fun `plays without artwork by default`() {
        val player = FakePlayer()

        PlayRadioUseCase(player)(radio)

        assertNull(player.artworks.single())
    }
}
