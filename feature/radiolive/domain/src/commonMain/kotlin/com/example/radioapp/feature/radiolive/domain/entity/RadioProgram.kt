package com.example.radioapp.feature.radiolive.domain.entity

data class RadioProgram(
    val title: String,
    val elapsedMillis: Long? = null,
    val endsInMillis: Long? = null,
)
