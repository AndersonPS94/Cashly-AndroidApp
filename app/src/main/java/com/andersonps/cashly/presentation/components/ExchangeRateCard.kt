package com.andersonps.cashly.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andersonps.cashly.domain.model.ExchangeRate
import java.text.NumberFormat
import java.util.Locale

import com.andersonps.cashly.core.theme.LocalCurrencyCode

@Composable
fun ExchangeRateCard(
    rates: List<ExchangeRate>,
    isVisible: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (rates.isEmpty()) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        rates.take(2).forEach { rate ->
            ExchangeRateItem(
                rate = rate,
                isVisible = isVisible,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ExchangeRateItem(
    rate: ExchangeRate,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val currencyCode = LocalCurrencyCode.current

    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${rate.code} / $currencyCode",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            val variation = rate.variation
            Text(
                text = if (isVisible) String.format(Locale.US, "%.2f", rate.rate) else "••••",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                color = if (isVisible && variation != null && variation >= 0) 
                    MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
