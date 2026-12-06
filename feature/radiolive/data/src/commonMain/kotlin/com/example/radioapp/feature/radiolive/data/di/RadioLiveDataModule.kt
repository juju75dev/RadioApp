package com.example.radioapp.feature.radiolive.data.di

import com.example.radioapp.feature.radiolive.data.BuildKonfig
import com.example.radioapp.feature.radiolive.data.remote.configureRadioFranceClient
import io.ktor.client.HttpClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Named
import org.koin.core.annotation.Singleton

internal const val RADIO_FRANCE_CLIENT = "radioFrance"

@Module
@ComponentScan("com.example.radioapp.feature.radiolive.data")
class RadioLiveDataModule {

    @Suppress("unused")
    @Singleton
    @Named(RADIO_FRANCE_CLIENT)
    fun httpClient(): HttpClient = HttpClient {
        configureRadioFranceClient(BuildKonfig.RADIO_FRANCE_TOKEN)
    }
}
