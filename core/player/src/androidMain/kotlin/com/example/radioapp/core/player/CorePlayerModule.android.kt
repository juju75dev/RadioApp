package com.example.radioapp.core.player

import android.content.Context
import org.koin.core.annotation.Module
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton

@Module
actual class CorePlayerModule {

    @Singleton
    fun audioPlayer(@Provided context: Context): AudioPlayer = Media3AudioPlayer(context)
}
