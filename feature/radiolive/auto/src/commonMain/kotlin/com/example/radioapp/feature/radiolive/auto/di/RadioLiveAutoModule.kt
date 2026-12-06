package com.example.radioapp.feature.radiolive.auto.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Module Koin de la partie voiture de la feature live : à ajouter aux modules de l'application (Android, et CarPlay à venir). */
@Module
@ComponentScan("com.example.radioapp.feature.radiolive.auto")
class RadioLiveAutoModule
