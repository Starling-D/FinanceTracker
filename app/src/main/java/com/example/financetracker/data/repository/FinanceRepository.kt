package com.example.financetracker.data.repository

import com.example.financetracker.data.local.dao.CategoryDao
import com.example.financetracker.data.local.dao.TransactionDao
import com.example.financetracker.data.local.entity.CategoryEntity
import com.example.financetracker.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Single point of access to the data layer.
 * The ViewModel talks only to this class — never to the DAOs directly.
 */
class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) {

    // --- Reactive reads -----------------------------------------------------

    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()

    fun observeRecentTransactions(limit: Int = 5): Flow<List<TransactionEntity>> =
        transactionDao.observeRecent(limit)

    fun searchTransactions(
        query: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<TransactionEntity>> =
        transactionDao.search(query, startDate, endDate)

    // --- Transactions -------------------------------------------------------

    suspend fun getTransaction(id: Long): TransactionEntity? =
        transactionDao.getById(id)

    suspend fun addTransaction(transaction: TransactionEntity): Long =
        transactionDao.insert(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        transactionDao.update(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.delete(transaction)

    // --- Categories ---------------------------------------------------------

    suspend fun getCategory(id: Long): CategoryEntity? =
        categoryDao.getById(id)

    suspend fun countTransactionsInCategory(categoryId: Long): Int =
        categoryDao.countTransactionsInCategory(categoryId)

    suspend fun addCategory(category: CategoryEntity): Long =
        categoryDao.insert(category)

    suspend fun updateCategory(category: CategoryEntity) =
        categoryDao.update(category)

    suspend fun deleteCategory(category: CategoryEntity) =
        categoryDao.delete(category)
}