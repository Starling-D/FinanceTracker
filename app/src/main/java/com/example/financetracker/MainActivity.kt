/*
 * =======================================================================================
 * AI INTEGRITY STATEMENT
 * =======================================================================================
 * Project: Final Capstone Project – Personal Finance Tracker (FinanceTracker App)
 *
 * I declare that I utilized AI in the
 * development of this project for the following specific purposes:
 *
 * 1. Scaffolding: Generating boilerplate code for the Room database (Entities, DAOs),
 *    DataStore, and Repository patterns.
 * 2. UI Drafting: Assisting with the initial Jetpack Compose layout structures and
 *    custom Canvas drawing logic.
 * 3. Debugging: Identifying and resolving dependency conflicts (AAR metadata) and
 *    Compose scoping errors.
 *
 * I certify that I have reviewed, understood, and tested all code included in this
 * submission. I understand the MVVM architecture, the database migration strategy,
 * and the Flow-based state management used throughout the application. The final
 * application compiles and runs successfully on API 36.
 *
 * =======================================================================================
 */

package com.example.financetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.financetracker.ui.navigation.AppNavigation
import com.example.financetracker.ui.theme.FinanceTrackerTheme
import com.example.financetracker.viewmodel.FinanceViewModel
import com.example.financetracker.viewmodel.SettingsViewModel
import com.example.financetracker.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as FinanceApp
        val factory = ViewModelFactory(app.financeRepository, app.settingsRepository)

        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            val financeViewModel: FinanceViewModel = viewModel(factory = factory)

            val isDarkTheme by settingsViewModel.darkTheme.collectAsStateWithLifecycle()

            FinanceTrackerTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    financeViewModel = financeViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}