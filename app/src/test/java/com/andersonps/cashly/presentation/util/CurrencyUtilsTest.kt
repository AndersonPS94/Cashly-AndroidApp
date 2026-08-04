package com.andersonps.cashly.presentation.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.Locale

class CurrencyUtilsTest {

    @Test
    fun `formatCurrency should format correctly for USD`() {
        // Force locale for consistent test results
        Locale.setDefault(Locale.US)
        val result = CurrencyUtils.formatCurrency(1234.56, "USD")
        assertThat(result).contains("$1,234.56")
    }

    @Test
    fun `formatCurrency should format correctly for BRL`() {
        Locale.setDefault(Locale.forLanguageTag("pt-BR"))
        val result = CurrencyUtils.formatCurrency(1234.56, "BRL")
        // Using contains because formatting might have non-breaking spaces
        assertThat(result).contains("R$")
        assertThat(result).contains("1.234,56")
    }

    @Test
    fun `formatCurrency with invalid code should not crash`() {
        val result = CurrencyUtils.formatCurrency(100.0, "INVALID")
        assertThat(result).isNotEmpty()
    }
}
