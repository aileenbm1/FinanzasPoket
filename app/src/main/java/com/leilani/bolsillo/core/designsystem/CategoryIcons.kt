package com.leilani.bolsillo.core.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Elderly
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.House
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Redeem
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.vector.ImageVector

/** Iconos de línea disponibles para categorías, por clave guardada en la base de datos. */
object CategoryIcons {
    val all: Map<String, ImageVector> = linkedMapOf(
        "home" to Icons.Outlined.Home,
        "house" to Icons.Outlined.House,
        "bolt" to Icons.Outlined.Bolt,
        "water_drop" to Icons.Outlined.WaterDrop,
        "local_fire_department" to Icons.Outlined.LocalFireDepartment,
        "wifi" to Icons.Outlined.Wifi,
        "build" to Icons.Outlined.Build,
        "restaurant" to Icons.Outlined.Restaurant,
        "shopping_cart" to Icons.Outlined.ShoppingCart,
        "shopping_bag" to Icons.Outlined.ShoppingBag,
        "local_cafe" to Icons.Outlined.LocalCafe,
        "directions_car" to Icons.Outlined.DirectionsCar,
        "local_gas_station" to Icons.Outlined.LocalGasStation,
        "local_taxi" to Icons.Outlined.LocalTaxi,
        "shield" to Icons.Outlined.Shield,
        "fact_check" to Icons.Outlined.FactCheck,
        "favorite" to Icons.Outlined.FavoriteBorder,
        "medical_services" to Icons.Outlined.MedicalServices,
        "medication" to Icons.Outlined.Medication,
        "health_and_safety" to Icons.Outlined.HealthAndSafety,
        "fitness_center" to Icons.Outlined.FitnessCenter,
        "spa" to Icons.Outlined.Spa,
        "celebration" to Icons.Outlined.Celebration,
        "subscriptions" to Icons.Outlined.Subscriptions,
        "theater_comedy" to Icons.Outlined.TheaterComedy,
        "flight" to Icons.Outlined.Flight,
        "checkroom" to Icons.Outlined.Checkroom,
        "palette" to Icons.Outlined.Palette,
        "school" to Icons.Outlined.School,
        "menu_book" to Icons.AutoMirrored.Outlined.MenuBook,
        "computer" to Icons.Outlined.Computer,
        "account_balance" to Icons.Outlined.AccountBalance,
        "receipt_long" to Icons.AutoMirrored.Outlined.ReceiptLong,
        "receipt" to Icons.Outlined.Receipt,
        "credit_card" to Icons.Outlined.CreditCard,
        "handshake" to Icons.Outlined.Handshake,
        "storefront" to Icons.Outlined.Storefront,
        "local_shipping" to Icons.Outlined.LocalShipping,
        "inventory" to Icons.Outlined.Inventory2,
        "campaign" to Icons.Outlined.Campaign,
        "work" to Icons.Outlined.Work,
        "payments" to Icons.Outlined.Payments,
        "card_giftcard" to Icons.Outlined.CardGiftcard,
        "elderly" to Icons.Outlined.Elderly,
        "lightbulb" to Icons.Outlined.Lightbulb,
        "sell" to Icons.Outlined.Sell,
        "trending_up" to Icons.AutoMirrored.Outlined.TrendingUp,
        "savings" to Icons.Outlined.Savings,
        "pie_chart" to Icons.Outlined.PieChart,
        "show_chart" to Icons.AutoMirrored.Outlined.ShowChart,
        "star" to Icons.Outlined.Star,
        "redeem" to Icons.Outlined.Redeem,
        "add_circle" to Icons.Outlined.AddCircle,
        "pets" to Icons.Outlined.Pets,
    )

    fun get(key: String): ImageVector = all[key] ?: Icons.Outlined.Category

    /** Colores para elegir al editar una categoría. */
    val palette: List<Long> = listOf(
        0xFF0E7C5A, 0xFF2F9E6F, 0xFF1D4ED8, 0xFF0891B2, 0xFF7C3AED, 0xFFDB2777,
        0xFFC2410C, 0xFFF08A4B, 0xFFCA8A04, 0xFF64748B, 0xFF10201B, 0xFF9333EA,
    )
}
