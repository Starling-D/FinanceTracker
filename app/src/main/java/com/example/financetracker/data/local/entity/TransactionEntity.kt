package com.example.financetracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single income or expense transaction.
 *
 * [isRecurring] was introduced in DB version 2 via MIGRATION_1_2.
 * The @ColumnInfo(defaultValue = "0") matches the migration SQL exactly —
 * this is required or Room's schema validator will throw after a migration.
 */
@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("categoryId"), Index("date")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val categoryId: Long,
    /** Epoch millis. Kept as Long for simple filtering and ordering. */
    val date: Long,
    val note: String = "",
    val type: TransactionType,
    @ColumnInfo(defaultValue = "0") val isRecurring: Boolean = false
)