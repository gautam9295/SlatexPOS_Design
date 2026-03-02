package com.slatex.pos.data.repositories.service


import com.brine.printer.model.extra.PrinterExtraData
import com.google.gson.Gson
import com.slatex.pos.core.utils.DateUtil
import com.slatex.pos.core.utils.GsonUtils
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateKOTID
import com.slatex.pos.core.utils.extensions.getResetTime
import com.slatex.pos.core.utils.extensions.toLongNumber
import com.slatex.pos.core.utils.extensions.toText
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CashDrawerDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.OfflineOrderStoreDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.PrintJobDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.data.repositories.OrderCommonRepo
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.print.PrintJobStatus
import com.slatex.pos.domain.dto.print.PrintJobType
import com.slatex.pos.domain.dto.request.RequestParameters
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.sync.BranchSchedule
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.printer.KotTicketBuilder
import com.slatex.pos.printer.TicketBuilder.toPrinterExtraData
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Collections
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataForegroundServiceRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private val orderCommonRepo: OrderCommonRepo,
    private val apiService: ApiService,
    private val orderDetailsDao: OrderDetailsDao,
    private val orderItemsDao: OrderItemsDao,
    private val orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
    private val offlineOrderStoreDao: OfflineOrderStoreDao,
    private val printerDetailDao: PrinterDetailDao,
    private val cashDrawerDao: CashDrawerDao,
    private val printJobDao: PrintJobDao,
    private val allOrderDataDao: AllOrderDataDao,
    private val breakInBreakOutDao: BreakInBreakOutDao,
    private val checkInCheckOutDao: CheckInCheckOutDao
) {
    private val formatter = DateUtil
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun getOfflineOrder() {
        val unsyncedOrders = offlineOrderStoreDao.getNotSyncedOfflineOrderStore()
        Logger.i("Uploading Orders Count :: ${unsyncedOrders.size}")
        if (unsyncedOrders.isNotEmpty()) {
            for (order in unsyncedOrders) {
                uploadOrder(order)
            }
        }
    }

    private val uploadingOrderIds = Collections.synchronizedSet(mutableSetOf<String>())

    fun startObservingOfflineOrders(
        scope: CoroutineScope
    ): Job {
        return offlineOrderStoreDao.observeLatestUnsyncedPerSession().distinctUntilChanged()
            .sample(500).onEach { orders ->
                Logger.i("Flow unsynced orders = ${orders.size}")

                for (order in orders) {
                    val orderId = order.sessionId ?: ""

                    // Skip if already uploading
                    if (!uploadingOrderIds.add(orderId)) {
                        continue
                    }

                    scope.launch {
                        uploadSingleOrderSafe(order)
                    }
                }
            }.launchIn(scope)
    }

    private suspend fun uploadSingleOrderSafe(offlineOrderStore: OfflineOrderStore) {
        val orderId = offlineOrderStore.sessionId ?: ""
        Logger.i("Going to upload order ==> SessionId :: $orderId")
        try {
            val result = apiService.uploadOrder(
                RequestParameters.uploadOrder(offlineOrderStore)
            )

            when (result) {
                is NetworkResponse.Success -> {
                    if (result.data.status == 1) {

                        offlineOrderStoreDao.updateIsSyncBySessionId(
                            offlineOrderStore.sessionId ?: "", true
                        )
                        result.data.result?.let { response ->
//                            if(response.orderOfflineSyncHistoryId.toLongNumber() > 0L){
//                                myPrefs[MyPrefs.LAST_EVENT_SERVER_ID] = response.orderOfflineSyncHistoryId
//                            }

                            if (!response.invoiceNo.isNullOrEmpty() && !offlineOrderStore.sessionId.isNullOrEmpty()) {
                                allOrderDataDao.updateInvoiceNumber(
                                    response.invoiceNo.toString(), offlineOrderStore.sessionId
                                )
                            }
                        }
                    } /*else {
                        // even if status != 1 you are marking synced
                        offlineOrderStoreDao.updateIsSyncBySessionId(
                            offlineOrderStore.sessionId ?: "",
                            true
                        )
                    }*/
                }

                is NetworkResponse.Error -> {
                    Logger.e("uploadOrder :: Error :: ${result.error.message}")
                }
            }
        } catch (e: Exception) {
            Logger.e("uploadOrder :: Exception :: ${e.message}")
        } finally {
            uploadingOrderIds.remove(orderId)
        }

    }


    suspend fun uploadOrder(offlineOrderStore: OfflineOrderStore) {

        try {
            val result = apiService.uploadOrder(
                RequestParameters.uploadOrder(offlineOrderStore)
            )

            when (result) {
                is NetworkResponse.Success -> {
                    if (result.data.status == 1) {
                        offlineOrderStoreDao.updateIsSyncById(
                            offlineOrderStore.localGenerateOrderOfflineSyncHistoryId, true
                        )
                    } else {
                        // even if status != 1 you are marking synced
                        offlineOrderStoreDao.updateIsSyncById(
                            offlineOrderStore.localGenerateOrderOfflineSyncHistoryId, true
                        )
                    }
                }

                is NetworkResponse.Error -> {
                    Logger.e("uploadOrder :: Error :: ${result.error.message}")
                }
            }
        } catch (e: Exception) {
            Logger.e("uploadOrder :: Exception :: ${e.message}")
        }

    }

    suspend fun getAllOrderGenerateTicketInvoice() {
        val ordersWithoutInvoiceNo = allOrderDataDao.getOrdersWithoutInvoiceNo()
        Logger.d("getOrdersWithoutInvoiceNo: ${ordersWithoutInvoiceNo.size}")
        if (ordersWithoutInvoiceNo.isNotEmpty()) {
            orderCommonRepo.generateTicketInvoice(ordersWithoutInvoiceNo)
        }
    }

    // old function
/*
    fun needToCloseCashDrawer(): Boolean {

        val timeZone = ZoneId.of(myPrefs[MyPrefs.TIME_ZONE, "UTC"])
        val nowInstant = ZonedDateTime.now(timeZone)
        val nowMillis = nowInstant.toInstant().toEpochMilli()
        val nowDateTime = LocalDateTime.ofInstant(nowInstant.toInstant(), timeZone)

        val schedule = MyPrefs().getObject<BranchSchedule>(MyPrefs.BRANCH_SCHEDULE) ?: return false

        // Fetch last timestamps
        val lastOpenCashDrawerTime = cashDrawerDao.getLatestLocalDateTime() ?: ""
        val lastResetMillis = lastOpenCashDrawerTime.takeUnless { it.isEmpty() }
            ?.let { convertUtcToEdmontonTimestamp(it, timeZone) } ?: 0L
//        val lastResetMillis = Instant.ofEpochMilli(lastResetMillisTemp)
//            .atZone(timeZone)
//            .toInstant().toEpochMilli()


        // Day names
        val today = nowDateTime.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
        val tomorrow =
            nowDateTime.plusDays(1).dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }

        // Get reset times in HH:mm:ss format from schedule
        val todayResetTimeStr = getResetTime(schedule, today)
        val tomorrowResetTimeStr = getResetTime(schedule, tomorrow)

        // Convert scheduled reset times to millis using the correct timezone
        val todayResetMillis =
            LocalDateTime.of(nowDateTime.toLocalDate(), LocalTime.parse(todayResetTimeStr))
                .atZone(timeZone).toInstant().toEpochMilli()
        val tomorrowResetMillis = LocalDateTime.of(
            nowDateTime.toLocalDate().plusDays(1), LocalTime.parse(tomorrowResetTimeStr)
        ).atZone(timeZone).toInstant().toEpochMilli()

        // Determine if we should reset the ticket number
        val shouldReset = nowMillis >= todayResetMillis && todayResetMillis >= lastResetMillis
//        val shouldReset = lastResetMillis < todayResetMillis && nowMillis >= todayResetMillis && nowMillis < tomorrowResetMillis

        if (shouldReset) {
            myPrefs["CashDrawerResetTime"] =
                "nowMillis :$nowMillis == todayResetMillis :$todayResetMillis == lastResetMillis :$lastResetMillis"

//            MyBook().setValue(MyBook.LAST_KOT_NO, "")
//            MyBook().setValue(MyBook.LAST_TICKET_NO, "")
//            MyBook().setValue(MyBook.LAST_TICKET_TIMESTAMP, nowMillis)
        }

        return shouldReset
    }
*/

    // newFunction

    fun needToCloseCashDrawerAndAutoClockOut(): Pair<Boolean, Boolean> {

        val timeZone = ZoneId.of(myPrefs[MyPrefs.TIME_ZONE, "UTC"])
        val nowZoned = ZonedDateTime.now(timeZone)
        val nowMillis = nowZoned.toInstant().toEpochMilli()
        val nowDateTime = nowZoned.toLocalDateTime()

        val schedule = MyPrefs().getObject<BranchSchedule>(MyPrefs.BRANCH_SCHEDULE)
            ?: return Pair(false, false)

        // ---------------------------------
        // Get Today's Reset Time
        // ---------------------------------

        val today = nowDateTime.dayOfWeek.name
            .lowercase()
            .replaceFirstChar { it.uppercase() }

        val todayResetTimeStr = getResetTime(schedule, today)

        val todayResetMillis = LocalDateTime.of(
            nowDateTime.toLocalDate(),
            LocalTime.parse(todayResetTimeStr)
        ).atZone(timeZone).toInstant().toEpochMilli()

        // =================================
        // 1️⃣ CASH DRAWER LOGIC
        // =================================

        val lastOpenCashDrawerTime = cashDrawerDao.getLatestLocalDateTime() ?: ""

        val lastCashDrawerResetMillis = lastOpenCashDrawerTime
            .takeIf { it.isNotEmpty() }
            ?.let { convertUtcToEdmontonTimestamp(it, timeZone) }
            ?: 0L

        val shouldCloseCashDrawer = nowMillis >= todayResetMillis && todayResetMillis >= lastCashDrawerResetMillis


        // =================================
        // 2️⃣ AUTO CLOCK OUT LOGIC
        // =================================

        var shouldAutoClockOut = false

        val checkInOut = checkInCheckOutDao.getAllCheckInOut(myPrefs[MyPrefs.C_EMPLOYEE_ID, 0])

        val lastCheckInTime = checkInOut?.clockInTime


        if (!lastCheckInTime.isNullOrEmpty()) {

                val formatter = DateTimeFormatter.ofPattern(DateUtil.SERVER_TIMESTAMP)

                // Step 1: Convert last clock-in to millis
                val lastClockInResetMillis = LocalDateTime.parse(lastCheckInTime, formatter)
                    .atZone(timeZone)
                    .toInstant()
                    .toEpochMilli()

                // Step 2: Compare exactly like cash drawer
                shouldAutoClockOut = nowMillis >= todayResetMillis && todayResetMillis >= lastClockInResetMillis
        }


        return Pair(shouldCloseCashDrawer, shouldAutoClockOut)
    }




    /*fun needToCloseCashDrawer(): Boolean {

        val timeZoneId = myPrefs[MyPrefs.TIME_ZONE, "UTC"]
        val timeZone = TimeZone.getTimeZone(timeZoneId)

        val now = Calendar.getInstance(timeZone)
        val nowMillis = now.timeInMillis

        val schedule = MyPrefs().getObject<BranchSchedule>(MyPrefs.BRANCH_SCHEDULE)
            ?: return false

        // -----------------------------------------
        // Last reset time (from DB timestamp)
        // -----------------------------------------
        val lastTimeStr = cashDrawerDao.getLatestLocalDateTime().orEmpty()
        val lastResetMillis =
            if (lastTimeStr.isNotEmpty()) parseUtcDate(lastTimeStr) else 0L

        // -----------------------------------------
        // Get today & tomorrow names in English
        // -----------------------------------------
        val todayName = now.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault())
        val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowName =
            tomorrow.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault())

        val todayResetStr = getResetTime(schedule, todayName)       // "HH:mm:ss"
        val tomorrowResetStr = getResetTime(schedule, tomorrowName) // "HH:mm:ss"

        // -----------------------------------------
        // Build timestamps for scheduled reset times
        // -----------------------------------------
        val todayResetMillis = resetTimeMillis(now, todayResetStr, timeZone)
        val tomorrowResetMillis = resetTimeMillis(tomorrow, tomorrowResetStr, timeZone)

        // -----------------------------------------
        // Should reset?
        // (Your logic: reset if now >= todayReset AND todayReset >= lastReset)
        // -----------------------------------------
        val shouldReset = todayResetMillis in lastResetMillis..nowMillis

        if (shouldReset) {
            myPrefs["CashDrawerResetTime"] =
                "now:$nowMillis today:$todayResetMillis last:$lastResetMillis"
        }

        return shouldReset
    }*/

    fun parseUtcDate(dateStr: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            sdf.parse(dateStr)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    fun resetTimeMillis(calendar: Calendar, time: String, timeZone: TimeZone): Long {
        val (h, m, s) = time.split(":").map { it.toInt() }
        val cal = (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, s)
            set(Calendar.MILLISECOND, 0)
            this.timeZone = timeZone
        }
        return cal.timeInMillis
    }

    fun convertUtcToEdmontonTimestamp(utcString: String, zone: ZoneId): Long {
        val instant = Instant.parse(utcString) // Parse the UTC ISO timestamp
        val zonedDateTime = instant.atZone(zone) // Convert to Edmonton time
        return zonedDateTime.toInstant().toEpochMilli() // Convert to timestamp (UTC)
    }

    suspend fun startCheckingFutureOrder() {
        val completableDeferred = CompletableDeferred<Unit>()
        val defaultPreparationTime = myPrefs[MyPrefs.DEFAULT_PREPARATION_TIME, "0"].toInt()

        val allFutureOrders = allOrderDataDao.getFutureOrders()
        if (allFutureOrders.isEmpty()) return
        val distinctList = allFutureOrders.distinctBy { it.sessionId }
        for (singleOrder in distinctList) {
            val sessionId = singleOrder.sessionId ?: continue

            val items = orderItemsDao.getItemData(sessionId)
            val maxPrepTime =
                items.mapNotNull { it.itemPreparationTime?.toIntOrNull() }.maxOrNull() ?: 0

            val finalPrepTime = maxOf(maxPrepTime, defaultPreparationTime)

            val currentDateTime = formatter.addMinutesToCurrentDateTime(finalPrepTime)
            val currentDate = formatter.convertStringToDateTime(
                currentDateTime, DateUtil.ORDER_COLLECTION_TIME
            )

            val date = formatter.convertToIso8601Utc(singleOrder.orderCollectionDatetime.toString())
            if (!date.isNullOrEmpty()) {
                val mealCollectionDate = formatter.convertStringToDateTime(
                    date.toString(), DateUtil.ORDER_COLLECTION_TIME
                )

                if (currentDate >= mealCollectionDate) {
                    Logger.i("Future Order Became Running: SessionID = $sessionId")
                    allOrderDataDao.updateFutureOrderStatus(sessionId)
                    val kotSetting = MyPrefs().getObject<KotSetting>(MyPrefs.KOT_SETTING)
                    if (kotSetting?.isFutureOrderKotType == "1") {
                        val selectedTerminalId =
                            (myPrefs[MyPrefs.ONLINE_ORDER_PRINT_TERMINAL_ID, 0])
                        val myBranchTerminalId = (myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0])
                        val myTerminalId = (myPrefs[MyPrefs.TERMINAL_ID, 0])
                        val websiteOrderAutoAccept =
                            myPrefs[MyPrefs.AUTO_ACCEPT_WEBSITE_ORDER, "0"] == "1"
                        if (singleOrder.mOrderModeId == 2) {
                            if (singleOrder.isAcceptOrder != "1") {
                                return
                            }
                            if (websiteOrderAutoAccept) {
                                if (selectedTerminalId != myBranchTerminalId) {
                                    return
                                }
                            }
                        } else {
                            if (singleOrder.terminalId != myTerminalId) {
                                return
                            }
                        }

                        val allOrderData =
                            singleOrder/* orderCommonRepo.retrieveAllData(singleOrder)*/
                        val orderType = allOrderData.orderType
                        val kotList = printerDetailDao.getKOTPrintList(orderType)
                        Logger.i("Future Order Became Running: SessionID = $kotList")

                        if (kotList.isNotEmpty()) {
                            processKotPrinting(
                                allOrderData,
                                kotList,
                                allOrderData.orderItems,
                                if (orderType == 1) "Take Away" else if (orderType == 0) "Dine-In" else "Delivery"
                            )
                        }
                    }
                }
            }
        }
        completableDeferred.complete(Unit)
        completableDeferred.await()

    }

    private suspend fun processKotPrinting(
        allOrderData: AllOrderData,
        kotPrinters: List<PrinterDetail>,
        currentOrderItems: List<OrderItemsItem>,
        orderType: String
    ) {
        withContext(Dispatchers.IO) {
            val updatedItemsWithKotId = currentOrderItems.filter { !it.kotNumberId.isNullOrEmpty() }
            val unmatchedItemIds = currentOrderItems.map { it.itemId }.toMutableSet()
            val newItems = currentOrderItems.filter { !it.kotNumberId.isNullOrEmpty() }
            val kotId = if (newItems.isNotEmpty()) generateKOTID()!! else ""

            // Assign kotId and update print count for new items
            newItems.forEach { item ->
                item.kotPrintCount += 1
                item.kotNumberId = kotId
                orderItemsDao.updateKotDetails(item.localGenerateOrderItemId!!, kotId)
            }

            kotPrinters.forEach { printer ->
                val applicableItems = when (printer.isKotAllMenuAccess) {
                    "1" -> newItems
                    "0" -> {
                        val allowedItemIds =
                            printer.kotItemIds?.split(",")?.mapNotNull { it.trim().toIntOrNull() }
                                ?: return@forEach
                        newItems.filter { it.itemId in allowedItemIds }
                    }

                    else -> emptyList()
                }

                if (applicableItems.isEmpty()) return@forEach

                val updatedOrder =
                    allOrderData.copy(orderItems = applicableItems.map { it.copy() } // to make sure it's a new list
                    )
                val currentKotId = generateKOTID()
                updatedOrder.orderItems.forEach { item ->
                    item.kotPrintCount += 1
                    item.kotNumberId = currentKotId
                    orderItemsDao.updateKotDetails(
                        item.localGenerateOrderItemId!!, currentKotId.toString()
                    )
                }

                val printCount = (printer.kotCount ?: 1)
                repeat(printCount) {
                    Logger.i("Future Order Became Running: SessionID = $printCount")
                    printKotTicket(
                        printerExtraData = printer.toPrinterExtraData(),
                        orderDetailsItem = updatedOrder,
                        orderType = orderType,
                        isAdded = 0,
                        isConsolidateKot = "",
                        currentPrinter = printer
                    )
                }

                unmatchedItemIds.removeAll(applicableItems.map { it.itemId }.toSet())
            }
        }
    }


    private fun printKotTicket(
        printerExtraData: PrinterExtraData,
        orderDetailsItem: AllOrderData,
        orderType: String,
        isAdded: Int,
        isConsolidateKot: String,
        currentPrinter: PrinterDetail
    ) {
        coroutineScope.launch {
            Logger.i("KotTicketData Creating...")
            KotTicketBuilder.buildTicketData(
                printerExtraData,
                orderDetailsItem,
                orderType,
                isAdded,
                isConsolidateKot,
                currentPrinter
            ).let { ticketData ->
                Logger.i("KotTicketData Created...")
                Logger.i("KotTicketData Created...")
                val job = PrintJobEntity(
                    createdAt = System.currentTimeMillis(),
                    type = PrintJobType.KOT,
                    status = PrintJobStatus.PENDING,
                    allOrderData = GsonUtils.toJson(orderDetailsItem),
                    ticketDataJson = GsonUtils.toJson(ticketData),
                    printerDetail = currentPrinter
                )
                printJobDao.insert(job)
            }
        }
    }

    private var ttsJob: Job? = null
    fun startObservingPendingOrdersWithRepeat(): Job {
        return allOrderDataDao.getPendingLaterOrdersFlow()
            .distinctUntilChanged() // only emit when list changes
            .onEach { pendingOrders ->
                // Cancel previous TTS loop if any
                ttsJob?.cancel()

                if (pendingOrders.isNotEmpty()) {
                    // Launch a repeating TTS job for this emission
                    ttsJob = coroutineScope.launch {
                        while (true) {
                            // Stop if the latest Flow emission is empty
                            val latestOrders = allOrderDataDao.getPendingLaterOrdersFlow().first()
                            if (latestOrders.isEmpty()) break

                            // Build message from latest pending orders
                            val message = buildMessage(latestOrders)
//                            TtsManager.speakAndWait(message)
                            delay(2000L)
                        }
                    }
                }
            }.launchIn(coroutineScope) // launches collection
    }

    // Helper to format message
    private fun buildMessage(pendingOrders: List<AllOrderData>): String {
        val ticketNumbers = pendingOrders.map { it.ticketNo.toString() }
        val formattedNumbers = when (ticketNumbers.size) {
            1 -> ticketNumbers.first()
            2 -> ticketNumbers.joinToString(" and ")
            else -> ticketNumbers.dropLast(1).joinToString(", ") + " and " + ticketNumbers.last()
        }
        return if (ticketNumbers.size == 1) {
            "Ticket number $formattedNumbers is pending to accept"
        } else {
            "Ticket numbers $formattedNumbers are pending to accept"
        }
    }

    suspend fun reSyncEventList() {
        val request = RequestParameters.reSyncEventList(
            lastSyncTimestamp = myPrefs[MyPrefs.LAST_RESYNC_EVENTS_TIMESTAMP, 0L].toText()
        )
        when (val response = apiService.reSyncEventList(request.toMap())) {
            is NetworkResponse.Success -> {

                if (response.data.status == 1 && response.data.result != null) {
                    response.data.result.let {
                        myPrefs[MyPrefs.LAST_RESYNC_EVENTS_TIMESTAMP] =
                            DateUtil.getCurrentTimestamp()
                        it.takeIf { it.isNotEmpty() }?.let { orderList ->
                            orderList.forEach { orderJson ->
                                orderJson.localSyncTimestamp?.toLongOrNull()?.let {
                                    val hasEventNewerThan =
                                        orderActionSyncHistoryDao.hasDataNewerThan(
                                            it, orderJson.sessionId ?: ""
                                        )
                                    if (!hasEventNewerThan) {
                                        val allOrderData = Gson().fromJson(
                                            orderJson.orderOfflineJson.toString(),
                                            AllOrderData::class.java
                                        )
                                        Logger.i("Going To Process Order :: InvoiceNo:: ${allOrderData.invoiceNo} sessionId::${orderJson.sessionId}")
                                        orderCommonRepo.dbInsertUpdate(allOrderData)
                                    } else {
                                        Logger.i("Going To Process Order :: SessionId::${orderJson.sessionId}")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Logger.e("cashDrawerApi :: Success: ${response.data.message}")
                }

            }

            is NetworkResponse.Error -> {
                Logger.e("cashDrawerApi :: Error: ${response.error.message}")
            }

        }
    }

    suspend fun autoClockOut() = withContext(Dispatchers.IO) {
        breakInBreakOutDao.clearTable()
        checkInCheckOutDao.clearTable()
    }
    suspend fun checkAnyTimeCardEventIsPendingToProcess(): Boolean {
        try {
            offlineOrderStoreDao.areAllTimeCardEventSynced().let { isTimeCardSynced ->
                return isTimeCardSynced
            }
        } catch (e: Exception) {
            Logger.e("checkAnyTimeCardEventIsPendingToProcess" + "Error: ${e.message}")
            return false
        }

    }
}