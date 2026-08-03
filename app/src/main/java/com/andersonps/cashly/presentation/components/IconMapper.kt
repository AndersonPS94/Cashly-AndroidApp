package com.andersonps.cashly.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {
    fun map(iconName: String): ImageVector {
        return when (iconName.lowercase()) {
            "restaurant", "food" -> Icons.Default.Restaurant
            "localcafe", "coffee" -> Icons.Default.LocalCafe
            "directions_car", "transport", "uber", "directionscar" -> Icons.Default.DirectionsCar
            "directions_bus", "bus" -> Icons.Default.DirectionsBus
            "directions_run", "fitness", "gym" -> Icons.AutoMirrored.Filled.DirectionsRun
            "celebration", "party" -> Icons.Default.Celebration
            "flight", "travel" -> Icons.Default.Flight
            "payments", "salary", "work", "workoutline" -> Icons.Default.Work
            "freelance", "business" -> Icons.Default.BusinessCenter
            "investments", "trending_up" -> Icons.AutoMirrored.Filled.TrendingUp
            "gifts", "giftcard" -> Icons.Default.CardGiftcard
            "bonus", "stars" -> Icons.Default.Stars
            "refund", "money" -> Icons.Default.MonetizationOn
            "medical_services", "health", "hospital" -> Icons.Default.MedicalServices
            "school", "education" -> Icons.Default.School
            "sports_esports", "leisure", "games" -> Icons.Default.SportsEsports
            "shopping", "amazon", "localmall", "shop" -> Icons.Default.LocalMall
            "rent", "home", "house" -> Icons.Default.Home
            "pets", "animal" -> Icons.Default.Pets
            "movie", "entertainment", "cinema" -> Icons.Default.Movie
            "electric_bolt", "energy", "utility" -> Icons.Default.ElectricBolt
            "water_drop", "water" -> Icons.Default.WaterDrop
            "router", "internet" -> Icons.Default.Router
            "edit" -> Icons.Default.Edit
            "date" -> Icons.Default.DateRange
            "note" -> Icons.AutoMirrored.Filled.Notes
            else -> Icons.Default.Category
        }
    }
}
