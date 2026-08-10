package com.andersonps.cashly.domain.model

data class Category(
    val id: Int = 0,
    val name: String,
    val icon: String,
    val color: Long,
    val type: TransactionType = TransactionType.EXPENSE,
    val monthlyBudget: Double? = null,
    val isDefault: Boolean = false,
    val subcategory: String? = null
)
