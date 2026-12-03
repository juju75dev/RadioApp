package com.example.radioapp.feature.radiolive.data.remote.mapper

import com.example.radioapp.feature.radiolive.data.remote.dto.BrandDto
import com.example.radioapp.feature.radiolive.data.remote.dto.RadioDto
import com.example.radioapp.feature.radiolive.domain.entity.Radio

internal fun BrandDto.toRadios(): List<Radio> {
    val brandRadio = liveStream?.let { stream ->
        Radio(id = id, title = title, baseline = baseline, liveStream = stream)
    }
    return listOfNotNull(brandRadio) + localRadios.orEmpty().map(RadioDto::toDomain)
}

internal fun RadioDto.toDomain() = Radio(
    id = id,
    title = title,
    baseline = null,
    liveStream = liveStream,
)
