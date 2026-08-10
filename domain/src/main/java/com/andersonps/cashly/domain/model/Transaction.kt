package com.andersonps.cashly.domain.model

import java.time.LocalDateTime

data class Transaction(
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val date: LocalDateTime,
    val type: TransactionType,
    val categoryId: Int,
    val note: String = "",
    val attachmentPath: String? = null,
    val isRecurring: Boolean = false,
    val recurrenceInterval: RecurrenceInterval = RecurrenceInterval.NONE,
    val nextOccurrence: LocalDateTime? = null
)
