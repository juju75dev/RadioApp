package com.example.radioapp.presentation.di

import com.example.radioapp.feature.radiolive.presentation.di.RadioLivePresentationModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [RadioLivePresentationModule::class])
@ComponentScan("com.example.radioapp.presentation")
class AppPresentationModule
