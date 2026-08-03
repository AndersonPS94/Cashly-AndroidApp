package com.andersonps.cashly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.andersonps.cashly.domain.model.TransactionType
import java.time.LocalDateTime

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val date: LocalDateTime,
    val type: TransactionType,
    val categoryId: Int,
    val note: String,
    val attachmentPath: String?
)
