package com.naveenapps.expensemanager.core.repository

/** Why an AI request failed. Safe to log: no money values or free text. */
enum class AiFailureReason {
    CONSENT_REQUIRED,
    DISABLED,
    OFFLINE,
    TIMEOUT,
    UNAUTHORIZED,
    RATE_LIMITED,
    SERVER,
    INVALID_RESPONSE,
    UNKNOWN,
}

class AiException(
    val reason: AiFailureReason,
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message ?: reason.name, cause)
