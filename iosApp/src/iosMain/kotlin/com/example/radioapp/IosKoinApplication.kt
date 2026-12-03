package com.example.radioapp

import com.example.radioapp.data.di.AppDataModule
import com.example.radioapp.domain.di.AppDomainModule
import com.example.radioapp.presentation.di.AppPresentationModule
import org.koin.core.annotation.KoinApplication

/**
 * Point d'entrée Koin d'iOS, l'équivalent de `RadioApplication` côté `androidApp`.
 * Chaque module `App*` regroupe ceux des features de sa couche (`AppDomainModule` -> `RadioLiveDomainModule`, etc.).
 */
@KoinApplication(
    modules = [
        AppDomainModule::class,
        AppDataModule::class,
        AppPresentationModule::class,
    ],
)
object IosKoinApplication
