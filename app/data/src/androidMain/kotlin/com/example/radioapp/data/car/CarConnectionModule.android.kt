package com.example.radioapp.data.car

import android.content.Context
import com.example.radioapp.domain.repository.CarConnectionRepository
import org.koin.core.annotation.Module
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton

@Module
actual class CarConnectionModule {

    @Suppress("unused")
    @Singleton
    fun carConnectionRepository(@Provided context: Context): CarConnectionRepository = AndroidCarConnectionRepository(context)
}
