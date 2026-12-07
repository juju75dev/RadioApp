package com.example.radioapp.data.car

import android.content.Context
import androidx.car.app.connection.CarConnection
import androidx.lifecycle.Observer
import com.example.radioapp.domain.repository.CarConnectionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal class AndroidCarConnectionRepository(
    private val context: Context,
) : CarConnectionRepository {

    override val isConnected: Flow<Boolean> = callbackFlow {
        val connectionType = CarConnection(context).type
        val observer = Observer { type -> trySend(type) }
        connectionType.observeForever(observer)
        awaitClose { connectionType.removeObserver(observer) }
    }
        .map { type -> type == CarConnection.CONNECTION_TYPE_PROJECTION }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Main)
}
