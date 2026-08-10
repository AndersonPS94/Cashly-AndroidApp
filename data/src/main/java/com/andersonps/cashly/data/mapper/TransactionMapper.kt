package com.andersonps.cashly.data.mapper

import com.andersonps.cashly.data.local.entity.TransactionEntity
import com.andersonps.cashly.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = type,
        categoryId = categoryId,
        note = note,
        attachmentPath = attachmentPath,
        isRecurring = isRecurring,
        recurrenceInterval = recurrenceInterval,
        nextOccurrence = nextOccurrence
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = type,
        categoryId = categoryId,
        note = note,
        attachmentPath = attachmentPath,
        isRecurring = isRecurring,
        recurrenceInterval = recurrenceInterval,
        nextOccurrence = nextOccurrence
    )
}
