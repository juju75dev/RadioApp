package com.example.radioapp.feature.radiolive.domain.usecase

import com.example.radioapp.feature.radiolive.domain.entity.Radio
import com.example.radioapp.feature.radiolive.domain.player.RadioPlayer
import kotlin.test.Test
import kotlin.test.assertEquals

class PlayRadioUseCaseTest {

    @Test
    fun `plays the radio on the player`() {
        val played = mutableListOf<Radio>()
        val player = object : RadioPlayer {
            override fun play(radio: Radio) {
                played += radio
            }

            override fun stop() = Unit
        }
        val radio = Radio(id = "1", title = "Title", baseline = null, liveStream = "https://example.com/stream")

        PlayRadioUseCase(player)(radio)

        assertEquals(listOf(radio), played)
    }
}
