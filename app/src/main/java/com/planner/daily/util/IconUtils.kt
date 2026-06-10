package com.planner.daily.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

object IconUtils {
    val availableIcons = listOf(
        "work" to Icons.Default.Work, "home" to Icons.Default.Home,
        "favorite" to Icons.Default.Favorite, "school" to Icons.Default.School,
        "label" to Icons.Default.Label, "flight" to Icons.Default.Flight,
        "savings" to Icons.Default.Savings, "shopping_cart" to Icons.Default.ShoppingCart,
        "restaurant" to Icons.Default.Restaurant, "fitness_center" to Icons.Default.FitnessCenter,
        "directions_car" to Icons.Default.DirectionsCar, "pets" to Icons.Default.Pets,
        "celebration" to Icons.Default.Celebration, "star" to Icons.Default.Star
    )
    fun iconFor(name: String): ImageVector = availableIcons.find { it.first == name }?.second ?: Icons.Default.Label
}
