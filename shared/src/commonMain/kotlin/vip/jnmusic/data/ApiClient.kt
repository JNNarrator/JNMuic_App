package vip.jnmusic.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HeadersBuilder
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json
import vip.jnmusic.app.AppConfig
import vip.jnmusic.platform.DeviceInfo

object ApiClient {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
    }

    val client = HttpClient {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            // 文件服务器带宽有限，放宽超时以避免慢网下频繁失败。
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
            headers {
                append("Accept", "application/json")
                append("X-Device-Id", DeviceInfo.deviceId)
                append("X-Client-Platform", DeviceInfo.platform)
                append("X-Client-Version", AppConfig.CLIENT_VERSION)
                append("X-Trace-Id", "req_${Clock.System.now().toEpochMilliseconds()}")
            }
        }
    }

    suspend inline fun <reified T> get(path: String): ApiResponse<T> = client.get("${AppConfig.baseUrl}$path").body()
    suspend inline fun <reified T> post(path: String, body: Any): ApiResponse<T> = client.post("${AppConfig.baseUrl}$path") { setBody(body) }.body()
    suspend inline fun <reified T> put(path: String, body: Any): ApiResponse<T> = client.put("${AppConfig.baseUrl}$path") { setBody(body) }.body()
    suspend inline fun <reified T> delete(path: String): ApiResponse<T> = client.delete("${AppConfig.baseUrl}$path").body()

    fun close() { client.close() }
}
