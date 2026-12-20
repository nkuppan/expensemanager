package com.naveenapps.expensemanager.core.data.repository.ai

import com.naveenapps.expensemanager.core.foundation.AppCoroutineDispatchers
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import kotlinx.coroutines.withContext

/**
 * The only networking code in the AI layer. Uses HttpURLConnection on purpose, like
 * DriveAppDataClient: no new HTTP dependency, no provider key, just POSTs to our gateway.
 */
class HttpUrlConnectionAiTransport(
    private val baseUrl: String,
    private val dispatchers: AppCoroutineDispatchers,
) : AiTransport {

    override suspend fun post(path: String, body: String, headers: Map<String, String>): String =
        withContext(dispatchers.io) {
            val connection = URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

                when (val code = connection.responseCode) {
                    in 200..299 -> connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    401 -> throw AiException(AiFailureReason.UNAUTHORIZED, "Gateway rejected the session")
                    429 -> throw AiException(AiFailureReason.RATE_LIMITED, "Gateway rate limit")
                    in 500..599 -> throw AiException(AiFailureReason.SERVER, "Gateway error $code")
                    else -> throw AiException(AiFailureReason.SERVER, "Gateway returned $code")
                }
            } catch (exception: AiException) {
                throw exception
            } catch (exception: SocketTimeoutException) {
                throw AiException(AiFailureReason.TIMEOUT, "Gateway timed out", exception)
            } catch (exception: IOException) {
                throw AiException(AiFailureReason.OFFLINE, "Gateway unreachable", exception)
            } finally {
                connection.disconnect()
            }
        }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 10_000
        const val READ_TIMEOUT_MS = 20_000
    }
}
