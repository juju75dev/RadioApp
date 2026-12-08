package com.example.radioapp.feature.radiolive.presentation

import com.example.radioapp.feature.radiolive.domain.entity.Radio

internal sealed interface RadioListIntent {
    data object LoadRadios : RadioListIntent
    class PlayRadio(val radio: Radio, val artwork: ByteArray? = null) : RadioListIntent
}
