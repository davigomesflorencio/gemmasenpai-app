package com.davi.dev.gemmasenpai.data

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.sse.SSE
import io.ktor.client.plugins.sse.sse
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.transform
import io.ktor.sse.ServerSentEvent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val ApiJson = Json { ignoreUnknownKeys = true; coerceInputValues = true }

fun HttpClientConfig<*>.installApi() {
    install(SSE)
    // The back-end waits on an LLM/upstream before sending the first event.
    install(HttpTimeout) { connectTimeoutMillis = 60_000; requestTimeoutMillis = 180_000; socketTimeoutMillis = 180_000 }
    install(ContentNegotiation) { json(ApiJson) }
}

/** The back-end sent `event: error`. */
class StreamErrorException(message: String) : Exception(message)

/** Turns SSE events into A2UI JSON messages; `event: error` becomes [StreamErrorException]. */
internal fun Flow<ServerSentEvent>.toMessages(): Flow<String> = transform { event ->
    if (event.event == "error") throw StreamErrorException(event.data.orEmpty())
    event.data?.let { emit(it) }
}

class A2uiSseClient(private val client: HttpClient, private val baseUrl: String) {
    /** Raw A2UI JSON messages. Cancelling the collector closes the connection. */
    fun chat(prompt: String): Flow<String> = channelFlow {
        client.sse("$baseUrl/chat", request = { parameter("prompt", prompt) }) {
            incoming.toMessages().collect { send(it) }
        }
    }
}

@Serializable
data class StreamingInfo(
    val id: Long,
    val title: String = "",
    val synopsis: String? = null,
    val score: Double? = null,
    val episodes: Int? = null,
    val image: String? = null,
    val trailer: String? = null,
    // Empty means "no information", not an error.
    val streaming: List<String> = emptyList(),
)

class AnimeApi(private val client: HttpClient, private val baseUrl: String) {
    suspend fun streaming(id: Long, region: String = "BR"): StreamingInfo =
        client.get("$baseUrl/animes/$id/streaming") { parameter("region", region) }.body()
}
