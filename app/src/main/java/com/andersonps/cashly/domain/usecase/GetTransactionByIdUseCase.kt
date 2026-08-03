package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.repository.CashlyRepository
import javax.inject.Inject

class GetTransactionByIdUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    suspend operator fun invoke(id: Int): Transaction? {
        return repository.getTransactionById(id)
    }
}
