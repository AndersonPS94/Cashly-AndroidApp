package com.andersonps.cashly.presentation.widget

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.andersonps.cashly.MainActivity
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.TransactionType
import com.andersonps.cashly.domain.repository.CashlyRepository
import dagger.hilt.EntryPoint
import dagger.hilt.EntryPoints
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import java.util.Locale

class CashlyWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = EntryPoints.get(context.applicationContext, WidgetEntryPoint::class.java).repository()
        
        val transactions = repository.getTransactions().first()
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = income - expense

        provideContent {
            CashlyWidgetContent(balance)
        }
    }

    @Composable
    private fun CashlyWidgetContent(balance: Double) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White) // Keeping it simple for now
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total Balance",
                style = TextStyle(
                    color = ColorProvider(Color.Gray),
                    fontSize = 12.sp
                )
            )
            Text(
                text = String.format(Locale.getDefault(), "$ %.2f", balance),
                style = TextStyle(
                    color = ColorProvider(if (balance >= 0) Color(0xFF10B981) else Color(0xFFEF4444)),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(12.dp))
            Button(
                text = "Quick Add",
                onClick = actionStartActivity<MainActivity>()
            )
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun repository(): CashlyRepository
}
