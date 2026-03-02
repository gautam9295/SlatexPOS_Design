package com.slatex.pos.data.repositories.service

import com.google.gson.Gson
import com.slatex.pos.BuildConfig
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Constants.ACTION_FULL_ORDER
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.Util
import com.slatex.pos.core.utils.Util.isOnline
import com.slatex.pos.core.utils.extensions.toIntNumber
import com.slatex.pos.core.utils.extensions.toLongNumber
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.OfflineOrderStoreDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.managers.UploadEventType
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.OrderCommonRepo
import com.slatex.pos.data.repositories.PrintingRepo
import com.slatex.pos.data.repositories.SyncDataRepo
import com.slatex.pos.di.DatabaseModule_OrderActionSyncHistoryDaoFactory.orderActionSyncHistoryDao
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.event.DataEventResponse
import com.slatex.pos.domain.dto.response.local_sync.EventDataParsingModel
import com.slatex.pos.domain.dto.response.local_sync.LocalActionSyncRepo
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.InvoiceSetting
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.UpdateOrderEvent
import com.slatex.pos.domain.model.ActionEventGenerator
import com.slatex.pos.domain.model.SocketSyncEvent
import com.slatex.pos.domain.model.offline_event.CheckAndBreakJson
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import com.slatex.pos.domain.order.models.AllOrderData
import io.socket.client.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketRepository @Inject constructor(
    private val api: ApiService,
    private val socket: Socket,
    private val orderCommonRepo: OrderCommonRepo,
    private val printerDetailDao: PrinterDetailDao,
    private val printingRepo: PrintingRepo,
    private val syncDataRepo: SyncDataRepo,
    private val localActionSyncRepo: LocalActionSyncRepo,
    private val branchDetailDao: BranchDetailDao,
//    private val orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
    private val offlineOrderStoreDao: OfflineOrderStoreDao,
    private val checkInCheckOutDao: CheckInCheckOutDao,
    private val breakInBreakOutDao: BreakInBreakOutDao
) {

    private val myPrefs = MyPrefs()

    // -------------------- ORDER --------------------

    suspend fun insertOrder(
        jsonObject: JSONObject,
        branchDetail: BranchDetail?,
        kotPrinterList: List<PrinterDetail>,
        invoicePrinterList: List<PrinterDetail>
    ) = withContext(Dispatchers.IO) {

        val gson = Gson()
        val allOrderData =
            gson.fromJson(jsonObject.toString(), AllOrderData::class.java)
                ?: return@withContext

        val isAutoAcceptOrderApplicable =
            myPrefs[MyPrefs.AUTO_ACCEPT_WEBSITE_ORDER, "0"]

        if (isAutoAcceptOrderApplicable == "1" && allOrderData.isAcceptOrder == "1") {

            val selectedTerminalId =
                myPrefs[MyPrefs.ONLINE_ORDER_PRINT_TERMINAL_ID, 0]
            val myTerminalId = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0]
            val kotSetting = myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)

            if (selectedTerminalId == myTerminalId) {

                // 🔥 CPU + Printer work
                withContext(Dispatchers.Default) {
                    if (kotSetting?.isFutureOrderKotType != "1") {
                        val printerList =
                            kotPrinterList.filter {
                                it.allowOrderType?.contains(
                                    allOrderData.orderType.toString()
                                ) == true
                            }
                        printingRepo.processPaymentKotPrint(
                            printerList,
                            allOrderData
                        )
                    }
                }

                val invoiceSetting =
                    myPrefs.getObject<InvoiceSetting>(MyPrefs.INVOICE_SETTING)

                if (invoiceSetting?.isAutoInvoicePrint == "1" && branchDetail != null) {
                    val printerList =
                        invoicePrinterList.filter {
                            it.allowOrderType?.contains(
                                allOrderData.orderType.toString()
                            ) == true
                        }

                    val orderTypeString =
                        Util.getOrderTypeBasedOnOrderMode(
                            allOrderData.orderType.toString()
                        )

                    printingRepo.printNormalInvoice(
                        printerList = printerList,
                        allOrderData = allOrderData,
                        branchDetail = branchDetail,
                        orderTypeString = orderTypeString
                    )
                }
            }
        }

        // DB
        orderCommonRepo.dbInsertUpdate(allOrderData)

        val jsonString = gson.toJson(allOrderData)

        val eventDataParsingModel = EventDataParsingModel(
            sessionId = allOrderData.sessionId,
            actionType = ACTION_FULL_ORDER,
            fullOrderGson = jsonString
        )

        val orderActionSyncModel =
            ActionEventGenerator.createEvent(eventDataParsingModel)
                .also { it.isSync = "1" }

        localActionSyncRepo.insertAction(orderActionSyncModel)
    }

    // -------------------- TERMINAL ASSIGN --------------------

    suspend fun newTerminalAssignForWebOrder(jsonObject: JSONObject) =
        withContext(Dispatchers.IO) {
            if (jsonObject.has("assign_terminal_id")) {
                val assignTerminalId = jsonObject.optInt("assign_terminal_id")
                myPrefs[MyPrefs.ONLINE_ORDER_PRINT_TERMINAL_ID] = assignTerminalId
            }
        }

    // -------------------- EVENT RECEIVE --------------------

    suspend fun newEventReceive(jsonObject: JSONObject) =
        withContext(Dispatchers.IO) {

            val gson = Gson()
            val orderJson =
                gson.fromJson(jsonObject.toString(), DataEventResponse::class.java)

            if (orderJson.orderOfflineSyncHistoryId.toLongNumber() > 0L) {
                Logger.i("LAST_EVENT_SERVER_ID ==> ${orderJson.orderOfflineSyncHistoryId}")
                myPrefs[MyPrefs.LAST_EVENT_SERVER_ID] = orderJson.orderOfflineSyncHistoryId
            }
            val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
            if (terminalId != orderJson.terminalId) {
                orderJson.localSyncTimestamp?.toLongOrNull()?.let { ts ->
                    val hasEventNewerThan =
                        offlineOrderStoreDao.hasDataNewerThan(
                            ts.toString(),
                            orderJson.sessionId.orEmpty()
                        )

                    if (!hasEventNewerThan) {
                        if (orderJson.mOfflineSyncTypeId == UploadEventType.TIME_CARD.id) {
                            val (checkInOut, breakInOutList) = convertGsonToCheckInAndBreak(
                                orderJson.orderOfflineJson.toString()
                            )
                            checkInCheckOutDao.deleteCheckBySessionId(checkInOut.clockInOutSessionId)
                            breakInBreakOutDao.deleteBreakByCheckInOutSessionId(checkInOut.clockInOutSessionId)
                            delay(300)
                            checkInCheckOutDao.insertCheckIn(checkInOut)
                            if (breakInOutList.isNotEmpty()) {
                                breakInBreakOutDao.insertBreakInOut(breakInOutList)
                            }
                        } else {
                            val allOrderData =
                                gson.fromJson(
                                    orderJson.orderOfflineJson.toString(),
                                    AllOrderData::class.java
                                )
                            EventBusCustom.post(
                                tag = EventType.ORDER_UPDATED_EVENT,
                                event = UpdateOrderEvent(
                                    sessionId = allOrderData.sessionId,
                                    terminalId = (allOrderData.terminalId ?: 0).toString(),
                                    allOrderData = allOrderData
                                )
                            )
                            orderCommonRepo.dbInsertUpdate(allOrderData)
                        }
                    }
                }
            }
        }

    // -------------------- PENDING ORDER --------------------
    suspend fun handPendingOrderEvents(jsonObject: JSONObject) = withContext(Dispatchers.IO) {
        val gson = Gson()
        val jsonArray = jsonObject.getJSONArray("all")
        val serverId = jsonObject.getLong("order_offline_sync_history_id")
        Logger.i("LAST_EVENT_SERVER_ID ==> $serverId")
        myPrefs[MyPrefs.LAST_EVENT_SERVER_ID] = serverId
        for (i in 0 until jsonArray.length()) {
            val orderObj = jsonArray.getJSONObject(i)

            val orderJson = gson.fromJson(orderObj.toString(), DataEventResponse::class.java)
            if (orderJson.mOfflineSyncTypeId == UploadEventType.TIME_CARD.id) {
                val (checkInOut, breakInOutList) = convertGsonToCheckInAndBreak(
                    orderJson.orderOfflineJson.toString()
                )
                checkInCheckOutDao.deleteCheckBySessionId(checkInOut.clockInOutSessionId)
                breakInBreakOutDao.deleteBreakByCheckInOutSessionId(checkInOut.clockInOutSessionId)
                delay(300)
                checkInCheckOutDao.insertCheckIn(checkInOut)
                if (breakInOutList.isNotEmpty()) {
                    breakInBreakOutDao.insertBreakInOut(breakInOutList)
                }
            } else {
                val allOrderData =
                    gson.fromJson(
                        orderJson.orderOfflineJson.toString(),
                        AllOrderData::class.java
                    )
                EventBusCustom.post(
                    tag = EventType.ORDER_UPDATED_EVENT,
                    event = UpdateOrderEvent(
                        sessionId = allOrderData.sessionId,
                        terminalId = (allOrderData.terminalId ?: 0).toString(),
                        allOrderData = allOrderData
                    )
                )
                orderCommonRepo.dbInsertUpdate(allOrderData)
            }

            // TODO: map to your Order model / save to DB
        }
    }

    // -------------------- SYNC --------------------

    suspend fun eventWiseSyncTerminal(mEventSyncListId: Int) =
        withContext(Dispatchers.IO) {

            if (!isOnline(MyApp.appContext)) return@withContext

            when (
                val result = api.eventWiseSyncTerminal(
                    RequestParameters.eventWiseSyncRequest(mEventSyncListId)
                )
            ) {
                is NetworkResponse.Success -> {
                    SocketSyncEvent.fromId(mEventSyncListId)?.let {
                        syncDataRepo.handleEvent(it, result.data.result!!)
                    }
                }

                is NetworkResponse.Error -> {
                    Logger.e("eventWiseSyncTerminal error: ${result.error.message}")
                }
            }
        }

    // -------------------- FLOWS --------------------

    fun getKotPrinterList() = printerDetailDao.getKotPrinterListFlow()
    fun getInvoicePrinterList() = printerDetailDao.getInvoicePrinterListFlow()
    fun getBranchDetail() = branchDetailDao.getBranchDetailFlow()

    // -------------------- UTILS --------------------

    fun getBiggestTimeStampOtherTerminal(terminalId: Int): Long =
        (offlineOrderStoreDao.getLatestEventTimeStamp(terminalId) ?: "0").toLongOrNull()
            ?: DateUtil.getCurrentTimestamp()


    fun addSocketCommonEmitParams(): JSONObject? {
        val jsonObject = JSONObject()
        try {
            val terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0]
            val lastEventIdFromServer = MyPrefs()[MyPrefs.LAST_EVENT_SERVER_ID, 0L]
            Logger.i("LAST_EVENT_SERVER_ID ==> $lastEventIdFromServer")
            val timeStamp = getBiggestTimeStampOtherTerminal(terminalId)
            val branchId = myPrefs[MyPrefs.BRANCH_ID, 0]
            jsonObject.put("room_name", "branch_$branchId")
            jsonObject.put("version_code", BuildConfig.VERSION_CODE)
            jsonObject.put("branch_id", "$branchId")
            jsonObject.put("restaurant_id", myPrefs[MyPrefs.RESTAURANT_ID, 0])
            jsonObject.put("terminal_id", terminalId)
            jsonObject.put("last_sync_timestamp", timeStamp)
            jsonObject.put("order_offline_sync_history_id", lastEventIdFromServer)
            jsonObject.put("socket_id", socket.id())
            return jsonObject
        } catch (e: Exception) {
            return null
            Logger.e("addSocketCommonEmitParams error: $e")
        }
    }

    fun convertGsonToCheckInAndBreak(
        jsonString: String
    ): Pair<CheckInCheckOut, List<BreakInBreakOut>> {

        val gson = Gson()

        // Deserialize JSON into CheckAndBreakJson
        val data = gson.fromJson(jsonString, CheckAndBreakJson::class.java)

        // Convert back to CheckInCheckOut
        val checkInCheckOut = CheckInCheckOut(
            localCheckInCheckOutId = data.localCheckinCheckoutId,
            employeeId = data.employeeId ?: 0,
            clockInOutSessionId = data.clockInOutSessionId ?: "",
            isEmployeeClockin = data.isEmployeeClockin ?: 0,
            clockInTime = data.clockInTime,
            clockOutTime = data.clockOutTime,
            clockInTerminalId = data.clockInTerminalId,
            clockOutTerminalId = data.clockOutTerminalId,
            clockInApprovedByEmployeeId = data.clockInApprovedByEmployeeId,
            clockOutApprovedByEmployeeId = data.clockOutApprovedByEmployeeId
        )

        // Convert back to BreakInBreakOut list
        val breakList = data.employeeBreakInOut?.map {
            BreakInBreakOut(
                employeeId = it.employeeId.toIntOrNull() ?: 0,
                clockInOutSessionId = it.clockInOutSessionId,
                breakInOutSessionId = it.breakInOutSessionId,
                isEmployeeBreakIn = it.isEmployeeBreakIn.toIntNumber(),
                breakStartTime = if (it.breakStartTime == "0") null else it.breakStartTime,
                breakEndTime = if (it.breakEndTime == "0") null else it.breakEndTime,
                breakStartTerminalId = it.breakStartTerminalId.toIntOrNull() ?: 0,
                breakEndTerminalId = it.breakEndTerminalId.toIntOrNull() ?: 0,
                breakDuration = it.breakDuration.toIntOrNull() ?: 0,
                breakStartApprovedByEmployeeId = it.breakStartApprovedByEmployeeId.toIntOrNull()
                    ?: 0,
                breakEndApprovedByEmployeeId = it.breakEndApprovedByEmployeeId.toIntOrNull() ?: 0
            )
        } ?: emptyList()

        return Pair(checkInCheckOut, breakList)
    }
}
