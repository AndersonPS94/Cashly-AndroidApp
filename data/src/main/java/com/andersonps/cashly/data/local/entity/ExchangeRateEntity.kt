package com.andersonps.cashly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey
    val code: String,
    val name: String,
    val rate: Double,
    val variation: Double?,
    val timestamp: Long,
    val source: String
)
