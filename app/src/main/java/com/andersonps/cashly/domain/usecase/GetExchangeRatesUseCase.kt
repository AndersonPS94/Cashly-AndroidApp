package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.ExchangeRate
import com.andersonps.cashly.domain.repository.CurrencyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExchangeRatesUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    operator fun invoke(baseCurrency: String): Flow<List<ExchangeRate>> {
        return repository.getExchangeRates(baseCurrency)
    }
}
