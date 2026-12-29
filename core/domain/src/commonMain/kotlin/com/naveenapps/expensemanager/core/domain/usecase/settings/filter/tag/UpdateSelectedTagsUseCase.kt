package com.naveenapps.expensemanager.core.domain.usecase.settings.filter.tag

import com.naveenapps.expensemanager.core.model.Resource
import com.naveenapps.expensemanager.core.repository.SettingsRepository

class UpdateSelectedTagsUseCase(
    private val settingsRepository: SettingsRepository,
) {

    suspend operator fun invoke(tags: List<String>?): Resource<Boolean> = settingsRepository.setTags(tags)
}
