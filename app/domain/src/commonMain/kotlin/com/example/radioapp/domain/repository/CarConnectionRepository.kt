package com.example.radioapp.domain.repository

import kotlinx.coroutines.flow.Flow

interface CarConnectionRepository {
    val isConnected: Flow<Boolean>
}
