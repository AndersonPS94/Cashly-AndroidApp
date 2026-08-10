package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.repository.CashlyRepository
import javax.inject.Inject

class DeleteCategoryUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    suspend operator fun invoke(category: Category) = repository.deleteCategory(category)
}
