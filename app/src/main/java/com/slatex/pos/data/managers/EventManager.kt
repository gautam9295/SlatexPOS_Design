package com.slatex.pos.data.managers

import com.google.gson.Gson
import com.slatex.pos.BuildConfig
import com.slatex.pos.core.utils.Constants.ACTION_CASHDRAWER_OPEN
import com.slatex.pos.core.utils.Constants.ACTION_FULL_ORDER
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.DateUtil.getCurrentDateTimeUtc
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestamp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateOfflineOrderId
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.OfflineOrderStoreDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.local.room.dao.OrderTransactionHistoryDao
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetails
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.local_sync.EventDataParsingModel
import com.slatex.pos.domain.model.ActionEventGenerator
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import com.slatex.pos.domain.order.models.AllOrderData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventManager @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
    private val offlineOrderStoreDao: OfflineOrderStoreDao,
    private val orderTransactionHistoryDao: OrderTransactionHistoryDao,
    private val gson: Gson // inject Gson via DI
) {

    /**
     * Must be called from a coroutine.
     * Always executes on background thread (IO).
     */
    suspend fun buildOrderEvent(allOrderData: AllOrderData) = withContext(Dispatchers.IO) {
        normalizePrintCounts(allOrderData)

        val jsonString = gson.toJson(allOrderData)
        val timeStamp = getCurrentTimestamp()

        Logger.i("Event JsonString ==> $jsonString")

        insertOrderActionEvent(allOrderData, jsonString, timeStamp)
        insertCommonOfflineEventToSendMainServer(
            sessionId = allOrderData.sessionId,
            jsonString = jsonString,
            timeStamp = timeStamp,
            eventType = UploadEventType.ORDER
        )
    }

    // ------------------ Helpers ------------------

    private fun normalizePrintCounts(order: AllOrderData) {
        if ((order.invoicePrintCount ?: 0) <= 0) {
            order.invoicePrintCount = 1
        }

        if (order.orderItems.all { it.kotPrintCount <= 0 }) {
            order.orderItems.forEach { it.kotPrintCount = 1 }
        }
    }

    private fun insertOrderActionEvent(
        order: AllOrderData,
        jsonString: String,
        timeStamp: Long
    ) {
        val event = EventDataParsingModel(
            sessionId = order.sessionId,
            actionType = ACTION_FULL_ORDER,
            fullOrderGson = jsonString,
            timeStamp = timeStamp
        )

        val actionModel = ActionEventGenerator.createEvent(event)
        orderActionSyncHistoryDao.insertOrderAction(actionModel)

        Logger.i("orderActionSyncModel ==> ${gson.toJson(actionModel)}")
    }

    fun buildCashDrawerEvent(
        cashDrawerDetail: List<CashDrawerDetails>,
        cashDrawerHistoryList: List<CashDrawerHistory>,
    ) {
        val event = EventDataParsingModel(
            sessionId = cashDrawerDetail.last().cashDrawerSessionId,
            actionType = ACTION_CASHDRAWER_OPEN,
            cashDrawerDetails = cashDrawerDetail.last(),
            mOfflineSyncTypeId = 3
        )

        val actionModel = ActionEventGenerator.createEvent(event)
        orderActionSyncHistoryDao.insertOrderAction(actionModel)
        Logger.i("orderActionSyncModel ==> ${gson.toJson(actionModel)}")

        val data = convertToCashDrawerJson(cashDrawerDetail, cashDrawerHistoryList)

        insertCommonOfflineEventToSendMainServer(
            sessionId = cashDrawerDetail.last().cashDrawerSessionId,
            jsonString = data,
            timeStamp = getCurrentTimestamp(),
            eventType = UploadEventType.CASH_DRAWER
        )
    }

    fun convertToCashDrawerJson(
        cashDrawerDetail: List<CashDrawerDetails>, cashDrawerHistoryList: List<CashDrawerHistory>
    ): String {
        val cashDrawerDetailsList = cashDrawerDetail.map { it.copyForJson() }

        val cashDrawerHistoryData = cashDrawerHistoryList.map {
            CashDrawerHistory(
                localOrderCashDrawerHistoryId = it.localOrderCashDrawerHistoryId,
                branchCashDrawerId = it.branchCashDrawerId,
                cashDrawerSessionId = it.cashDrawerSessionId,
                terminalId = it.terminalId,
                employeeId = it.employeeId,
                isCreditAmount = it.isCreditAmount,
                amount = it.amount,
                typeOfPayment = it.typeOfPayment,
                paymentDescription = it.paymentDescription,
                localDateTime = it.localDateTime
            )
        }

        val finalData = mapOf(
            "cashdrawer_details" to cashDrawerDetailsList,
            "cashdrawer_history" to cashDrawerHistoryData
        )

        return gson.toJson(finalData)
    }

    private fun insertCommonOfflineEventToSendMainServer(
        sessionId: String,
        jsonString: String,
        timeStamp: Long,
        eventType: UploadEventType
    ) {
        val offlineOrder = OfflineOrderStore(
            branchTerminalId = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0],
            branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
            orderOfflineJson = jsonString,
            localGenerateOrderOfflineSyncHistoryId = generateOfflineOrderId(),
            restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
            employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
            sessionId = sessionId,
            localSyncDateTime = getCurrentDateTimeUtc(),
            localSyncTimestamp = timeStamp.toString(),
            mOfflineSyncTypeId = eventType.id,
            appVersion = BuildConfig.VERSION_CODE.toString(),
            lastTicketNo = myPrefs[MyPrefs.LAST_TICKET_NO, ""],
            lastKotNumberId = myPrefs[MyPrefs.LAST_KOT_NO, ""],
            isSync = false
        )

        offlineOrderStoreDao.insertOfflineOrderStore(offlineOrder)
    }


    suspend fun storeOnlineTransactionOfflineTable(sessionId: String) {
        val unsyncedList = orderTransactionHistoryDao.getUnsyncedTransactionHistory(sessionId)
        unsyncedList.forEach { orderTransaction ->
            val offlineStore = OfflineOrderStore(
                branchTerminalId = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0],
                branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
                terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
                orderOfflineJson = Gson().toJson(orderTransaction),
                localGenerateOrderOfflineSyncHistoryId = generateOfflineOrderId(),
                restaurantId = orderTransaction.restaurantId,
                employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
                sessionId = orderTransaction.sessionId.orEmpty(),
                localSyncDateTime = DateUtil.getCurrentDateTimeUtc(),
                localSyncTimestamp = getCurrentTimestamp().toString(),
                mOfflineSyncTypeId = 4,
                appVersion = BuildConfig.VERSION_CODE.toString(),
                lastTicketNo = myPrefs[MyPrefs.LAST_TICKET_NO, ""],
                lastKotNumberId = myPrefs[MyPrefs.LAST_KOT_NO, ""],
                isSync = false
            )
            offlineOrderStoreDao.insertOfflineOrderStore(offlineStore)
            orderTransactionHistoryDao.updateSyncStatusBySessionId(
                orderTransaction.localGeneratedTransactionHistoryId,
                true
            )
        }
    }
}

fun CashDrawerDetails.copyForJson(): CashDrawerDetails {
    return CashDrawerDetails(
        branchCashDrawerId = branchCashDrawerId,
        cashDrawerSessionId = cashDrawerSessionId,
        terminalId = terminalId,
        employeeId = employeeId,
        isOpen = isOpen,
        openingBalance = openingBalance,
        closingBalance = closingBalance,
        countClosingBalance = countClosingBalance,
        differentBalance = differentBalance,
        notes = notes,
        localDateTime = localDateTime,
        branchId = branchId,
        restaurantId = restaurantId,
        dateTime = dateTime
    )
}

enum class UploadEventType(val id: Int) {
    ORDER(1),
    TIME_CARD(2),
    CASH_DRAWER(3),
    TRANSACTION_HISTORY(4);

    companion object {
        fun fromId(id: Int): UploadEventType =
            UploadEventType.entries.firstOrNull { it.id == id } ?: ORDER
    }
}

