package com.slatex.pos.data.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.google.gson.Gson
import com.slatex.pos.core.notification.NotificationHelper
import com.slatex.pos.core.utils.Constants.ACTION_BRANCH_ORDER_TYPE
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CASHDROP
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CASHIN
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CASHOUT
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_CLOSED
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_OPEN
import com.slatex.pos.core.utils.Constants.ACTION_DEFAUIL_ORDER
import com.slatex.pos.core.utils.Constants.ACTION_FULL_ORDER
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_COMLIMENTARY
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_SEAT
import com.slatex.pos.core.utils.Constants.ACTION_ITEM_VOID
import com.slatex.pos.core.utils.Constants.ACTION_NOTES
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_COMLIMENTARY
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_INVOICE
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_MODE
import com.slatex.pos.core.utils.Constants.ACTION_ORDER_VOID
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_BRECKIN
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_BRECKOUT
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_CHECKIN
import com.slatex.pos.core.utils.Constants.ACTION_TIMECARD_CHECKOUT
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CashDrawerDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.repositories.OrderCommonRepo
import com.slatex.pos.data.tcp_udp.TcpManager
import com.slatex.pos.domain.data.nsd.MessageType
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.OrderMode
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.UpdateOrderEvent
import com.slatex.pos.domain.event_bus.models.UpdateTimeCardEvent
import com.slatex.pos.domain.order.models.AllOrderData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject
import javax.inject.Inject

@AndroidEntryPoint
class LocalSocketProcessingService : Service() {

    companion object {
        private val TAG = LocalSocketProcessingService::class.java.simpleName
    }

    @Inject
    lateinit var myPrefs: MyPrefs

    @Inject
    lateinit var notificationHelper: NotificationHelper

    @Inject
    lateinit var tcpManager: TcpManager

    @Inject
    lateinit var orderActionSyncHistoryDao: OrderActionSyncHistoryDao

    @Inject
    lateinit var orderItemsDao: OrderItemsDao

    @Inject
    lateinit var orderDetailsDao: OrderDetailsDao

    @Inject
    lateinit var orderCommonRepo: OrderCommonRepo

    @Inject
    lateinit var cashDrawerDao: CashDrawerDao

    @Inject
    lateinit var checkInCheckOutDao: CheckInCheckOutDao

    @Inject
    lateinit var breakInBreakOutDao: BreakInBreakOutDao

    @Inject
    lateinit var orderModeDao: OrderModeDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var gson = Gson()
    private var processingEventMutex = Mutex()

    private var processingMutex = Mutex()
    private val terminalId by lazy { myPrefs[MyPrefs.TERMINAL_ID, 0] }


    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Logger.i("$TAG :: onStartCommand")

        return START_STICKY
    }

    override fun onCreate() {
        super.onCreate()
        val notification = notificationHelper.createNotification(
            this,
            "POS Service Running...",
            "Managing background tasks"
        )
        startForeground(1, notification)
        startLocalEventProcessingCoroutine()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startLocalEventProcessingCoroutine() {
        serviceScope.launch {
            while (isActive) {
                processingEventMutex.withLock {
                    if (tcpManager.isServer != null) {
                        if (tcpManager.isServer == true && tcpManager.getClients().isEmpty()) {
//                            Logger.i("Is Sever == true && client size is ${tcpManager.getClients().size}")
                            delay(2000L)
                            return@withLock
                        }
                        startProcessingLocalEvents()
                        System.gc()
                        delay(2000L)
                    }
                }
            }
        }
    }
    private suspend fun startProcessingLocalEvents() = processingMutex.withLock {
        val orderToProcess = orderActionSyncHistoryDao.getSingleOrderByAscending()
        orderToProcess?.let { actionEvent ->
            val eventString = gson.toJson(actionEvent)
            Logger.i("Event to process : session :${actionEvent.sessionId} && ${tcpManager.isServer == null}")
            if (tcpManager.isServer != null) {
                if (terminalId == actionEvent.terminalId) {
                    Logger.i("Sending Event :: $eventString")
                    tcpManager.sendEvent(eventString, MessageType.LOCAL_EVENT)
                        .let { isSendSuccessfully ->
                            if (isSendSuccessfully) {
                                Logger.i("Is send successfully :$isSendSuccessfully session : ${actionEvent.sessionId}")
                                orderActionSyncHistoryDao.updateEventStatusProcessed(
                                    actionEvent.sessionId,
                                    actionEvent.timestamp
                                )
                                return@withLock
                            } else {

                            }
                        }
                } else {
                    orderActionSyncHistoryDao.updateEventStatusProcessed(
                        actionEvent.sessionId,
                        actionEvent.timestamp
                    )
                    val lastAction =
                        orderActionSyncHistoryDao.getSingleOrderLastAction(actionEvent.sessionId)
                    if (lastAction != null && lastAction.timestamp > actionEvent.timestamp) {
                        Logger.i("startProcessingLocalEvents :: lastActionTimeStamp : ${lastAction.timestamp} == actionTimeStamp : ${actionEvent.timestamp}")
                        return@let
                    }
                    Logger.i("actionEvent.mSyncType :: ${actionEvent.mSyncType}")
                    when (actionEvent.mSyncType) {
                        ACTION_NOTES -> {
                            orderItemsDao.updateNotes(
                                JSONObject(actionEvent.orderActionJson).getString("special_notes"),
                                JSONObject(actionEvent.orderActionJson).getString("local_generate_order_item_id"),
                                JSONObject(actionEvent.orderActionJson).getString("session_id")
                            )
                        }

                        ACTION_ITEM_VOID -> {
                            orderItemsDao.updateVoidItem(
                                JSONObject(actionEvent.orderActionJson).getString("local_generate_order_item_id"),
                                JSONObject(actionEvent.orderActionJson).getInt("is_void_item"),
                                JSONObject(actionEvent.orderActionJson).getString("delete_comment"),
                            )
                        }

                        ACTION_ORDER_VOID -> {
                            orderDetailsDao.updatePaymentStatusBySessionId(
                                JSONObject(actionEvent.orderActionJson).getInt("payment_status"),
                                JSONObject(actionEvent.orderActionJson).getString("session_id"),
                                JSONObject(actionEvent.orderActionJson).getString("order_notes"),
                            )
                        }

                        ACTION_ITEM_COMLIMENTARY -> {
                            orderItemsDao.updateComplementaryItem(
                                JSONObject(actionEvent.orderActionJson).getString("local_generate_order_item_id"),
                                JSONObject(actionEvent.orderActionJson).getInt("is_complementary")
                            )
                        }

                        ACTION_ORDER_COMLIMENTARY -> {
                            orderDetailsDao.updatePaymentStatusBySessionId(
                                JSONObject(actionEvent.orderActionJson).getInt("payment_status"),
                                JSONObject(actionEvent.orderActionJson).getString("session_id"),
                                "",
                            )
                        }

                        ACTION_ITEM_SEAT -> {
                            orderItemsDao.updateSeat(
                                JSONObject(actionEvent.orderActionJson).getString("guest"),
                                JSONObject(actionEvent.orderActionJson).getString("local_generate_order_item_id"),
                                JSONObject(actionEvent.orderActionJson).getString("session_id")
                            )
                        }

                        ACTION_DEFAUIL_ORDER -> {
                            myPrefs[MyPrefs.DEFAULT_ORDER_TYPE] = actionEvent.orderValue

                        }

                        ACTION_BRANCH_ORDER_TYPE -> {
                            myPrefs[MyPrefs.TEST_ORDER] = actionEvent.orderValue
                        }

                        ACTION_ORDER_INVOICE -> {
                            orderDetailsDao.updateTicketOrder(
                                actionEvent.orderValue,
                                actionEvent.sessionId
                            )
                        }

                        ACTION_FULL_ORDER -> {
                            Logger.i("full Order ::::: ${actionEvent.orderActionJson}")
                            val allOrderData =
                                Gson().fromJson(
                                    actionEvent.orderActionJson,
                                    AllOrderData::class.java
                                )
                            Logger.i("allOrderData ::::: $allOrderData")
                            serviceScope.launch(Dispatchers.IO) {
                                orderCommonRepo.dbInsertUpdate(allOrderData)
                                allOrderData.sessionId.takeIf { it.isNotEmpty() }?.let {
                                    EventBusCustom.post(
                                        tag = EventType.ORDER_UPDATED_EVENT,
                                        event = UpdateOrderEvent(
                                            sessionId = it,
                                            terminalId = (allOrderData.terminalId ?: 0).toString(),
                                            allOrderData = allOrderData
                                        )
                                    )
                                }
                            }
                        }

                        ACTION_CASHDRAWER_OPEN, ACTION_CASHDRAWER_CLOSED -> {
                            val cashDrawerJson =
                                JSONObject(actionEvent.orderActionJson).optString("cashdrawer_details")
                            val cashDrawerDetails =
                                Gson().fromJson(cashDrawerJson, CashDrawerDetails::class.java)
                            Logger.i("CashDrawerDetails -->:: ${actionEvent.orderActionJson}")
                            Logger.i("CashDrawerDetails :: $cashDrawerDetails")
                            //cashDrawerDao.insertCashDrawerEntry(cashDrawerDetails)
                        }

                        ACTION_CASHDRAWER_CASHIN, ACTION_CASHDRAWER_CASHOUT, ACTION_CASHDRAWER_CASHDROP -> {
                            val tempJson =
                                JSONObject(actionEvent.orderActionJson).optString("cashdrawer_history")
                            val cashDrawerHistory =
                                Gson().fromJson(tempJson, CashDrawerHistory::class.java)
                            // cashDrawerDao.insertCashInEntry(cashDrawerHistory)
                        }

                        ACTION_TIMECARD_CHECKIN, ACTION_TIMECARD_CHECKOUT -> {
                            val tempJson =
                                JSONObject(actionEvent.orderActionJson).optString("check_in_check_out")
                            val checkInCheckOut =
                                Gson().fromJson(tempJson, CheckInCheckOut::class.java)
                            checkInCheckOutDao.deleteCheckBySessionId(
                                employeeId = checkInCheckOut.employeeId,
                                clockInOutSessionId = checkInCheckOut.clockInOutSessionId
                            )
                            delay(300)
                            checkInCheckOutDao.insertCheckIn(checkInCheckOut)
                            checkInCheckOut?.let {
                                EventBusCustom.post(
                                    tag = EventType.TIME_CARD_SCREEN_UPDATE,
                                    event = UpdateTimeCardEvent(
                                        true,
                                        it.clockInOutSessionId,
                                        it.employeeId
                                    )
                                )
                            }
                        }

                        ACTION_TIMECARD_BRECKIN, ACTION_TIMECARD_BRECKOUT -> {
                            val tempJson =
                                JSONObject(actionEvent.orderActionJson).optString("employee_break_in_out")
                            val breakInBreakOut =
                                Gson().fromJson(tempJson, BreakInBreakOut::class.java)
                            breakInBreakOut.breakInOutSessionId?.let {
                                breakInBreakOutDao.deleteBreakBySessionId(it)
                                delay(300)
                            }
                            breakInBreakOutDao.insertBreakOut(breakInBreakOut)

                            breakInBreakOut?.let {
                                EventBusCustom.post(
                                    tag = EventType.TIME_CARD_SCREEN_UPDATE,
                                    event = UpdateTimeCardEvent(
                                        false,
                                        it.breakInOutSessionId,
                                        it.employeeId
                                    )
                                )
                            }

                        }

                        ACTION_ORDER_MODE -> {
                            val tempJson =
                                JSONObject(actionEvent.orderActionJson).optString("order_mode")
                            val newOrderMode =
                                Gson().fromJson(tempJson, OrderMode::class.java)
                            val existing =
                                orderModeDao.getDataCheckOrderMode(newOrderMode.mOrderModeId)
                            if (existing != null) {
                                orderModeDao.updateOrderModeLocal(
                                    newOrderMode.orderModeTitle ?: "",
                                    newOrderMode.description ?: "",
                                    newOrderMode.mOrderModeId ?: 0,
                                    newOrderMode.isActive ?: "0"
                                )
                            } else {
                                orderModeDao.insertOrderMode(newOrderMode)
                            }

                        }


                        else -> {}
                    }

                }
            } else {
                Logger.i("Not Connected")
            }

        }
    }

}