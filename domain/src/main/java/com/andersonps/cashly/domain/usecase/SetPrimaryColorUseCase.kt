package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SetPrimaryColorUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(color: Long) = repository.setPrimaryColor(color)
}
