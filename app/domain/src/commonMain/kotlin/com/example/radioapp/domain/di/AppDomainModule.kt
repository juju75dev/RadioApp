package com.example.radioapp.domain.di

import com.example.radioapp.feature.radiolive.domain.di.RadioLiveDomainModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [RadioLiveDomainModule::class])
@ComponentScan("com.example.radioapp.domain")
class AppDomainModule
