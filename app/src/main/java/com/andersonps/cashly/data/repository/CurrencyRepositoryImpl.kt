package com.andersonps.cashly.data.repository

import com.andersonps.cashly.data.local.dao.ExchangeRateDao
import com.andersonps.cashly.data.local.entity.ExchangeRateEntity
import com.andersonps.cashly.data.mapper.toDomain
import com.andersonps.cashly.data.mapper.toEntities
import com.andersonps.cashly.data.mapper.toEntity
import com.andersonps.cashly.data.remote.CurrencyApiService
import com.andersonps.cashly.domain.model.ExchangeRate
import com.andersonps.cashly.domain.repository.CurrencyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CurrencyRepositoryImpl @Inject constructor(
    private val apiService: CurrencyApiService,
    private val exchangeRateDao: ExchangeRateDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CurrencyRepository {

    override fun getExchangeRates(baseCurrency: String): Flow<List<ExchangeRate>> = flow {
        // Emit cache first
        val cachedData = exchangeRateDao.getExchangeRates().first()
        emit(cachedData.map { it.toDomain() })

        // Check expiration (1 hour)
        val oneHourAgo = (System.currentTimeMillis() / 1000) - 3600
        val isExpired = cachedData.isEmpty() || cachedData.any { it.timestamp < oneHourAgo }

        if (isExpired) {
            try {
                val remoteRates = fetchFromNetwork(baseCurrency)
                if (remoteRates.isNotEmpty()) {
                    exchangeRateDao.clearExchangeRates()
                    exchangeRateDao.insertExchangeRates(remoteRates)
                }
            } catch (e: Exception) {
                // Silently fail as we have cache, or we could emit an error state
                // but usually for exchange rates, cache is fine.
                e.printStackTrace()
            }
        }

        // Return a flow that reacts to database changes
        emitAll(exchangeRateDao.getExchangeRates().map { entities ->
            entities.map { it.toDomain() }
        })
    }.flowOn(ioDispatcher)

    private suspend fun fetchFromNetwork(baseCurrency: String): List<ExchangeRateEntity> = withContext(ioDispatcher) {
        val targets = listOf("BRL", "USD", "EUR", "GBP", "JPY", "CNY", "BTC").filter { it != baseCurrency }
        
        try {
            // Try AwesomeAPI first
            val pairs = targets.joinToString(",") { "$it-$baseCurrency" }
            val response = apiService.getAwesomeRates(pairs)
            response.values.map { it.toEntity() }
        } catch (e: Exception) {
            // Fallback logic: try Frankfurter
            val to = targets.joinToString(",")
            val response = apiService.getFrankfurterRates(from = baseCurrency, to = to)
            response.toEntities()
        }
    }
}
