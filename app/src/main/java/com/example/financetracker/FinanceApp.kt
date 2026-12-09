package com.example.financetracker

import android.app.Application
import com.example.financetracker.data.local.FinanceDatabase
import com.example.financetracker.data.repository.FinanceRepository
import com.example.financetracker.data.settings.SettingsRepository
import com.example.financetracker.notifications.NotificationHelper // <-- Added import

class FinanceApp : Application() {

    // Lazy initialization: these are only created when first accessed
    val database by lazy { FinanceDatabase.build(this) }
    val financeRepository by lazy {
        FinanceRepository(database.transactionDao(), database.categoryDao())
    }
    val settingsRepository by lazy { SettingsRepository(this) }

    // <-- Added onCreate method
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}