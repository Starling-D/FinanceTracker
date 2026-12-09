package com.example.financetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.financetracker.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<TransactionEntity>>

    /**
     * Search + date range. An empty [query] matches everything.
     * [startDate] and [endDate] are epoch millis, inclusive on both ends.
     */
    @Query(
        """
        SELECT * FROM transactions
        WHERE (:query = '' OR note LIKE '%' || :query || '%')
          AND date >= :startDate
          AND date <= :endDate
        ORDER BY date DESC, id DESC
        """
    )
    fun search(query: String, startDate: Long, endDate: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    /**
     * REPLACE strategy is intentional: it lets the Undo Snackbar re-insert
     * a deleted row with its original id, restoring it exactly.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)
}