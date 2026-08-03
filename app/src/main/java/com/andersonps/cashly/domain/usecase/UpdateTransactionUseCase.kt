package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.repository.CashlyRepository
import javax.inject.Inject

class UpdateTransactionUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.updateTransaction(transaction)
    }
}
