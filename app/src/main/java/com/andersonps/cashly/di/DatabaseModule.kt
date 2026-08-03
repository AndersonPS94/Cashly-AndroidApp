package com.andersonps.cashly.di

import android.content.Context
import androidx.room.Room
import com.andersonps.cashly.data.local.CashlyDatabase
import com.andersonps.cashly.data.local.dao.CategoryDao
import com.andersonps.cashly.data.local.dao.ExchangeRateDao
import com.andersonps.cashly.data.local.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        callback: CashlyDatabase.Callback
    ): CashlyDatabase {
        return Room.databaseBuilder(
            context,
            CashlyDatabase::class.java,
            "cashly_db"
        )
        .addCallback(callback)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()
    }

    @Provides
    fun provideTransactionDao(database: CashlyDatabase): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    fun provideCategoryDao(database: CashlyDatabase): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideExchangeRateDao(database: CashlyDatabase): ExchangeRateDao {
        return database.exchangeRateDao()
    }

    @Provides
    @Singleton
    fun provideApplicationScope() = CoroutineScope(SupervisorJob())
}
