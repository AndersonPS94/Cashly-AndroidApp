package com.andersonps.cashly.domain.repository

import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface CashlyRepository {
    fun getTransactions(): Flow<Resource<List<Transaction>>>
    suspend fun getRecurringTransactions(): Resource<List<Transaction>>
    suspend fun getTransactionById(id: Int): Resource<Transaction?>
    fun getCategories(): Flow<Resource<List<Category>>>
    suspend fun addTransaction(transaction: Transaction): Resource<Unit>
    suspend fun updateTransaction(transaction: Transaction): Resource<Unit>
    suspend fun deleteTransaction(transaction: Transaction): Resource<Unit>
    suspend fun addCategory(category: Category): Resource<Unit>
    suspend fun updateCategory(category: Category): Resource<Unit>
    suspend fun deleteCategory(category: Category): Resource<Unit>
    suspend fun clearAllData(): Resource<Unit>
}
