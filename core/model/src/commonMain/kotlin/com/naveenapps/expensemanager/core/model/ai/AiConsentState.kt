package com.naveenapps.expensemanager.core.model.ai

/**
 * Whether the user has opted in to transmitting financial data to the SpendWise AI gateway.
 * Consent is versioned: a policy change bumps [CURRENT_CONSENT_VERSION] and the UI asks again.
 */
data class AiConsentState(
    val granted: Boolean = false,
    val version: Int = 0,
    val updatedAt: Long = 0L,
) {
    /** True only for an explicit opt-in to the current policy version. */
    val canTransmit: Boolean get() = granted && version >= CURRENT_CONSENT_VERSION

    companion object {
        const val CURRENT_CONSENT_VERSION = 1
    }
}
