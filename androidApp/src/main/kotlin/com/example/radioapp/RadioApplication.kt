package com.example.radioapp

import android.app.Application
import com.example.radioapp.data.di.AppDataModule
import com.example.radioapp.domain.di.AppDomainModule
import com.example.radioapp.feature.radiolive.auto.di.RadioLiveAutoModule
import com.example.radioapp.presentation.di.AppPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

@KoinApplication(
    modules = [
        AppDomainModule::class,
        AppDataModule::class,
        AppPresentationModule::class,
        // Contenu des voitures (Android Auto) : lu par PlaybackService, qui sert la bibliothèque média.
        RadioLiveAutoModule::class,
    ],
)
class RadioApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin<RadioApplication> {
            androidContext(this@RadioApplication)
        }
    }
}
