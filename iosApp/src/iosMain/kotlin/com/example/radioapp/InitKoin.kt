package com.example.radioapp

import org.koin.plugin.module.dsl.startKoin

/** Appelée une seule fois par `iOSApp.init` (Swift : `InitKoinKt.doInitKoin()`), avant tout écran. */
fun initKoin() {
    startKoin<IosKoinApplication>()
}
