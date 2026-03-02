package com.slatex.pos.data.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.slatex.pos.core.notification.NotificationHelper
import com.slatex.pos.core.utils.DateUtil.getDateBeforeHours
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.room.dao.OfflineOrderStoreDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderDiscountDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.OrderItemsStepDao
import com.slatex.pos.data.local.room.dao.OrderTaxesDao
import com.slatex.pos.data.local.room.dao.SplitOptionPaymentDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DeleteOrdersService : Service() {

    @Inject
    lateinit var notificationHelper: NotificationHelper
    @Inject
    lateinit var orderDetailsDao: OrderDetailsDao
    @Inject
    lateinit var orderItemsDao: OrderItemsDao
    @Inject
    lateinit var orderItemsStepDao: OrderItemsStepDao
    @Inject
    lateinit var orderTaxesDao: OrderTaxesDao
    @Inject
    lateinit var orderDiscountDao: OrderDiscountDao
    @Inject
    lateinit var splitOptionPaymentDao: SplitOptionPaymentDao
    @Inject
    lateinit var offlineOrderStoreDao: OfflineOrderStoreDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        serviceScope.launch {
            deleteOldOrders()
            stopSelf()
        }
        return START_NOT_STICKY
    }
    override fun onCreate() {
        super.onCreate()
        val notification = notificationHelper.createNotification(
            this,
            "POS Service Running...",
            "Managing background tasks"
        )
        startForeground(1, notification)
    }

    private suspend fun deleteOldOrders() {
        try {
            val HOURS_TO_CLEAR_RECORDS = 48L
            val timeStampOfHoursAgo = getDateBeforeHours(HOURS_TO_CLEAR_RECORDS)
            Logger.d("DeleteOrdersService", "Deleting orders before: $timeStampOfHoursAgo")

            orderDetailsDao.getOrdersBefore(timeStampOfHoursAgo)?.forEach { userOrder ->
                userOrder.sessionId?.let { sessionId ->
                    Logger.d("DeleteOrdersService", "Deleting order: $sessionId")
                    orderDetailsDao.deleteOrderBySessionId(sessionId)
                    orderItemsDao.clearOrderItem(sessionId)
                    orderItemsStepDao.clearOrderItemStep(sessionId)
                    orderTaxesDao.deleteOrderTax(sessionId)
                    orderDiscountDao.deleteOrderDiscount(sessionId)
                    splitOptionPaymentDao.deleteSplitOptionPayment(sessionId)
                    offlineOrderStoreDao.deleteOfflineData(sessionId)
                }
            }
        } catch (e: Exception) {
            Logger.e(tag ="DeleteOrdersService", msg ="Error deleting old orders: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}


