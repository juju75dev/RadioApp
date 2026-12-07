package com.example.radioapp.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.example.radioapp.core.designsystem.RadioTheme
import com.example.radioapp.core.designsystem.token.colors.screenBackground
import com.example.radioapp.feature.radiolive.presentation.navigation.RadioListRoute
import com.example.radioapp.feature.radiolive.presentation.navigation.RadioLiveRoutesSerializersModule
import com.example.radioapp.feature.radiolive.presentation.navigation.entryRadioLive
import com.example.radioapp.presentation.player.AppPlayerBar

private val navConfig = SavedStateConfiguration {
    serializersModule = RadioLiveRoutesSerializersModule
}

@Composable
fun App() {
    RadioTheme {
        Surface(
            modifier = Modifier.screenBackground(),
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            val backStack = rememberNavBackStack(navConfig, RadioListRoute)

            Box(Modifier.fillMaxSize().safeContentPadding()) {
                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.fillMaxSize(),
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                    entryProvider = entryProvider {
                        entryRadioLive()
                    },
                )
                AppPlayerBar(Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}
