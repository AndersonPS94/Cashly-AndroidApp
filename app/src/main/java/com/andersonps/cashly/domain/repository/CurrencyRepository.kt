package com.andersonps.cashly.domain.repository

import com.andersonps.cashly.domain.model.ExchangeRate
import kotlinx.coroutines.flow.Flow

interface CurrencyRepository {
    fun getExchangeRates(baseCurrency: String): Flow<List<ExchangeRate>>
}
