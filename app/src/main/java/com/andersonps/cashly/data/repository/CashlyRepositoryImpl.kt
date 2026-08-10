package com.andersonps.cashly.data.repository

import com.andersonps.cashly.data.local.dao.CategoryDao
import com.andersonps.cashly.data.local.dao.TransactionDao
import com.andersonps.cashly.data.mapper.toDomain
import com.andersonps.cashly.data.mapper.toEntity
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.repository.CashlyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CashlyRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CashlyRepository {

    override fun getTransactions(): Flow<List<Transaction>> {
        return transactionDao.getTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getRecurringTransactions(): List<Transaction> {
        return withContext(ioDispatcher) {
            transactionDao.getRecurringTransactions().map { it.toDomain() }
        }
    }

    override suspend fun getTransactionById(id: Int): Transaction? {
        return withContext(ioDispatcher) {
            transactionDao.getTransactionById(id)?.toDomain()
        }
    }

    override fun getCategories(): Flow<List<Category>> {
        return categoryDao.getCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addTransaction(transaction: Transaction) {
        withContext(ioDispatcher) {
            transactionDao.insertTransaction(transaction.toEntity())
        }
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        withContext(ioDispatcher) {
            transactionDao.updateTransaction(transaction.toEntity())
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        withContext(ioDispatcher) {
            transactionDao.deleteTransaction(transaction.toEntity())
        }
    }

    override suspend fun addCategory(category: Category) {
        withContext(ioDispatcher) {
            categoryDao.insertCategory(category.toEntity())
        }
    }

    override suspend fun updateCategory(category: Category) {
        withContext(ioDispatcher) {
            categoryDao.updateCategory(category.toEntity())
        }
    }

    override suspend fun deleteCategory(category: Category) {
        withContext(ioDispatcher) {
            categoryDao.deleteCategory(category.toEntity())
        }
    }

    override suspend fun clearAllData() {
        withContext(ioDispatcher) {
            transactionDao.deleteAllTransactions()
            categoryDao.deleteAllCategories()
        }
    }
}
