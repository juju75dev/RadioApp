package com.example.radioapp.core.player

import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

@Module
actual class CorePlayerModule {

    @Singleton
    fun audioPlayer(): AudioPlayer = AvAudioPlayer()
}
