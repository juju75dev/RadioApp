package com.example.radioapp.feature.radiolive.data.remote

import com.example.radioapp.feature.radiolive.data.di.RADIO_FRANCE_CLIENT
import com.example.radioapp.feature.radiolive.data.remote.dto.BrandDto
import com.example.radioapp.feature.radiolive.data.remote.dto.BrandsData
import com.example.radioapp.feature.radiolive.data.remote.dto.GraphQlRequest
import com.example.radioapp.feature.radiolive.data.remote.dto.GraphQlResponse
import com.example.radioapp.feature.radiolive.data.remote.dto.RadioLiveData
import com.example.radioapp.feature.radiolive.data.remote.dto.RadioLiveShowDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.koin.core.annotation.Named
import org.koin.core.annotation.Singleton

internal class GraphQlException(messages: List<String>) : Exception(messages.joinToString("; "))

@Singleton
internal class RadioFranceApi(@Named(RADIO_FRANCE_CLIENT) private val client: HttpClient) {

    suspend fun getBrands(): List<BrandDto> =
        query<BrandsData>(BRANDS_QUERY).brands

    suspend fun getRadioLiveShow(stationId: String): RadioLiveShowDto? =
        query<RadioLiveData>(RADIO_LIVE_QUERY, mapOf("station" to stationId)).live?.show

    private suspend inline fun <reified T> query(query: String, variables: Map<String, String>? = null): T {
        val response: GraphQlResponse<T> = client.post {
            contentType(ContentType.Application.Json)
            setBody(GraphQlRequest(query, variables))
        }.body()

        response.errors?.takeIf { it.isNotEmpty() }?.let { errors ->
            throw GraphQlException(errors.map { it.message })
        }
        return response.data ?: throw GraphQlException(listOf("Réponse GraphQL sans données"))
    }
}
