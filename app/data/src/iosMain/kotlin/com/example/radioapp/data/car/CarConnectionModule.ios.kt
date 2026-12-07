package com.example.radioapp.data.car

import com.example.radioapp.domain.repository.CarConnectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

@Module
actual class CarConnectionModule {

    @Suppress("unused")
    @Singleton
    fun carConnectionRepository(): CarConnectionRepository = NoCarConnectionRepository()
}

/** CarPlay not handled yet */
internal class NoCarConnectionRepository : CarConnectionRepository {
    override val isConnected: Flow<Boolean> = flowOf(false)
}
