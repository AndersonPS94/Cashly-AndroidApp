package com.andersonps.cashly.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.andersonps.cashly.domain.model.RecurrenceInterval
import com.andersonps.cashly.domain.model.Transaction
import com.andersonps.cashly.domain.repository.CashlyRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDateTime

@HiltWorker
class RecurringTransactionWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: CashlyRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val resource = repository.getRecurringTransactions()
        val recurringTransactions = resource.data ?: return Result.success()
        val now = LocalDateTime.now()

        recurringTransactions.forEach { transaction ->
            var nextOccurrence = transaction.nextOccurrence ?: transaction.date
            
            while (nextOccurrence.isBefore(now)) {
                // Create new transaction
                val newTransaction = transaction.copy(
                    id = 0,
                    date = nextOccurrence,
                    isRecurring = false, // The new one is a record, not the template
                    recurrenceInterval = RecurrenceInterval.NONE,
                    nextOccurrence = null
                )
                repository.addTransaction(newTransaction)

                // Calculate next date for the template
                nextOccurrence = calculateNextOccurrence(nextOccurrence, transaction.recurrenceInterval)
            }

            // Update the template with the new nextOccurrence
            if (nextOccurrence != transaction.nextOccurrence) {
                repository.updateTransaction(transaction.copy(nextOccurrence = nextOccurrence))
            }
        }

        return Result.success()
    }

    private fun calculateNextOccurrence(current: LocalDateTime, interval: RecurrenceInterval): LocalDateTime {
        return when (interval) {
            RecurrenceInterval.DAILY -> current.plusDays(1)
            RecurrenceInterval.WEEKLY -> current.plusWeeks(1)
            RecurrenceInterval.MONTHLY -> current.plusMonths(1)
            RecurrenceInterval.YEARLY -> current.plusYears(1)
            RecurrenceInterval.NONE -> current
        }
    }
}
