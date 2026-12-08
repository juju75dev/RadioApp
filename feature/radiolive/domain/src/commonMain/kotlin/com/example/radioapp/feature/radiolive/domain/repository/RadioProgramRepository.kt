package com.example.radioapp.feature.radiolive.domain.repository

import com.example.radioapp.feature.radiolive.domain.entity.RadioProgram

interface RadioProgramRepository {
    suspend fun currentProgram(radioId: String): Result<RadioProgram?>
}
