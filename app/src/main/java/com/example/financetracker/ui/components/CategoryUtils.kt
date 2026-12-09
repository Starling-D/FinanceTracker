package com.example.financetracker.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

val availableIcons = mapOf(
    "restaurant" to Icons.Default.Restaurant,
    "directions_car" to Icons.Default.DirectionsCar,
    "receipt_long" to Icons.Default.Receipt,
    "shopping_bag" to Icons.Default.ShoppingBag,
    "payments" to Icons.Default.Payments,
    "home" to Icons.Default.Home,
    "fitness_center" to Icons.Default.FitnessCenter,
    "movie" to Icons.Default.Movie,
    "pets" to Icons.Default.Pets
)

val availableColors = listOf(
    0xFFEF5350.toInt(), // Red
    0xFF42A5F5.toInt(), // Blue
    0xFFFFA726.toInt(), // Orange
    0xFFAB47BC.toInt(), // Purple
    0xFF66BB6A.toInt(), // Green
    0xFF26A69A.toInt(), // Teal
    0xFFFF7043.toInt(), // Deep Orange
    0xFF78909C.toInt()  // Blue Grey
)