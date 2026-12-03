package com.example.radioapp.feature.radiolive.data.di

import com.example.radioapp.feature.radiolive.data.BuildKonfig
import com.example.radioapp.feature.radiolive.data.remote.configureRadioFranceClient
import io.ktor.client.HttpClient
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

@Module
@ComponentScan("com.example.radioapp.feature.radiolive.data")
class RadioLiveDataModule {

    @Singleton
    fun httpClient(): HttpClient = HttpClient {
        configureRadioFranceClient(BuildKonfig.RADIO_FRANCE_TOKEN)
    }
}
