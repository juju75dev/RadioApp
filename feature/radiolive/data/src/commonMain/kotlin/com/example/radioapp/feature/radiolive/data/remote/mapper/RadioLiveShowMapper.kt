package com.example.radioapp.feature.radiolive.data.remote.mapper

import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram
import com.example.radioapp.feature.radiolive.data.remote.dto.RadioLiveShowDto

private const val MILLIS_PER_SECOND = 1000L

internal fun RadioLiveShowDto.toProgram(nowSeconds: Long): RadioProgram? {
    val title = diffusion?.show?.title ?: diffusion?.title ?: return null
    val elapsedMillis = start?.let { ((nowSeconds - it) * MILLIS_PER_SECOND).coerceAtLeast(0) }
    val endsInMillis = end?.let { ((it - nowSeconds) * MILLIS_PER_SECOND).coerceAtLeast(0) }
    return RadioProgram(title = title, elapsedMillis = elapsedMillis, endsInMillis = endsInMillis)
}
