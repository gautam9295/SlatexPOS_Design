package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.slatex.pos.domain.dto.response.order.OrderTaxesItem


@Dao
interface OrderTaxesDao {
    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderPaymentTax(paymentPaymentTaxes: List<OrderTaxesItem>)

    @Transaction
    @Update
    suspend fun updateOrderTax(orderTax: OrderTaxesItem)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrderTaxesDetails(item: OrderTaxesItem)

    @Transaction
    @Query(" UPDATE order_taxes SET taxAmount = :taxAmount, taxName = :taxName, orderDateTime = :orderDateTime, taxPercentage = :taxPercentage,orderTaxesId = :orderTaxesId,isTaxCalculate=:taxenable, dependentAmt=:dependentAmt ,branchTaxRefId = :branchRefId WHERE groupTaxId = :mTaxesId AND itemId = :itemId AND localGenerateOrderItemId = :localGenerateOrderItemId AND sessionId = :sessionId")
    suspend fun updateOrderTaxesDetails(
        taxAmount: Double,
        taxName: String,
        orderDateTime: String,
        taxPercentage: Double,
        orderTaxesId: Int,
        itemId: Int,
        mTaxesId: String,
        localGenerateOrderItemId: Int,
        sessionId: String,
        taxenable: Boolean,
        dependentAmt: Double,
        branchRefId: Int,
    )

    @Transaction
    @Query("UPDATE order_taxes SET isTaxCalculate = :isTaxCalculation WHERE sessionId = :sessionId AND itemId = :itemId")
    suspend fun updateOrderTaxCalculation(isTaxCalculation: Int, sessionId: String, itemId: Int)

    @Transaction
    @Query("SELECT * FROM order_taxes WHERE sessionId = :sessionId")
    suspend fun getOrderPaymentTax(sessionId: String): List<OrderTaxesItem>

    @Transaction
    @Query("UPDATE order_taxes SET isTaxCalculate = 0 WHERE sessionId = :sessionId")
    suspend fun getOrderTaxOff(sessionId: String): Int

    @Transaction
    @Query("DELETE FROM order_taxes")
    suspend fun clearPaymentTax()

    @Transaction
    @Query("DELETE FROM order_taxes WHERE sessionId = :sessionId")
    fun deleteOrderTax(sessionId: String)

    @Transaction
    @Query("DELETE FROM order_taxes WHERE sessionId = :sessionId AND mTaxesId =:taxId")
    fun deleteSingleTax(sessionId: String, taxId: Int)

    @Transaction
    @Query("DELETE FROM order_taxes WHERE sessionId = :sessionId  AND localGenerateOrderItemId=:itemid")
    fun deleteSingleGratuity(sessionId: String, itemid: String)

    @Transaction
    @Query("DELETE FROM order_taxes WHERE sessionId = :sessionId AND taxName = 'Gratuity'")
    fun deleteGratuityBySessionId(sessionId: String)

    @Transaction
    @Query(
        """
    DELETE FROM order_taxes
    WHERE rowid NOT IN (
        SELECT MAX(rowid)
        FROM order_taxes
        WHERE taxName = 'Gratuity'
          AND sessionId = :sessionId
          AND localGenerateOrderItemId = :localGenerateOrderItemId
    )
    AND taxName = 'Gratuity'
    AND sessionId = :sessionId
    AND localGenerateOrderItemId = :localGenerateOrderItemId
"""
    )
    suspend fun deleteDuplicateGratuityForItem(
        localGenerateOrderItemId: String,
        sessionId: String,
    )

    @Transaction
    @Query("UPDATE order_taxes SET isTaxCalculate = 0 WHERE sessionId = :sessionId  AND taxName = 'Gratuity'")
    fun updateGratuityTaxToZero(sessionId: String)

    @Transaction
    @Query(" SELECT COUNT(*)  FROM order_taxes WHERE groupTaxId = :mTaxesId AND localGenerateOrderItemId = :localGenerateOrderItemId AND sessionId = :sessionId ")
    suspend fun isRecordExists(
        mTaxesId: String,
        localGenerateOrderItemId: String,
        sessionId: String,
    ): Int

    @Transaction
    @Query(" SELECT * FROM order_taxes WHERE groupTaxId = :mTaxesId AND localGenerateOrderItemId = :localGenerateOrderItemId AND sessionId = :sessionId ")
    suspend fun getRecord(
        mTaxesId: String,
        localGenerateOrderItemId: String,
        sessionId: String,
    ): OrderTaxesItem?

}