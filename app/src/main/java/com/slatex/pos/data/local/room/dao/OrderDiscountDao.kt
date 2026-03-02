package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.slatex.pos.domain.dto.response.order.OrderDiscountItem


@Dao
interface OrderDiscountDao {
    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderDiscount(paymentDiscountItem: List<OrderDiscountItem>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertsingleDiscount(item: OrderDiscountItem)

    @Transaction
    @Update
    fun updateDiscount(item: OrderDiscountItem)

    @Transaction
    @Query("DELETE FROM order_discount WHERE sessionId = :sessionId")
    fun deleteOrderDiscount(sessionId: String)

    @Transaction
    @Query("SELECT * FROM order_discount WHERE sessionId = :sessionId")
    suspend fun getOrderDiscount(sessionId: String): List<OrderDiscountItem>

    @Transaction
    @Query("DELETE FROM order_discount")
    suspend fun clearOrderDiscount()
}