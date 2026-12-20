package com.naveenapps.expensemanager.core.data.repository.ai

import com.naveenapps.expensemanager.core.datastore.AiSessionDataStore
import com.naveenapps.expensemanager.core.repository.AiException
import com.naveenapps.expensemanager.core.repository.AiFailureReason
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first

/**
 * Anonymous, install-bound session with the gateway. The provider's credentials never enter the
 * app: this token is minted by our own backend and can be revoked there at any time.
 */
class AiSessionProvider(
    private val transport: AiTransport,
    private val sessionDataStore: AiSessionDataStore,
) {

    @Volatile
    private var cachedToken: String? = null

    suspend fun token(): String {
        cachedToken?.let { return it }
        val installId = sessionDataStore.installId().first() ?: Uuid.random().toString().also {
            sessionDataStore.setInstallId(it)
        }
        val body = transport.post(
            path = "/v1/ai/session",
            body = AiJson.encodeToString(SessionRequest(installId = installId)),
            headers = emptyMap(),
        )
        val session = try {
            AiJson.decodeFromString<AiSessionDto>(body)
        } catch (exception: Exception) {
            throw AiException(AiFailureReason.INVALID_RESPONSE, "Malformed session response", exception)
        }
        if (session.token.isBlank()) throw AiException(AiFailureReason.UNAUTHORIZED, "Empty gateway token")
        sessionDataStore.setToken(session.token)
        cachedToken = session.token
        return session.token
    }

    suspend fun clear() {
        cachedToken = null
        sessionDataStore.clearToken()
    }
}
