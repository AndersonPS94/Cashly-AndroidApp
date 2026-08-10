package com.andersonps.cashly.data.repository

import com.andersonps.cashly.data.local.dao.CategoryDao
import com.andersonps.cashly.data.local.dao.TransactionDao
import com.andersonps.cashly.data.mapper.toDomain
import com.andersonps.cashly.data.mapper.toEntity
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.util.Resource
import com.andersonps.cashly.core.util.UiText
import com.andersonps.cashly.core.R
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CashlyRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CashlyRepository {

    override fun getTransactions(): Flow<Resource<List<Transaction>>> {
        return transactionDao.getTransactions().map { entities ->
            Resource.Success(entities.map { it.toDomain() }) as Resource<List<Transaction>>
        }.onStart {
            emit(Resource.Loading())
        }.catch {
            emit(Resource.Error(UiText.StringResource(R.string.unknown_error)))
        }
    }

    override suspend fun getRecurringTransactions(): Resource<List<Transaction>> {
        return withContext(ioDispatcher) {
            try {
                Resource.Success(transactionDao.getRecurringTransactions().map { it.toDomain() })
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun getTransactionById(id: Int): Resource<Transaction?> {
        return withContext(ioDispatcher) {
            try {
                Resource.Success(transactionDao.getTransactionById(id)?.toDomain())
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override fun getCategories(): Flow<Resource<List<Category>>> {
        return categoryDao.getCategories().map { entities ->
            Resource.Success(entities.map { it.toDomain() }) as Resource<List<Category>>
        }.onStart {
            emit(Resource.Loading())
        }.catch {
            emit(Resource.Error(UiText.StringResource(R.string.unknown_error)))
        }
    }

    override suspend fun addTransaction(transaction: Transaction): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                transactionDao.insertTransaction(transaction.toEntity())
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun updateTransaction(transaction: Transaction): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                transactionDao.updateTransaction(transaction.toEntity())
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                transactionDao.deleteTransaction(transaction.toEntity())
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun addCategory(category: Category): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                categoryDao.insertCategory(category.toEntity())
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun updateCategory(category: Category): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                categoryDao.updateCategory(category.toEntity())
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun deleteCategory(category: Category): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                categoryDao.deleteCategory(category.toEntity())
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }

    override suspend fun clearAllData(): Resource<Unit> {
        return withContext(ioDispatcher) {
            try {
                transactionDao.deleteAllTransactions()
                categoryDao.deleteAllCategories()
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(UiText.StringResource(R.string.unknown_error))
            }
        }
    }
}
