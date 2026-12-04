package com.example.radioapp.feature.radiolive.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object RadioListRoute : NavKey

val RadioLiveRoutesSerializersModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(RadioListRoute::class, RadioListRoute.serializer())
    }
}
