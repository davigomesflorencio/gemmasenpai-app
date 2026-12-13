package com.davi.dev.gemmasenpai

import com.davi.dev.gemmasenpai.data.AnimeApi
import com.davi.dev.gemmasenpai.data.StreamErrorException
import com.davi.dev.gemmasenpai.data.installApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import io.ktor.sse.ServerSentEvent
import com.davi.dev.gemmasenpai.data.toMessages
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

internal const val CATALOG = "https://a2ui.org/specification/v0_9/catalogs/basic/catalog.json"
internal const val CREATE = """{"version":"v0.9","createSurface":{"surfaceId":"main","catalogId":"$CATALOG"}}"""
internal const val UPDATE = """{"version":"v0.9","updateComponents":{"surfaceId":"main","components":[
  {"component":"Text","id":"root__text_1","text":"Cowboy Bebop","variant":"h4"},
  {"component":"Hologram","id":"x","glow":42,"children":["root__text_1"]},
  {"component":"Column","id":"root","children":["root__text_1","x"]}]}}"""

private fun client(body: String, contentType: String) = HttpClient(
    MockEngine { respond(body, headers = headersOf(HttpHeaders.ContentType, contentType)) },
) { installApi() }

// MockEngine does not advertise SSECapability, so the SSE transport itself is untested here;
// the event -> message mapping is tested directly.
class SseClientTest {
    @Test
    fun emitsEachDataEventAndSkipsEmptyOnes() = runTest {
        val out = flowOf(ServerSentEvent(data = CREATE), ServerSentEvent(id = "1"), ServerSentEvent(data = UPDATE)).toMessages().toList()
        assertEquals(listOf(CREATE, UPDATE), out)
    }

    @Test
    fun errorEventBecomesException() = runTest {
        val e = assertFailsWith<StreamErrorException> {
            flowOf(ServerSentEvent(event = "error", data = "{\"error\":\"ConnectTimeout\"}")).toMessages().toList()
        }
        assertTrue(e.message!!.contains("ConnectTimeout"))
    }
}

class AnimeApiTest {
    private val json = """{"id":1,"title":"Cowboy Bebop","score":8.7,"episodes":26,"extra":true,"streaming":["Netflix","Crunchyroll"]}"""

    @Test
    fun parsesStreamingAndIgnoresUnknownKeys() = runTest {
        val info = AnimeApi(client(json, "application/json"), "http://x").streaming(1)
        assertEquals(listOf("Netflix", "Crunchyroll"), info.streaming)
    }

    @Test
    fun emptyListMeansNoInfo() = runTest {
        val info = AnimeApi(client("""{"id":2,"title":"X","streaming":[]}""", "application/json"), "http://x").streaming(2)
        assertTrue(info.streaming.isEmpty())
    }
}
