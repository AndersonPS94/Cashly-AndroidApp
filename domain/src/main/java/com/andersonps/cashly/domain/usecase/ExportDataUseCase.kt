package com.andersonps.cashly.domain.usecase

import com.andersonps.cashly.domain.repository.CashlyRepository
import kotlinx.coroutines.flow.first
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class ExportDataUseCase @Inject constructor(
    private val repository: CashlyRepository
) {
    suspend operator fun invoke(): String {
        val transactionsRes = repository.getTransactions().first()
        val categoriesRes = repository.getCategories().first()
        
        val transactions = transactionsRes.data ?: emptyList()
        val categories = categoriesRes.data ?: emptyList()
        
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

        val csvBuilder = StringBuilder()
        csvBuilder.append("Date,Title,Category,Amount,Type,Note\n")

        transactions.sortedByDescending { it.date }.forEach { tx ->
            val categoryName = categories.find { it.id == tx.categoryId }?.name ?: "Unknown"
            csvBuilder.append("${tx.date.format(formatter)},")
            csvBuilder.append("${tx.title.replace(",", " ")},")
            csvBuilder.append("${categoryName},")
            csvBuilder.append("${tx.amount},")
            csvBuilder.append("${tx.type.name},")
            csvBuilder.append("${tx.note.replace(",", " ").replace("\n", " ")}\n")
        }

        return csvBuilder.toString()
    }
}
