package com.andersonps.cashly.domain.model

data class Currency(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String // Emoji flag or resource ID
)

val supportedCurrencies = listOf(
    Currency("BRL", "Real Brasileiro", "R$", "🇧🇷"),
    Currency("USD", "Dólar Americano", "$", "🇺🇸"),
    Currency("EUR", "Euro", "€", "🇪🇺"),
    Currency("GBP", "Libra Esterlina", "£", "🇬🇧"),
    Currency("JPY", "Iene Japonês", "¥", "🇯🇵"),
    Currency("CNY", "Yuan Chinês", "¥", "🇨🇳"),
    Currency("BTC", "Bitcoin", "₿", "₿")
)
