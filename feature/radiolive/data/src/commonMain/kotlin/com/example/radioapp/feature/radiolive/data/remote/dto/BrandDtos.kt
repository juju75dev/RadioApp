package com.example.radioapp.feature.radiolive.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BrandsData(val brands: List<BrandDto>)

@Serializable
internal data class BrandDto(
    val id: String,
    val title: String,
    val baseline: String? = null,
    val liveStream: String? = null,
    val localRadios: List<RadioDto>? = null,
)

@Serializable
internal data class RadioDto(
    val id: String,
    val title: String,
    val liveStream: String,
)
