package com.example.radioapp.feature.radiolive.domain.repository

import com.example.radioapp.feature.radiolive.domain.entity.Radio

interface RadioRepository {
    suspend fun getRadios(): Result<List<Radio>>
}
