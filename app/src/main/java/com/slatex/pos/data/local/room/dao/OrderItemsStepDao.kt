package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.order.OrderItemsStepItem

@Dao
interface OrderItemsStepDao {
    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItemStep(paymentItemStep: List<OrderItemsStepItem>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrderItemStepDetails(item: OrderItemsStepItem)

    @Transaction
    @Query("SELECT * FROM order_step_item WHERE sessionId = :sessionId")
    suspend fun getOrderItemStep(sessionId: String): List<OrderItemsStepItem>

    @Transaction
    @Query("DELETE FROM order_step_item")
    suspend fun clearOrderItemStep()

    @Transaction
    @Query("DELETE FROM order_step_item WHERE sessionId=:sessionId")
    suspend fun clearOrderItemStep(sessionId: String)

    @Transaction
    @Query("DELETE FROM order_step_item WHERE sessionId=:sessionId AND orderStepItemRoomId=:orderId")
    suspend fun deleteOrderItemStep(sessionId: String, orderId: Int)
}