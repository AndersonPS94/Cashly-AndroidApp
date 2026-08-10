package com.andersonps.cashly.domain.repository

import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface CashlyRepository {
    fun getTransactions(): Flow<List<Transaction>>
    suspend fun getRecurringTransactions(): List<Transaction>
    suspend fun getTransactionById(id: Int): Transaction?
    fun getCategories(): Flow<List<Category>>
    suspend fun addTransaction(transaction: Transaction)
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    suspend fun addCategory(category: Category)
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    suspend fun clearAllData()
}
