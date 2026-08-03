package com.andersonps.cashly.data.mapper

import com.andersonps.cashly.data.local.entity.CategoryEntity
import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.model.TransactionType
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CategoryMapperTest {

    @Test
    fun `toDomain should map CategoryEntity to Category correctly`() {
        val entity = CategoryEntity(
            id = 1,
            name = "Food",
            icon = "ic_food",
            color = 0xFF0000FF,
            type = TransactionType.EXPENSE,
            monthlyBudget = 500.0
        )

        val domain = entity.toDomain()

        assertThat(domain.id).isEqualTo(entity.id)
        assertThat(domain.name).isEqualTo(entity.name)
        assertThat(domain.icon).isEqualTo(entity.icon)
        assertThat(domain.color).isEqualTo(entity.color)
        assertThat(domain.type).isEqualTo(entity.type)
        assertThat(domain.monthlyBudget).isEqualTo(entity.monthlyBudget)
    }

    @Test
    fun `toEntity should map Category to CategoryEntity correctly`() {
        val domain = Category(
            id = 2,
            name = "Salary",
            icon = "ic_money",
            color = 0xFF00FF00,
            type = TransactionType.INCOME,
            monthlyBudget = null
        )

        val entity = domain.toEntity()

        assertThat(entity.id).isEqualTo(domain.id)
        assertThat(entity.name).isEqualTo(domain.name)
        assertThat(entity.icon).isEqualTo(domain.icon)
        assertThat(entity.color).isEqualTo(domain.color)
        assertThat(entity.type).isEqualTo(domain.type)
        assertThat(entity.monthlyBudget).isEqualTo(domain.monthlyBudget)
    }
}
