package com.andersonps.cashly.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AwesomeCurrencyDto(
    @SerialName("code") val code: String,
    @SerialName("name") val name: String,
    @SerialName("bid") val rate: String,
    @SerialName("pctChange") val variation: String,
    @SerialName("timestamp") val timestamp: String
)
