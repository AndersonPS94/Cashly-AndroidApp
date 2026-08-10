package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.Category
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.util.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    operator fun invoke(): Flow<Resource<List<Category>>> = repository.getCategories()
}
