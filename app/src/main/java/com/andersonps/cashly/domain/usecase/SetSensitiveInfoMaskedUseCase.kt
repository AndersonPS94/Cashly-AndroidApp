package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SetSensitiveInfoMaskedUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(masked: Boolean) = repository.setSensitiveInfoMasked(masked)
}
