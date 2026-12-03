package com.example.radioapp.feature.radiolive.data.remote

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal const val RADIO_FRANCE_GRAPHQL_URL = "https://openapi.radiofrance.fr/v1/graphql"

internal val RadioFranceJson = Json { ignoreUnknownKeys = true }

internal fun HttpClientConfig<*>.configureRadioFranceClient(token: String) {
    install(ContentNegotiation) { json(RadioFranceJson) }
    install(Logging) {
        logger = object : Logger {
            override fun log(message: String) = println(message)
        }
        level = LogLevel.ALL
        sanitizeHeader { header -> header.equals("x-token", ignoreCase = true) }
    }
    defaultRequest {
        url(RADIO_FRANCE_GRAPHQL_URL)
        header("x-token", token)
    }
}
