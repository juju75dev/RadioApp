package com.example.radioapp

import android.app.Application
import com.example.radioapp.core.player.CorePlayerModule
import com.example.radioapp.data.di.AppDataModule
import com.example.radioapp.domain.di.AppDomainModule
import com.example.radioapp.presentation.di.AppPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.KoinApplication
import org.koin.plugin.module.dsl.startKoin

@KoinApplication(
    modules = [
        AppDomainModule::class,
        AppDataModule::class,
        AppPresentationModule::class,
        CorePlayerModule::class,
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
