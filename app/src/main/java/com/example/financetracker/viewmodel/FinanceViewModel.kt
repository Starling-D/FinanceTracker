package com.example.financetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financetracker.data.local.entity.CategoryEntity
import com.example.financetracker.data.local.entity.TransactionEntity
import com.example.financetracker.data.local.entity.TransactionType
import com.example.financetracker.data.repository.FinanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val categoryBreakdown: Map<CategoryEntity, Double> = emptyMap()
)

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dashboardState: StateFlow<DashboardUiState> = combine(transactions, categories) { txs, cats ->
        val income = txs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = txs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

        val categoryMap = mutableMapOf<CategoryEntity, Double>()
        cats.forEach { category ->
            val spent = txs.filter { it.categoryId == category.id && it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
            if (spent > 0) categoryMap[category] = spent
        }

        DashboardUiState(
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense,
            categoryBreakdown = categoryMap
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    // Transactions CRUD
    fun addTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repository.addTransaction(tx)
    }

    fun updateTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repository.updateTransaction(tx)
    }

    fun deleteTransaction(tx: TransactionEntity) = viewModelScope.launch {
        repository.deleteTransaction(tx)
    }

    // Categories CRUD
    fun addCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.addCategory(category)
    }

    fun updateCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.updateCategory(category)
    }

    fun deleteCategory(category: CategoryEntity) = viewModelScope.launch {
        repository.deleteCategory(category)
    }

    suspend fun getTransaction(id: Long) = repository.getTransaction(id)
    suspend fun countTransactionsInCategory(id: Long) = repository.countTransactionsInCategory(id)
}