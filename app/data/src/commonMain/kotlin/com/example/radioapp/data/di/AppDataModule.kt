package com.example.radioapp.data.di

import com.example.radioapp.core.player.CorePlayerModule
import com.example.radioapp.data.car.CarConnectionModule
import com.example.radioapp.feature.radiolive.data.di.RadioLiveDataModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [RadioLiveDataModule::class, CorePlayerModule::class, CarConnectionModule::class])
@ComponentScan("com.example.radioapp.data")
class AppDataModule
