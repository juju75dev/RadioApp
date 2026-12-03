package com.example.radioapp.feature.radiolive.domain.entity

data class Radio(
    val id: String,
    val title: String,
    val baseline: String?,
    val liveStream: String,
)
