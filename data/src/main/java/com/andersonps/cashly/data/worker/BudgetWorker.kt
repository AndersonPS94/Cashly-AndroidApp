package com.andersonps.cashly.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.andersonps.cashly.domain.repository.CashlyRepository
import com.andersonps.cashly.domain.repository.UserPreferencesRepository
import com.andersonps.cashly.domain.usecase.GetDashboardDataUseCase
import com.andersonps.cashly.domain.service.NotificationService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.YearMonth
import java.util.concurrent.TimeUnit

@HiltWorker
class BudgetWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val notificationService: NotificationService
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val thresholdRes = userPreferencesRepository.getBudgetThreshold().first()
        // threshold is a Float from domain
        val threshold = thresholdRes
        
        val dashboardDataRes = getDashboardDataUseCase(YearMonth.now()).first()
        val dashboardData = dashboardDataRes.data ?: return Result.success()
        
        dashboardData.categoryBudgets.forEach { budgetProgress ->
            val percentValue = budgetProgress.percent * 100
            if (percentValue >= threshold) {
                notificationService.showBudgetAlert(
                    budgetProgress.category.name,
                    percentValue.toInt()
                )
            }
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "budget_check_work"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<BudgetWorker>(
                1, TimeUnit.DAYS
            ).setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
