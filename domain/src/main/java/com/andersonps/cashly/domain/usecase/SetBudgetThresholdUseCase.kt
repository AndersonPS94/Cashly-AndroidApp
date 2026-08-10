package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SetBudgetThresholdUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    suspend operator fun invoke(threshold: Float) = repository.setBudgetThreshold(threshold)
}
