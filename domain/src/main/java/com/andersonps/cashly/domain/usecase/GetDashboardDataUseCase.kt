package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.model.CategoryBudgetProgress
import com.andersonps.cashly.domain.model.DashboardData
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.util.Resource
import com.andersonps.cashly.core.util.UiText
import com.andersonps.cashly.core.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.YearMonth
import javax.inject.Inject

/**
 * Caso de uso para obter os dados consolidados do Dashboard para um mês específico.
 * 
 * Esta classe está preparada para ser exposta como uma AppFunction no Android 16+ 
 * para integração com agentes de IA.
 */
class GetDashboardDataUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    /**
     * Calcula os dados do dashboard de forma otimizada (O(N)).
     *
     * @param month O mês e ano para o qual os dados devem ser recuperados.
     * @return Um [Flow] contendo os [DashboardData] calculados.
     */
    operator fun invoke(month: YearMonth): Flow<Resource<DashboardData>> {
        return combine(
            repository.getTransactions(),
            repository.getCategories()
        ) { transactionsRes, categoriesRes ->
            if (transactionsRes is Resource.Loading || categoriesRes is Resource.Loading) {
                return@combine Resource.Loading()
            }
            
            if (transactionsRes is Resource.Error) {
                return@combine Resource.Error(transactionsRes.message ?: UiText.StringResource(R.string.unknown_error))
            }
            if (categoriesRes is Resource.Error) {
                return@combine Resource.Error(categoriesRes.message ?: UiText.StringResource(R.string.unknown_error))
            }

            val transactions = transactionsRes.data ?: emptyList()
            val categories = categoriesRes.data ?: emptyList()

            val filteredTransactions = transactions.filter {
                YearMonth.from(it.date) == month
            }

            val income = filteredTransactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            
            val expense = filteredTransactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
            
            // Map categories for easier lookup
            val categoryMap = categories.associateBy { it.id }

            val categoryTotals = filteredTransactions
                .groupBy { it.categoryId }
                .mapNotNull { (categoryId, transList) ->
                    categoryMap[categoryId]?.let { category ->
                        val total = transList.sumOf { 
                            if (it.type == category.type) it.amount else -it.amount 
                        }
                        category to total
                    }
                }.toMap()

            // Calculate budgets - Otimizado e seguro (sem !!)
            val categoryBudgets = categories.mapNotNull { category ->
                val budget = category.monthlyBudget
                if (budget != null && budget > 0) {
                    val spent = categoryTotals[category] ?: 0.0
                    CategoryBudgetProgress(
                        category = category,
                        spent = spent,
                        budget = budget,
                        percent = (spent / budget).toFloat().coerceIn(0f, 1.1f)
                    )
                } else null
            }

            // Calculate balance evolution - Otimização O(N) para Android 16+
            val transactionsByDay = filteredTransactions.groupBy { it.date.dayOfMonth }
            val daysInMonth = month.lengthOfMonth()
            var currentCumulative = 0.0
            val evolution = LinkedHashMap<Int, Double>(daysInMonth)
            
            for (day in 1..daysInMonth) {
                val dayTransactions = transactionsByDay[day]
                if (dayTransactions != null) {
                    currentCumulative += dayTransactions.sumOf { 
                        if (it.type == TransactionType.INCOME) it.amount else -it.amount 
                    }
                }
                evolution[day] = currentCumulative
            }

            Resource.Success(
                DashboardData(
                    balance = income - expense,
                    totalIncome = income,
                    totalExpense = expense,
                    recentTransactions = filteredTransactions.take(5),
                    categorySpending = categoryTotals,
                    monthlyHistory = emptyMap(),
                    balanceEvolution = evolution,
                    categoryBudgets = categoryBudgets
                )
            )
        }
    }
}
