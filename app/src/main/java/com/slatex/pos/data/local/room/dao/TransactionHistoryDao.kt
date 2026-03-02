package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.order.OrderTransaction

@Dao
interface TransactionHistoryDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentDetails(paymentPaymentDetails: List<OrderTransaction>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderPaymentDetail(item: OrderTransaction)

    @Transaction
    @Query("SELECT * FROM OrderTransaction WHERE isSync = 0")
    suspend fun getUnsyncedTransactionHistory(): List<OrderTransaction>

    @Transaction
    @Query("SELECT * FROM OrderTransaction WHERE isSync = 0 ORDER BY timestamp ASC")
    suspend fun getSingleUnsyncedTransactionHistoryByAscending(): OrderTransaction?

    @Transaction
    @Query("UPDATE OrderTransaction SET isSync = :isSync WHERE transactionSession = :sessionId")
    suspend fun updateSyncStatusBySessionId(sessionId: String, isSync: Int)

    @Transaction
    @Query(
        """
    UPDATE OrderTransaction 
    SET 
        transactionId = :transactionId,
        transactionResponse = :transactionResponse,
        paymentStatus = :paymentStatus,
        localDateTime = :localDateTime,
        timestamp = :timeStamp,
        isSync = :isSync
    WHERE transactionSession = :transactionSession
"""
    )
    suspend fun updateTransactionHistoryById(
        transactionSession: String,
        transactionId: String,
        transactionResponse: String,
        paymentStatus: Int,
        localDateTime: String,
        timeStamp: Long,
        isSync: Boolean
    )

    @Transaction
    @Query("DELETE FROM OrderTransaction")
    suspend fun clearOrderTransaction()
}