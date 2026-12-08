package com.example.radioapp.feature.radiolive.data.repository

import com.example.radioapp.feature.radiolive.data.remote.RadioFranceApi
import com.example.radioapp.feature.radiolive.data.remote.configureRadioFranceClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RadioProgramRepositoryDefaultTest {

    private val withShow = """
        {"data":{"live":{"show":{"start":1796637890,"end":4102444800,
          "diffusion":{"title":"Ahmed Sylla prête sa voix au Chat chapeauté","show":{"title":"Franche culture"}}}}}}
    """.trimIndent()
    private val withoutShow = """{"data":{"live":{"show":null}}}"""
    private val withoutDiffusion = """{"data":{"live":{"show":{"start":1796637600,"end":1796641500,"diffusion":null}}}}"""

    private fun repository(engine: MockEngine) = RadioProgramRepositoryDefault(
        RadioFranceApi(HttpClient(engine) { configureRadioFranceClient(token = "test-token") }),
    )

    private fun jsonEngine(body: String) = MockEngine {
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }

    @Test
    fun `returns the show currently on air`() = runTest {
        val program = repository(jsonEngine(withShow)).currentProgram("FRANCEINTER").getOrThrow()

        assertEquals("Franche culture", program?.title)
        assertTrue(assertNotNull(program?.endsInMillis) > 0)
    }

    @Test
    fun `has no program for a station without show`() = runTest {
        assertNull(repository(jsonEngine(withoutShow)).currentProgram("FIP").getOrThrow())
    }

    @Test
    fun `has no program when the diffusion is unknown`() = runTest {
        assertNull(repository(jsonEngine(withoutDiffusion)).currentProgram("FRANCEBLEU_ALSACE").getOrThrow())
    }

    @Test
    fun `asks for the given radio with the token`() = runTest {
        var token: String? = null
        var body: String? = null
        val engine = MockEngine { request ->
            token = request.headers["x-token"]
            body = request.body.toByteArray().decodeToString()
            respond(withShow, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }

        repository(engine).currentProgram("FRANCEINTER")

        assertEquals("test-token", token)
        val sent = assertNotNull(body)
        assertTrue(sent.contains("\"variables\":{\"station\":\"FRANCEINTER\"}"))
        assertTrue(sent.contains("live(station:"))
    }

    @Test
    fun `an unknown radio is not a failure`() = runTest {
        val result = repository(jsonEngine("""{"errors":[{"message":"Expected type StationsEnum"}]}""")).currentProgram("PODCAST_1")

        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }

    @Test
    fun `a network error is a failure`() = runTest {
        val engine = MockEngine { throw IllegalStateException("offline") }

        assertTrue(repository(engine).currentProgram("FRANCEINTER").isFailure)
    }
}
