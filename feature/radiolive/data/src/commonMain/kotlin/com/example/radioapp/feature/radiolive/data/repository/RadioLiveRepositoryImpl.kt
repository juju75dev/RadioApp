package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.feature.radiolive.domain.entity.RadioLive
import com.example.radioapp.feature.radiolive.domain.repository.RadioLiveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.koin.core.annotation.Singleton

/** Implémentation en mémoire, à remplacer par de vraies sources de données (réseau, base locale). */
@Singleton(binds = [RadioLiveRepository::class])
class RadioLiveRepositoryImpl : RadioLiveRepository {
    override fun observeRadioLives(): Flow<List<RadioLive>> = flowOf(
        listOf(
            RadioLive(id = "1", title = "Live One", author = "Author One"),
            RadioLive(id = "2", title = "Live Two", author = "Author Two"),
        ),
    )
}
