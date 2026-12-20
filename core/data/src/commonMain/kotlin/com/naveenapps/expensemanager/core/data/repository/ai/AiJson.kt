package com.naveenapps.expensemanager.core.data.repository.ai

import kotlinx.serialization.json.Json

/** Unknown keys are ignored, as in the app's other Json instance (AppModule). */
internal val AiJson = Json { ignoreUnknownKeys = true }
