package com.andersonps.cashly.domain.model

import androidx.compose.runtime.Immutable

/**
 * Representa os dados consolidados do painel financeiro para um determinado período.
 * Esta classe é imutável para otimização de performance no Jetpack Compose.
 *
 * @property balance O saldo total (Receitas - Despesas).
 * @property totalIncome O valor total de todas as receitas no período.
 * @property totalExpense O valor total de todas as despesas no período.
 * @property recentTransactions Lista das transações mais recentes.
 * @property categorySpending Mapa agrupando gastos totais por categoria.
 * @property monthlyHistory Histórico mensal para comparação.
 * @property balanceEvolution Evolução do saldo acumulado dia a dia.
 * @property categoryBudgets Progresso do orçamento para cada categoria definida.
 */
@Immutable
data class DashboardData(
    val balance: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val recentTransactions: List<Transaction>,
    val categorySpending: Map<Category, Double>,
    val monthlyHistory: Map<String, Double>,
    val balanceEvolution: Map<Int, Double> = emptyMap(),
    val categoryBudgets: List<CategoryBudgetProgress> = emptyList()
)
