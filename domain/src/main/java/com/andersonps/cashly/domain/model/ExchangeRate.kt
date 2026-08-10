package com.andersonps.cashly.domain.model

data class ExchangeRate(
    val code: String,
    val name: String,
    val rate: Double,
    val variation: Double?,
    val timestamp: Long,
    val source: String
)
