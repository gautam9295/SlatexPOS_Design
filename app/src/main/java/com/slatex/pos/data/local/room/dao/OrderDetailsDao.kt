package com.slatex.pos.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.slatex.pos.domain.dto.response.order.OrderDetailsItem
import kotlinx.coroutines.flow.Flow


@Dao
interface OrderDetailsDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderDetails(orderDetails: List<OrderDetailsItem>)

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSingleOrderDetail(item: OrderDetailsItem)


    @Query("SELECT * FROM order_details WHERE sessionId = :id")
    suspend fun getBySessionId(id: String): OrderDetailsItem?

    @Transaction
    @Query("SELECT * FROM order_details WHERE sessionId = :id LIMIT 1")
    fun getBySessionIdFlow(id: String): Flow<OrderDetailsItem>

    @Query("SELECT * FROM order_details ")
    suspend fun getAllOrder(): List<OrderDetailsItem>

    @Transaction
    @Query("SELECT * FROM order_details WHERE mOrderModeId = '2' AND isAcceptOrder = '0'")
    fun getPendingLaterOrdersFlow(): Flow<List<OrderDetailsItem>>

    @Query("SELECT EXISTS(SELECT * FROM order_details WHERE sessionId = :sessionId)")
    suspend fun isOrderExists(sessionId: String): Boolean

    @Query("SELECT * FROM order_details WHERE isLaterOrder == 1 GROUP BY sessionId")
    suspend fun getFutureOrders(): List<OrderDetailsItem>

    @Query("SELECT invoiceNo FROM order_details WHERE sessionId = :sessionId LIMIT 1")
    suspend fun getNewInvoiceNo(sessionId: String): String?

    @Query("SELECT tableId FROM order_details WHERE sessionId = :sessionId")
    fun getLocalOrderDetailsForTableID(sessionId: String): Int?

    @Query("SELECT * FROM order_details WHERE :orderType = '' OR ordertype = :orderType")
    fun orderLocalGetByOrderType(orderType: String): List<OrderDetailsItem>

    @Query("SELECT * FROM order_details WHERE mOrderModeId == 2 ORDER BY DATETIME(orderStartTime) DESC LIMIT 1")
    fun getLastWebSiteOrder(): OrderDetailsItem?

    @Query("SELECT * FROM order_details")
    fun getAllOrdersList(): Flow<List<OrderDetailsItem>>


    @Query("SELECT * FROM order_details WHERE orderType IN (:types)")
    fun getOrderFlowListByType(types: List<Int>): Flow<List<OrderDetailsItem>>

    @Query(
        """
    UPDATE order_details 
    SET isLaterOrder = 0 
    WHERE isLaterOrder = 1 
    AND orderCollectionDatetime IS NOT NULL 
    AND orderCollectionDatetime != '' 
    AND DATETIME(REPLACE(orderCollectionDatetime, ',', 'T')) <= DATETIME(:currentDateTime)
"""
    )
    fun updatePastLaterOrders(currentDateTime: String)


    @Query(
        """
    UPDATE order_details
    SET isLaterOrder = 0
    WHERE sessionId =:sessionId
    """
    )
    fun updateFutureOrderStatus(sessionId: String)


    // @Query("UPDATE order_details SET invoiceNo = :invoiceNo, ticketNo = :ticketNo WHERE sessionId = :sessionId")
    @Query("UPDATE order_details SET invoiceNo = :invoiceNo WHERE sessionId = :sessionId")
    fun updateTicketOrder(invoiceNo: String, sessionId: String): Int

    @Query("UPDATE order_details SET paymentStatus = :newPaymentStatus,orderNotes = :orderNote WHERE sessionId = :sessionId")
    fun updatePaymentStatusBySessionId(
        newPaymentStatus: Int,
        sessionId: String,
        orderNote: String
    ): Int

    @Query("UPDATE order_details SET paymentStatus = :newPaymentStatus,packagingChargesValue = 0.0,packagingTotalCharges = 0.00,deliveryChargesValue = 0.0,deliveryTotalCharges = 0.00,totalBill = subTotalBill WHERE sessionId = :sessionId")
    fun removecharge(
        newPaymentStatus: Int,
        sessionId: String,
    ): Int

    @Query("SELECT * FROM order_details WHERE (invoiceNo IS NULL OR invoiceNo = '') AND mOrderModeId != 2")
    suspend fun getOrdersWithoutInvoiceNo(): List<OrderDetailsItem>


    @Query("DELETE FROM order_details")
    suspend fun clearPaymentDetails()

    @Query("DELETE FROM order_details WHERE sessionId =:sessionId")
    suspend fun deleteOrderBySessionId(sessionId: String)

    @Query("UPDATE order_details SET deliveryChargesAmountOrPercent = :deliveryChargesAmountOrPercent,deliveryChargesValue=:deliveryChargesValue,deliveryTotalCharges=:deliveryTotalCharges WHERE sessionId = :sessionId")
    suspend fun updateDelivery(
        sessionId: String,
        deliveryChargesAmountOrPercent: String,
        deliveryChargesValue: Double,
        deliveryTotalCharges: Double,
    )

    @Query("UPDATE order_details SET packagingChargesAmountOrPercent = :packagingChargesAmountOrPercent,packagingChargesValue=:packagingChargesValue,packagingTotalCharges=:packagingTotalCharges WHERE sessionId = :sessionId")
    suspend fun updatePackaging(
        sessionId: String,
        packagingChargesAmountOrPercent: String,
        packagingChargesValue: Double,
        packagingTotalCharges: Double,
    )


    @Query("UPDATE order_details SET totalBill = :totalBill,roundOfBillAmount = :totalBill,totalDiscount = :totalDiscount WHERE sessionId = :sessionId")
    suspend fun updateTotalBill(sessionId: String, totalBill: Double, totalDiscount: Double)

    @Query("UPDATE order_details SET invoicePrintCount = :invoicePrintCount WHERE sessionId = :sessionId")
    suspend fun updateInvoiceCount(sessionId: String, invoicePrintCount: Int)



    @Transaction
    @Query("SELECT * FROM order_details WHERE sessionId = :sessionId OR :sessionId = ''")
    suspend fun getOrderDetailsDetails(sessionId: String): List<OrderDetailsItem>

    @Query("SELECT * FROM order_details WHERE paymentStatus IN (3,4,5,6) AND isLaterOrder = 0 AND orderDateTime < :timeString AND (morderModeId != 2 OR (morderModeId = 2 AND isAcceptOrder = 1))")
    suspend fun getOrdersBefore(timeString: String): List<OrderDetailsItem>?

    @Query("SELECT invoicePrintCount FROM order_details WHERE sessionId = :sessionId LIMIT 1")
    fun getInvoicePrintCounts(sessionId: String): Int?
}