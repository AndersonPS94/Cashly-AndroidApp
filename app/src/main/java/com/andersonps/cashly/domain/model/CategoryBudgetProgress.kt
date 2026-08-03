package com.andersonps.cashly.domain.model

import androidx.compose.runtime.Immutable

/**
 * Representa o progresso do orçamento de uma categoria específica.
 *
 * @property category A categoria associada ao orçamento.
 * @property spent O valor total já gasto nesta categoria.
 * @property budget O valor limite definido para o orçamento mensal.
 * @property percent O percentual de utilização do orçamento (0.0 a 1.0+).
 */
@Immutable
data class CategoryBudgetProgress(
    val category: Category,
    val spent: Double,
    val budget: Double,
    val percent: Float
)
