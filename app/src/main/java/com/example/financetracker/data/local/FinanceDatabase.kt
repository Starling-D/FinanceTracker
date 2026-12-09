package com.example.financetracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.financetracker.data.local.dao.CategoryDao
import com.example.financetracker.data.local.dao.TransactionDao
import com.example.financetracker.data.local.entity.CategoryEntity
import com.example.financetracker.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class FinanceDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        const val DB_NAME = "finance_tracker.db"

        /**
         * v1 -> v2 adds the isRecurring flag on transactions.
         * The DEFAULT 0 must match @ColumnInfo(defaultValue = "0") on the entity.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE transactions " +
                            "ADD COLUMN isRecurring INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun build(context: Context): FinanceDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                FinanceDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(SeedCallback())
                .build()
    }
}

/**
 * Inserts the five default categories the first time the database is created.
 * Runs only on onCreate — never on upgrade, so user data is never touched.
 */
private class SeedCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        val defaults: List<Array<Any>> = listOf(
            arrayOf("Food",      "restaurant",     0xFFEF5350.toInt()),
            arrayOf("Transport", "directions_car", 0xFF42A5F5.toInt()),
            arrayOf("Bills",     "receipt_long",   0xFFFFA726.toInt()),
            arrayOf("Shopping",  "shopping_bag",   0xFFAB47BC.toInt()),
            arrayOf("Salary",    "payments",       0xFF66BB6A.toInt())
        )

        defaults.forEach { row ->
            db.execSQL(
                "INSERT INTO categories (name, icon, color) VALUES (?, ?, ?)",
                row
            )
        }
    }
}