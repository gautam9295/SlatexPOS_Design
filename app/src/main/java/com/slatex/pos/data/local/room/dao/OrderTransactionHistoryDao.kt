package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.slatex.pos.domain.dto.response.order.OrderTransactionHistory

@Dao
interface OrderTransactionHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderTransactionHistory(paymentPaymentDetails: List<OrderTransactionHistory>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTransactionHistory(item: OrderTransactionHistory): Long

    @Query("SELECT * FROM order_transaction_history WHERE isSync = 0")
    suspend fun getUnsyncedTransactionHistory(): List<OrderTransactionHistory>

    @Query("SELECT * FROM order_transaction_history WHERE sessionId = :sessionId AND isSync = 0")
    suspend fun getUnsyncedTransactionHistory(sessionId: String): List<OrderTransactionHistory>

    @Query("UPDATE order_transaction_history SET isSync = :isSync WHERE localGeneratedTransactionHistoryId = :sessionId")
    suspend fun updateSyncStatusBySessionId(sessionId: Int, isSync: Boolean)

    @Query(
        """
    UPDATE order_transaction_history 
    SET 
        transactionId = :transactionId,
        transactionResponse = :transactionResponse,
        paymentStatus = :paymentStatus,
        localDateTime = :localDateTime,
        isSync = :isSync
    WHERE localGeneratedTransactionHistoryId = :id AND sessionId = :sessionId
"""
    )
    fun updateTransactionHistoryById(
        id: Int,
        transactionId: String,
        transactionResponse: String,
        paymentStatus: Int,
        localDateTime: String,
        sessionId: String,
        isSync: Boolean
    )

    @Query("DELETE FROM order_transaction_history")
    suspend fun clearOrderTransactionHistory()
}