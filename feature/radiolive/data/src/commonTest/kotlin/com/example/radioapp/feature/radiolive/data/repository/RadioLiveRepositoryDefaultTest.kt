package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.feature.radiolive.data.remote.RadioFranceApi
import com.example.radioapp.feature.radiolive.data.remote.configureRadioFranceClient
import com.example.radioapp.feature.radiolive.domain.entity.Radio
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RadioLiveRepositoryDefaultTest {

    private val brandsResponse = """
        {"data":{"brands":[
          {"id":"FRANCEINTER","title":"France Inter","baseline":"Le direct de France Inter",
           "liveStream":"https://icecast.radiofrance.fr/franceinter-midfi.mp3?id=openapi",
           "localRadios":null},
          {"id":"FRANCEBLEU","title":"ICI","baseline":null,"liveStream":null,
           "localRadios":[{"id":"FRANCEBLEU_RCFM","title":"ICI RCFM",
             "liveStream":"https://icecast.radiofrance.fr/fbfrequenzamora-midfi.mp3?id=openapi"}]}
        ]}}
    """.trimIndent()

    private fun repository(engine: MockEngine) = RadioLiveRepositoryDefault(
        RadioFranceApi(HttpClient(engine) { configureRadioFranceClient(token = "test-token") }),
    )

    private fun jsonEngine(body: String) = MockEngine {
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }

    @Test
    fun `returns one radio per brand stream and per local radio`() = runTest {
        val radios = repository(jsonEngine(brandsResponse)).getRadios().getOrThrow()

        assertEquals(
            listOf(
                Radio(
                    id = "FRANCEINTER",
                    title = "France Inter",
                    baseline = "Le direct de France Inter",
                    liveStream = "https://icecast.radiofrance.fr/franceinter-midfi.mp3?id=openapi",
                ),
                Radio(
                    id = "FRANCEBLEU_RCFM",
                    title = "ICI RCFM",
                    baseline = null,
                    liveStream = "https://icecast.radiofrance.fr/fbfrequenzamora-midfi.mp3?id=openapi",
                ),
            ),
            radios,
        )
    }

    @Test
    fun `sends a POST with the token and the brands query`() = runTest {
        var method: HttpMethod? = null
        var token: String? = null
        var body: String? = null
        val engine = MockEngine { request ->
            method = request.method
            token = request.headers["x-token"]
            body = request.body.toByteArray().decodeToString()
            respond(brandsResponse, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }

        repository(engine).getRadios().getOrThrow()

        assertEquals(HttpMethod.Post, method)
        assertEquals("test-token", token)
        assertTrue(assertNotNull(body).contains("\"query\""))
        assertTrue(body.contains("localRadios"))
    }

    @Test
    fun `returns a failure when the response contains GraphQL errors`() = runTest {
        val result = repository(jsonEngine("""{"errors":[{"message":"Invalid token"}]}""")).getRadios()

        assertEquals("Invalid token", result.exceptionOrNull()?.message)
    }
}
