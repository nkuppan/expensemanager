package com.naveenapps.expensemanager.core.domain.usecase.ai

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.model.ai.AiConsentState
import com.naveenapps.expensemanager.core.repository.AiConsentRepository
import com.naveenapps.expensemanager.core.repository.AiRepository
import com.naveenapps.expensemanager.core.repository.AnalyticsEvents
import com.naveenapps.expensemanager.core.repository.AnalyticsRepository
import com.naveenapps.expensemanager.core.repository.logSettingChanged
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** The current opt-in. Never assume granted: the UI and every use case re-check it. */
class GetAiConsentUseCase(private val repository: AiConsentRepository) {
    operator fun invoke(): Flow<AiConsentState> = repository.consentState()
}

/** A single-shot consent check, used to gate a request before any data leaves the device. */
class RequireAiConsentUseCase(private val repository: AiConsentRepository) {
    suspend operator fun invoke(): Boolean = repository.consentState().first().canTransmit
}

/**
 * Grants or revokes the opt-in. Revoking also wipes cached gateway responses and the anonymous
 * session token, so no AI data survives an opt-out.
 */
class SetAiConsentUseCase(
    private val consentRepository: AiConsentRepository,
    private val aiRepository: AiRepository,
    private val analyticsRepository: AnalyticsRepository,
) {
    suspend operator fun invoke(granted: Boolean): Resource<Boolean> {
        analyticsRepository.logSettingChanged("ai_data_sharing", if (granted) "on" else "off")
        if (!granted) aiRepository.clearCache()
        return consentRepository.setConsent(granted)
    }
}

/** Explicit "delete AI data" action from Settings; also clears revocation state. */
class ClearAiDataUseCase(
    private val consentRepository: AiConsentRepository,
    private val aiRepository: AiRepository,
) {
    suspend operator fun invoke(): Resource<Boolean> {
        aiRepository.clearCache()
        return consentRepository.clearConsent()
    }
}

/** Reserved for the first-run disclosure event, so showing the prompt is measurable. */
class TrackAiConsentShownUseCase(private val analyticsRepository: AnalyticsRepository) {
    operator fun invoke(source: String) {
        analyticsRepository.logEvent(
            AnalyticsEvents.AI_CONSENT_SHOWN,
            mapOf(com.naveenapps.expensemanager.core.repository.AnalyticsParams.SOURCE to source),
        )
    }
}
