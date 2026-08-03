package com.andersonps.cashly.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.andersonps.cashly.data.local.CashlyDatabase
import com.andersonps.cashly.data.local.entity.CategoryEntity
import com.andersonps.cashly.domain.model.TransactionType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryDaoTest {

    private lateinit var database: CashlyDatabase
    private lateinit var dao: CategoryDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CashlyDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.categoryDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertCategory_shouldBeFoundInList() = runTest {
        val category = CategoryEntity(
            name = "Test Category",
            icon = "icon",
            color = 0xFF000000,
            type = TransactionType.EXPENSE,
            monthlyBudget = 100.0
        )
        dao.insertCategory(category)

        dao.getCategories().test {
            val list = awaitItem()
            assertThat(list).hasSize(1)
            assertThat(list[0].name).isEqualTo("Test Category")
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteCategory_shouldNotBeInList() = runTest {
        val category = CategoryEntity(
            id = 1,
            name = "To Delete",
            icon = "icon",
            color = 0xFF000000,
            type = TransactionType.EXPENSE
        )
        dao.insertCategory(category)
        dao.deleteCategory(category)

        dao.getCategories().test {
            val list = awaitItem()
            assertThat(list).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteAllCategories_shouldClearTable() = runTest {
        val category1 = CategoryEntity(name = "C1", icon = "i1", color = 0L, type = TransactionType.INCOME)
        val category2 = CategoryEntity(name = "C2", icon = "i2", color = 0L, type = TransactionType.EXPENSE)
        
        dao.insertCategory(category1)
        dao.insertCategory(category2)
        dao.deleteAllCategories()

        dao.getCategories().test {
            val list = awaitItem()
            assertThat(list).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
