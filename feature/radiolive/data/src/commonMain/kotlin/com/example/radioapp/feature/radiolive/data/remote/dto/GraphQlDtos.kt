package com.example.radioapp.feature.radiolive.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class GraphQlRequest(val query: String)

@Serializable
internal data class GraphQlResponse<T>(
    val data: T? = null,
    val errors: List<GraphQlError>? = null,
)

@Serializable
internal data class GraphQlError(val message: String)
