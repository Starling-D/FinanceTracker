package com.example.financetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A user-defined spending category.
 *
 * @param icon  Material icon name (e.g. "restaurant", "directions_car").
 *              Resolved to an ImageVector in the UI layer.
 * @param color ARGB color used for the pie chart slice and category chip.
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val color: Int
)