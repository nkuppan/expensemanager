package com.naveenapps.expensemanager.core.data.repository.ai

/**
 * The network edge of the AI client, deliberately tiny so it can be faked in tests without an
 * HTTP server. Implementations only do I/O: they never build prompts or hold provider keys; they
 * POST to our own gateway and return its raw JSON body.
 */
fun interface AiTransport {
    suspend fun post(path: String, body: String, headers: Map<String, String>): String
}
