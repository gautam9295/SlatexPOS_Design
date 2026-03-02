package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.coroutines.flow.Flow

@Dao
interface AllOrderDataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOrderData(allOrderData: AllOrderData)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOrderDataList(allOrderData: List<AllOrderData>)

    @Query("SELECT * FROM AllOrderData WHERE orderType =:type")
    fun getAllOrderDataByOrderType(type: Int): List<AllOrderData>

    @Query("SELECT * FROM AllOrderData WHERE sessionId = :sessionId")
    fun getAllOrderDataBySessionId(sessionId: String): AllOrderData?

    @Query("SELECT * FROM AllOrderData WHERE orderType IN (:types)")
    fun getOrderFlowListByType(types: List<Int>): Flow<List<AllOrderData>>

    @Query("UPDATE AllOrderData SET invoiceNo = :invoiceNo WHERE sessionId = :sessionId")
    fun updateInvoiceNumber(invoiceNo: String, sessionId: String) : Int

    @Query("SELECT * FROM AllOrderData WHERE (invoiceNo IS NULL OR invoiceNo = '') AND mOrderModeId != 2")
    suspend fun getOrdersWithoutInvoiceNo(): List<AllOrderData>

    @Query("SELECT invoicePrintCount FROM AllOrderData WHERE sessionId = :sessionId LIMIT 1")
    fun getInvoicePrintCounts(sessionId: String): Int?

    @Transaction
    @Query("UPDATE AllOrderData SET invoicePrintCount = :invoicePrintCount WHERE sessionId = :sessionId")
    suspend fun updateInvoiceCount(sessionId: String, invoicePrintCount: Int)



    @Query("SELECT * FROM AllOrderData WHERE isLaterOrder == 1 GROUP BY sessionId")
    suspend fun getFutureOrders(): List<AllOrderData>

    @Query(
        """
    UPDATE AllOrderData
    SET isLaterOrder = 0
    WHERE sessionId =:sessionId
    """
    )
    fun updateFutureOrderStatus(sessionId: String)

    @Transaction
    @Query("SELECT * FROM AllOrderData WHERE mOrderModeId = '2' AND isAcceptOrder = '0'")
    fun getPendingLaterOrdersFlow(): Flow<List<AllOrderData>>

    @Query(
        """
    SELECT DISTINCT o.*
    FROM AllOrderData o
    WHERE orderPaymentDetails LIKE '%' || :cashDrawerSessionId || '%'
"""
    )
    fun getAllOrderDataByCashDrawerSessionId(cashDrawerSessionId: String): Flow<List<AllOrderData>>

    @Transaction
    @Update
    fun updateAllOrderData(item: AllOrderData)


    @Query("UPDATE AllOrderData SET orderPaymentDetails = :list WHERE sessionId = :sessionId")
    fun updatePaymentDetailList(sessionId: String, list: List<OrderPaymentDetailsItem>)

    @Query("DELETE FROM AllOrderData") // Change the table name accordingly
    suspend fun clearTable()
}