package com.example.radioapp.feature.radiolive.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.example.radioapp.feature.radiolive.presentation.screen.RadioListScreen

fun EntryProviderScope<NavKey>.entryRadioLive() {
    entry<RadioListRoute> {
        RadioListScreen()
    }
}
