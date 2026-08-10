package com.andersonps.cashly.domain.service

interface NotificationService {
    fun showBudgetAlert(categoryName: String, percent: Int)
}
