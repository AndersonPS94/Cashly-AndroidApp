package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.CashlyRepository
import javax.inject.Inject

class ClearAllDataUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    suspend operator fun invoke() = repository.clearAllData()
}
