package com.andersonps.cashly.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.andersonps.cashly.core.R
import com.andersonps.cashly.data.local.dao.CategoryDao
import com.andersonps.cashly.data.local.dao.ExchangeRateDao
import com.andersonps.cashly.data.local.dao.TransactionDao
import com.andersonps.cashly.data.local.entity.CategoryEntity
import com.andersonps.cashly.data.local.entity.ExchangeRateEntity
import com.andersonps.cashly.data.local.entity.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Provider
import dagger.hilt.android.qualifiers.ApplicationContext

import com.andersonps.cashly.domain.model.TransactionType

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, ExchangeRateEntity::class],
    version = 9,
    autoMigrations = [
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9)
    ],
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class CashlyDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun exchangeRateDao(): ExchangeRateDao

    class Callback @Inject constructor(
        private val database: Provider<CashlyDatabase>,
        private val scope: CoroutineScope,
        @ApplicationContext private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val dao = database.get().categoryDao()
            scope.launch(Dispatchers.IO) {
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_food), icon = "restaurant", color = 0xFFF44336, type = TransactionType.EXPENSE, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_transport), icon = "transport", color = 0xFF2196F3, type = TransactionType.EXPENSE, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_salary), icon = "work", color = 0xFF4CAF50, type = TransactionType.INCOME, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_freelance), icon = "freelance", color = 0xFF009688, type = TransactionType.INCOME, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_investments), icon = "investments", color = 0xFF3F51B5, type = TransactionType.INCOME, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_gifts), icon = "gifts", color = 0xFFE91E63, type = TransactionType.INCOME, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_bonus), icon = "bonus", color = 0xFFFFD700, type = TransactionType.INCOME, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_refund), icon = "refund", color = 0xFF8BC34A, type = TransactionType.INCOME, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_shopping), icon = "shopping", color = 0xFFFFC107, type = TransactionType.EXPENSE, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_health), icon = "health", color = 0xFF9C27B0, type = TransactionType.EXPENSE, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_education), icon = "school", color = 0xFFFF9800, type = TransactionType.EXPENSE, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_leisure), icon = "leisure", color = 0xFFE91E63, type = TransactionType.EXPENSE, isDefault = true))
                dao.insertCategory(CategoryEntity(name = context.getString(R.string.category_rent), icon = "home", color = 0xFF795548, type = TransactionType.EXPENSE, isDefault = true))
            }
        }
    }
}
