# FinanceTracker 📱💰

FinanceTracker is a full-stack, feature-complete Personal Finance Tracker Android application. Built as a final capstone project, this app demonstrates modern Android development practices using Kotlin, Jetpack Compose, and the MVVM architecture.

## 🚀 Features

*   **Dashboard:** View total balance, income, and expenses with animated counters. Includes a custom Canvas donut chart for spending breakdowns and a list of recent transactions.
*   **Transaction Management:** Add, edit, and view detailed transactions with form validation, custom date picking, and dynamic category assignment.
*   **History & Search:** Search through past transactions and filter by date (All, This Week, This Month).
*   **Gestures & Animations:** 
    *   Swipe-to-delete functionality on transaction items with an "Undo" Snackbar.
    *   `AnimatedVisibility` for smooth expandable transaction detail cards.
*   **Category Management:** Full CRUD operations for custom categories with selectable icons and colors. Includes foreign key constraints to prevent deleting categories in use.
*   **Settings & Persistence:** DataStore Preferences used to save user preferences (Currency symbol, Dynamic Dark/Light Mode, Notification toggle).
*   **Notifications:** Simulated daily spending summary triggered via the Dashboard, complete with Android 13+ runtime permission handling.
*   **Database:** Room Database with complete CRUD operations, seed data injection, and active version migration (`MIGRATION_1_2`).

## 🛠️ Tech Stack

*   **Language:** [Kotlin](https://kotlinlang.org/)
*   **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material Design 3)
*   **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
*   **Local Database:** [Room](https://developer.android.com/training/data-storage/room)
*   **Asynchronous Programming:** Kotlin Coroutines & Flow / StateFlow
*   **Navigation:** [Jetpack Navigation Compose](https://developer.android.com/jetpack/androidx/releases/navigation)
*   **Preferences:** [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore)

## 🏗️ Architecture Overview

The application follows strict Unidirectional Data Flow (UDF) and separation of concerns:
*   **Data Layer:** Room database (`TransactionEntity`, `CategoryEntity`) and DataStore for settings.
*   **Domain Layer:** `FinanceRepository` handles all data operations, exposing data as Kotlin Flows.
*   **Presentation Layer:** `FinanceViewModel` and `SettingsViewModel` process the data into UI state. The Jetpack Compose UI observes this state via `collectAsStateWithLifecycle()`.

## ⚙️ Getting Started

1. Clone this repository:
   ```bash
   git clone https://github.com/YourUsername/FinanceTracker.git
