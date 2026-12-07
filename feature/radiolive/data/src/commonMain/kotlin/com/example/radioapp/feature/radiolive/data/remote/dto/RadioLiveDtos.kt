package com.example.radioapp.feature.radiolive.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class RadioLiveData(val live: RadioLiveDto? = null)

@Serializable
internal data class RadioLiveDto(val show: RadioLiveShowDto? = null)

@Serializable
internal data class RadioLiveShowDto(
    val start: Long? = null,
    val end: Long? = null,
    val diffusion: DiffusionDto? = null,
)

@Serializable
internal data class DiffusionDto(
    val title: String,
    val show: ShowDto? = null,
)

@Serializable
internal data class ShowDto(val title: String)
