package com.example.radioapp

import com.example.radioapp.core.player.CorePlayerModule
import com.example.radioapp.data.di.AppDataModule
import com.example.radioapp.domain.di.AppDomainModule
import com.example.radioapp.presentation.di.AppPresentationModule
import org.koin.core.annotation.KoinApplication

/**
 * Point d'entrée Koin d'iOS, l'équivalent de `RadioApplication` côté `androidApp`.
 * Chaque module `App*` regroupe ceux des features de sa couche (`AppDomainModule` -> `RadioLiveDomainModule`, etc.) ; les modules `core`
 * partagés sont ajoutés ici, au plus haut niveau.
 */
@KoinApplication(
    modules = [
        AppDomainModule::class,
        AppDataModule::class,
        AppPresentationModule::class,
        // Moteur de lecture partagé (AVPlayer), utilisé par les repositories des modules `data`.
        CorePlayerModule::class,
    ],
)
object IosKoinApplication
