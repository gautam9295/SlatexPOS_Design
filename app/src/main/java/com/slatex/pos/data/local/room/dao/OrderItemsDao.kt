package com.slatex.pos.data.local.room.dao

import android.util.Log
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.slatex.pos.domain.dto.response.order.OrderItemsItem

@Dao
interface OrderItemsDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItem(paymentItem: List<OrderItemsItem>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSingleOrderItemDetail(item: OrderItemsItem)
    @Transaction
    @Update
    fun updateOrderItemDetails(item: OrderItemsItem)

    /*@Query("SELECT * FROM order_item WHERE orderId = orderID")
    suspend fun getOrderItem(orderID:Int): List<OrderItemsItem>*/
    @Transaction
    @Query("SELECT * FROM order_item WHERE localGenerateOrderItemId = :id AND sessionId = :sessionId ")
    suspend fun getById(id: String, sessionId: String): OrderItemsItem?

    @Transaction
    @Query("SELECT * FROM order_item WHERE sessionId = :sessionId ")
    suspend fun getItemData(sessionId: String): List<OrderItemsItem>

    @Transaction
    @Query("DELETE FROM order_item")
    suspend fun clearOrderItem()

    @Transaction
    @Query("DELETE FROM order_item WHERE sessionId = :sessionId")
    suspend fun clearOrderItem(sessionId: String)

    @Transaction
    @Query("DELETE FROM order_item WHERE sessionId = :sessionId AND orderItemId = :orderId")
    suspend fun deleteOrderItem(sessionId: String, orderId: Int)

    @Transaction
    @Query("UPDATE order_item  SET orderDiscount = :discount  WHERE sessionId = :sessionId AND localGenerateOrderItemId = :orderId")
    suspend fun updateItemDiscount(sessionId: String, orderId: String, discount: Double)

    @Transaction
    @Query("UPDATE order_item SET kotPrintCount = :kotPrintCount WHERE localGenerateOrderItemId = :orderItemRoomId OR kotNumberId = :kotNumberId")
    suspend fun updateKotDetails(orderItemRoomId: String, kotPrintCount: Int, kotNumberId: String)

    @Transaction
    @Query("UPDATE order_item SET kotNumberId = :kotNumberId WHERE localGenerateOrderItemId = :orderItemRoomId")
    suspend fun updateKotDetails(orderItemRoomId: String, kotNumberId: String)

    @Transaction
    @Query("UPDATE order_item SET isVoidItem = :isVoid,deleteComment = :reason WHERE localGenerateOrderItemId = :orderItemRoomId")
    suspend fun updateVoidItem(orderItemRoomId: String, isVoid: Int, reason: String)

    @Transaction
    @Query("UPDATE order_item SET isComplementary = :isComplementary,totalItemPrice = 0.00 ,price = 0.00 WHERE localGenerateOrderItemId = :orderItemRoomId")
    suspend fun updateComplementaryItem(orderItemRoomId: String, isComplementary: Int)

    @Transaction
    @Query("UPDATE order_item SET specialNotes  = :notes WHERE localGenerateOrderItemId = :orderItemRoomId AND sessionId = :sessionId")
    suspend fun updateNotes(notes: String, orderItemRoomId: String, sessionId: String)

    @Transaction
    @Query("UPDATE order_item SET guest  = :guest WHERE localGenerateOrderItemId = :orderItemRoomId AND sessionId = :sessionId")
    suspend fun updateSeat(guest: String, orderItemRoomId: String, sessionId: String)

    @Transaction
    suspend fun upsertItem(orderItemsItem: OrderItemsItem) {

        val existingItem =
            getById(orderItemsItem.localGenerateOrderItemId!!, orderItemsItem.sessionId!!)
        try {
            if (existingItem != null) {
//                Log.d("OrderItemsDao", "Updating existing item: $orderItemsItem")
//                orderItemsItem.orderItemRoomId = existingItem.orderItemRoomId
                orderItemsItem.kotNumberId = existingItem.kotNumberId
                orderItemsItem.kotPrintCount = existingItem.kotPrintCount
                updateOrderItemDetails(orderItemsItem)
            } else {
//                Log.d("OrderItemsDao", "Inserting new item: $orderItemsItem")
                insertSingleOrderItemDetail(orderItemsItem)
            }
        } catch (e: Exception) {
            Log.e("OrderItemsDao", "Error upserting item: ${e.message}")
            // Handle the error appropriately, e.g., display an error message to the user
        }

    }

    @Query("SELECT kotPrintCount FROM order_item WHERE sessionId = :sessionId LIMIT 1")
    fun getPrintCounts(sessionId: String): Int?


}