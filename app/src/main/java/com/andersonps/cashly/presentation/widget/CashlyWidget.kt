package com.andersonps.cashly.presentation.widget

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.actionStartActivity
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.*
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.andersonps.cashly.MainActivity
import com.andersonps.cashly.R
import com.andersonps.cashly.domain.model.Transaction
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
        
        val resource = repository.getTransactions().first()
        val transactions = resource.data ?: emptyList()
        val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = income - expense
        val lastTransactions = transactions.take(3)

        provideContent {
            CashlyWidgetContent(balance, lastTransactions)
        }
    }

    @Composable
    private fun CashlyWidgetContent(balance: Double, lastTransactions: List<Transaction>) {
        val context = androidx.glance.LocalContext.current
        val primaryColor = ColorProvider(Color(0xFF2E7D32)) // Primary Green

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = context.getString(R.string.total_balance),
                style = TextStyle(
                    color = ColorProvider(Color.Gray),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = String.format(Locale.getDefault(), "$ %.2f", balance),
                style = TextStyle(
                    color = ColorProvider(if (balance >= 0) Color(0xFF10B981) else Color(0xFFEF4444)),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            
            if (lastTransactions.isNotEmpty()) {
                Spacer(modifier = GlanceModifier.height(8.dp))
                lastTransactions.forEach { tx ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tx.title,
                            style = TextStyle(fontSize = 11.sp),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "$%.2f", tx.amount),
                            style = TextStyle(
                                fontSize = 11.sp,
                                color = ColorProvider(if (tx.type == TransactionType.INCOME) Color(0xFF10B981) else Color(0xFFEF4444))
                            )
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(12.dp))
            Button(
                text = context.getString(R.string.add_transaction),
                onClick = actionStartActivity<MainActivity>(),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = primaryColor,
                    contentColor = ColorProvider(Color.White)
                )
            )
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun repository(): CashlyRepository
}
