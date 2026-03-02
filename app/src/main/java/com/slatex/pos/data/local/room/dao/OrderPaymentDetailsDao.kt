package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem


@Dao
interface OrderPaymentDetailsDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentDetail(paymentPaymentDetails: List<OrderPaymentDetailsItem>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrderPaymentDetails(item: OrderPaymentDetailsItem)

    @Transaction
    @Query("SELECT * FROM order_payment_details WHERE sessionId = :sessionId")
    suspend fun getOrderPayment(sessionId: String): List<OrderPaymentDetailsItem>

    @Transaction
    @Query("SELECT * FROM order_payment_details ")
    suspend fun getOrderPaymentAll(): List<OrderPaymentDetailsItem>

    @Transaction
    @Query("DELETE FROM order_payment_details WHERE sessionId = :sessionId")
    fun deleteOrderPayment(sessionId: String)

    @Transaction
    @Query("SELECT * FROM order_payment_details WHERE transactionSession = :transactionSession AND transactionType = '0'")
    suspend fun getPaymentTransaction(transactionSession: String): OrderPaymentDetailsItem

    @Transaction
    @Query(
        """
    UPDATE order_payment_details 
    SET refundedAmount = :finalTotal, 
        refundedTips = :finalTips 
    WHERE orderPaymentRoomId = :orderPaymentId"""
    )
    suspend fun updateRefundValue(orderPaymentId: Int, finalTotal: Double, finalTips: Double)

    @Transaction
    @Query(
        """
    UPDATE order_payment_details 
    SET deletedAmount = :finalTotal, 
        deletedTips = :finalTips 
    WHERE orderPaymentRoomId = :orderPaymentId"""
    )
    suspend fun updateDeletedValue(orderPaymentId: Int, finalTotal: Double, finalTips: Double)

    @Transaction
    @Query("DELETE FROM order_payment_details")
    suspend fun clearOrderItemStep()
}