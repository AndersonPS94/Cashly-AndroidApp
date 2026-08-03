package com.andersonps.cashly.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.andersonps.cashly.data.local.CashlyDatabase
import com.andersonps.cashly.data.local.entity.TransactionEntity
import com.andersonps.cashly.domain.model.TransactionType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private lateinit var database: CashlyDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CashlyDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.transactionDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertTransaction_shouldBeFoundById() = runTest {
        val date = LocalDateTime.now()
        val transaction = TransactionEntity(
            title = "Lunch",
            amount = 15.5,
            date = date,
            type = TransactionType.EXPENSE,
            categoryId = 1,
            note = "Burger King"
        )
        dao.insertTransaction(transaction)

        // Room auto-generates ID starting from 1 if not specified
        val allTransactions = dao.getTransactions()
        allTransactions.test {
            val list = awaitItem()
            assertThat(list).hasSize(1)
            val inserted = list[0]
            assertThat(inserted.title).isEqualTo("Lunch")
            assertThat(inserted.amount).isEqualTo(15.5)
            
            val foundById = dao.getTransactionById(inserted.id)
            assertThat(foundById).isNotNull()
            assertThat(foundById?.title).isEqualTo("Lunch")
            
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun updateTransaction_shouldReflectChanges() = runTest {
        val transaction = TransactionEntity(
            id = 1,
            title = "Salary",
            amount = 3000.0,
            date = LocalDateTime.now(),
            type = TransactionType.INCOME,
            categoryId = 2,
            note = "Monthly payment"
        )
        dao.insertTransaction(transaction)

        val updatedTransaction = transaction.copy(amount = 3500.0, note = "With bonus")
        dao.updateTransaction(updatedTransaction)

        val found = dao.getTransactionById(1)
        assertThat(found?.amount).isEqualTo(3500.0)
        assertThat(found?.note).isEqualTo("With bonus")
    }

    @Test
    fun deleteTransaction_shouldRemoveFromDatabase() = runTest {
        val transaction = TransactionEntity(
            id = 1,
            title = "Coffee",
            amount = 4.0,
            date = LocalDateTime.now(),
            type = TransactionType.EXPENSE,
            categoryId = 1,
            note = ""
        )
        dao.insertTransaction(transaction)
        dao.deleteTransaction(transaction)

        val found = dao.getTransactionById(1)
        assertThat(found).isNull()
    }

    @Test
    fun deleteAllTransactions_shouldClearTable() = runTest {
        val t1 = TransactionEntity(title = "T1", amount = 10.0, date = LocalDateTime.now(), type = TransactionType.EXPENSE, categoryId = 1, note = "")
        val t2 = TransactionEntity(title = "T2", amount = 20.0, date = LocalDateTime.now(), type = TransactionType.INCOME, categoryId = 1, note = "")
        
        dao.insertTransaction(t1)
        dao.insertTransaction(t2)
        dao.deleteAllTransactions()

        dao.getTransactions().test {
            val list = awaitItem()
            assertThat(list).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
