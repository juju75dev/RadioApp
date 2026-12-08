package com.example.radioapp.domain.repository

import com.example.radioapp.domain.entity.Player
import com.example.radioapp.domain.entity.Program
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
    val player: Flow<Player>
    fun pause()
    fun resume()
    fun stop()
    suspend fun currentProgram(mediaId: String): Result<Program?>
}
