package com.andersonps.cashly.data.mapper

import com.andersonps.cashly.data.local.entity.ExchangeRateEntity
import com.andersonps.cashly.data.remote.dto.AwesomeCurrencyDto
import com.andersonps.cashly.data.remote.dto.FrankfurterResponseDto
import com.andersonps.cashly.domain.model.ExchangeRate

fun AwesomeCurrencyDto.toEntity(): ExchangeRateEntity {
    return ExchangeRateEntity(
        code = code,
        name = name,
        rate = rate.toDoubleOrNull() ?: 0.0,
        variation = variation.toDoubleOrNull(),
        timestamp = timestamp.toLongOrNull() ?: (System.currentTimeMillis() / 1000),
        source = "AwesomeAPI"
    )
}

fun FrankfurterResponseDto.toEntities(): List<ExchangeRateEntity> {
    return rates.map { (targetCode, rateValue) ->
        ExchangeRateEntity(
            code = targetCode,
            name = targetCode,
            rate = rateValue,
            variation = null,
            timestamp = System.currentTimeMillis() / 1000,
            source = "Frankfurter"
        )
    }
}

fun ExchangeRateEntity.toDomain(): ExchangeRate {
    return ExchangeRate(
        code = code,
        name = name,
        rate = rate,
        variation = variation,
        timestamp = timestamp,
        source = source
    )
}

fun ExchangeRate.toEntity(): ExchangeRateEntity {
    return ExchangeRateEntity(
        code = code,
        name = name,
        rate = rate,
        variation = variation,
        timestamp = timestamp,
        source = source
    )
}
