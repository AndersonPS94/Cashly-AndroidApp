package com.andersonps.cashly.presentation.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.andersonps.cashly.R

@Composable
fun getLocalizedCategoryName(name: String, icon: String, isDefault: Boolean = false): String {
    val context = LocalContext.current
    return getLocalizedCategoryName(context, name, icon, isDefault)
}

fun getLocalizedCategoryName(context: Context, name: String, icon: String, isDefault: Boolean = false): String {
    if (!isDefault) return name

    return when (icon.lowercase()) {
        "restaurant", "food" -> context.getString(R.string.category_food)
        "directions_car", "transport", "uber", "directionscar" -> context.getString(R.string.category_transport)
        "payments", "salary", "work", "workoutline" -> context.getString(R.string.category_salary)
        "freelance", "business" -> context.getString(R.string.category_freelance)
        "investments", "trending_up" -> context.getString(R.string.category_investments)
        "gifts", "giftcard" -> context.getString(R.string.category_gifts)
        "bonus", "stars" -> context.getString(R.string.category_bonus)
        "refund", "money" -> context.getString(R.string.category_refund)
        "shopping", "amazon", "localmall", "shop" -> context.getString(R.string.category_shopping)
        "medical_services", "health", "hospital" -> context.getString(R.string.category_health)
        "school", "education" -> context.getString(R.string.category_education)
        "sports_esports", "leisure", "games" -> context.getString(R.string.category_leisure)
        "rent", "home", "house" -> context.getString(R.string.category_rent)
        else -> {
            // Se não bater pelo ícone, tenta pelo nome (fallback para dados antigos)
            when (name.lowercase()) {
                "food", "dining & food", "alimentação" -> context.getString(R.string.category_food)
                "transport", "transporte" -> context.getString(R.string.category_transport)
                "shopping", "compras" -> context.getString(R.string.category_shopping)
                "rent", "housing", "aluguel" -> context.getString(R.string.category_rent)
                "salary", "salário" -> context.getString(R.string.category_salary)
                "freelance" -> context.getString(R.string.category_freelance)
                "investments", "investimentos" -> context.getString(R.string.category_investments)
                "gifts", "presentes" -> context.getString(R.string.category_gifts)
                "bonus", "bônus" -> context.getString(R.string.category_bonus)
                "refund", "reembolso" -> context.getString(R.string.category_refund)
                "health", "saúde" -> context.getString(R.string.category_health)
                "education", "educação" -> context.getString(R.string.category_education)
                "leisure", "lazer" -> context.getString(R.string.category_leisure)
                else -> name
            }
        }
    }
}

