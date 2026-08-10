package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.util.Resource
import javax.inject.Inject

class ClearAllDataUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    suspend operator fun invoke(): Resource<Unit> = repository.clearAllData()
}
