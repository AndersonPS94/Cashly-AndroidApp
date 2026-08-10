package com.andersonps.cashly.presentation.util

import android.content.Context
import com.andersonps.cashly.domain.service.NotificationService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class NotificationServiceImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : NotificationService {
    override fun showBudgetAlert(categoryName: String, percent: Int) {
        NotificationHelper.showBudgetAlert(context, categoryName, percent)
    }
}
