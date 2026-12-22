package com.niteni.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.niteni.app.data.local.entity.TransactionEntity
import com.niteni.app.data.local.entity.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Transaction
    @Query(
        "SELECT * FROM transactions " +
            "WHERE dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "ORDER BY dateMillis DESC, id DESC"
    )
    fun observeByDateRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithCategory>>

    @Transaction
    @Query(
        "SELECT * FROM transactions " +
            "WHERE categoryId = :categoryId AND dateMillis >= :startMillis AND dateMillis < :endMillis " +
            "ORDER BY dateMillis DESC, id DESC"
    )
    fun observeByCategoryAndDateRange(
        categoryId: Long,
        startMillis: Long,
        endMillis: Long
    ): Flow<List<TransactionWithCategory>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE categoryId = :categoryId ORDER BY dateMillis DESC, id DESC")
    fun observeByCategory(categoryId: Long): Flow<List<TransactionWithCategory>>

    @Transaction
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionWithCategory>>

    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>)

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun countTransactions(): Int
}
