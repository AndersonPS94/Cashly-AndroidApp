package com.andersonps.cashly.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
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
            
            // Novos ícones
            "savings", "piggy" -> Icons.Default.Savings
            "wallet" -> Icons.Default.AccountBalanceWallet
            "bank" -> Icons.Default.AccountBalance
            "credit_card" -> Icons.Default.CreditCard
            "shopping_cart" -> Icons.Default.ShoppingCart
            "store" -> Icons.Default.Store
            "build", "tools" -> Icons.Default.Build
            "shield", "security" -> Icons.Default.Shield
            "key" -> Icons.Default.Key
            "phone" -> Icons.Default.PhoneAndroid
            "tv" -> Icons.Default.Tv
            "computer" -> Icons.Default.Computer
            "book" -> Icons.AutoMirrored.Filled.MenuBook
            "library" -> Icons.AutoMirrored.Filled.LibraryBooks
            "gift" -> Icons.Default.CardGiftcard
            "redeem" -> Icons.Default.Redeem
            "checkroom" -> Icons.Default.Checkroom
            "face" -> Icons.Default.Face
            "group" -> Icons.Default.Group
            "church" -> Icons.Default.Church
            "volunteer_activism" -> Icons.Default.VolunteerActivism
            "spa" -> Icons.Default.Spa
            "self_improvement" -> Icons.Default.SelfImprovement
            "construction" -> Icons.Default.Construction
            "apartment" -> Icons.Default.Apartment
            "hotel" -> Icons.Default.Hotel
            "directions_bike" -> Icons.AutoMirrored.Filled.DirectionsBike
            "directions_transit" -> Icons.Default.DirectionsTransit
            "local_gas_station" -> Icons.Default.LocalGasStation
            "cleaning_services" -> Icons.Default.CleaningServices
            "visibility", "eye" -> Icons.Default.Visibility
            
            else -> Icons.Default.Category
        }
    }
}
