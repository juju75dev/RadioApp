package com.example.radioapp.feature.radiolive.data.remote

import com.example.radioapp.feature.radiolive.data.di.RADIO_FRANCE_CLIENT
import com.example.radioapp.feature.radiolive.data.remote.dto.BrandDto
import com.example.radioapp.feature.radiolive.data.remote.dto.BrandsData
import com.example.radioapp.feature.radiolive.data.remote.dto.GraphQlRequest
import com.example.radioapp.feature.radiolive.data.remote.dto.GraphQlResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.koin.core.annotation.Named
import org.koin.core.annotation.Singleton

internal class GraphQlException(messages: List<String>) : Exception(messages.joinToString("; "))

internal const val BRANDS_QUERY = """
{
  brands {
    id
    title
    baseline
    liveStream
    localRadios {
      id
      title
      liveStream
    }
  }
}
"""

@Singleton
internal class RadioFranceApi(@Named(RADIO_FRANCE_CLIENT) private val client: HttpClient) {

    suspend fun getBrands(): List<BrandDto> {
        val response: GraphQlResponse<BrandsData> = client.post {
            contentType(ContentType.Application.Json)
            setBody(GraphQlRequest(BRANDS_QUERY))
        }.body()

        response.errors?.takeIf { it.isNotEmpty() }?.let { errors ->
            throw GraphQlException(errors.map { it.message })
        }
        return response.data?.brands ?: throw GraphQlException(listOf("Réponse GraphQL sans données"))
    }
}
