package com.naveenapps.expensemanager.core.data.repository.ai

/**
 * Base URL of our own gateway. Replace with a Remote Config value when the backend is deployed;
 * it is deliberately not an LLM provider URL and no key is ever built from it.
 */
const val AI_GATEWAY_PLACEHOLDER_URL = "https://ai.spendwise.app"

const val AI_GATEWAY_BASE_URL = AI_GATEWAY_PLACEHOLDER_URL

/** False until a real gateway URL is configured; avoids pointless DNS timeouts in dev builds. */
val isAiGatewayConfigured: Boolean get() = AI_GATEWAY_BASE_URL != AI_GATEWAY_PLACEHOLDER_URL
