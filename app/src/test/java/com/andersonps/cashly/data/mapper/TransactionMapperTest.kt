package com.andersonps.cashly.data.mapper

import com.andersonps.cashly.data.local.entity.TransactionEntity
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.model.TransactionType
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDateTime

class TransactionMapperTest {

    @Test
    fun `toDomain should map TransactionEntity to Transaction correctly`() {
        val date = LocalDateTime.now()
        val entity = TransactionEntity(
            id = 1,
            title = "Lunch",
            amount = 25.5,
            date = date,
            type = TransactionType.EXPENSE,
            categoryId = 10,
            note = "Burger King",
            attachmentPath = null
        )

        val domain = entity.toDomain()

        assertThat(domain.id).isEqualTo(entity.id)
        assertThat(domain.title).isEqualTo(entity.title)
        assertThat(domain.amount).isEqualTo(entity.amount)
        assertThat(domain.date).isEqualTo(entity.date)
        assertThat(domain.type).isEqualTo(entity.type)
        assertThat(domain.categoryId).isEqualTo(entity.categoryId)
        assertThat(domain.note).isEqualTo(entity.note)
    }

    @Test
    fun `toEntity should map Transaction to TransactionEntity correctly`() {
        val date = LocalDateTime.now()
        val domain = Transaction(
            id = 2,
            title = "Investment Return",
            amount = 100.0,
            date = date,
            type = TransactionType.INCOME,
            categoryId = 5,
            note = "Stock dividends"
        )

        val entity = domain.toEntity()

        assertThat(entity.id).isEqualTo(domain.id)
        assertThat(entity.title).isEqualTo(domain.title)
        assertThat(entity.amount).isEqualTo(domain.amount)
        assertThat(entity.date).isEqualTo(domain.date)
        assertThat(entity.type).isEqualTo(domain.type)
        assertThat(entity.categoryId).isEqualTo(domain.categoryId)
        assertThat(entity.note).isEqualTo(domain.note)
    }
}
