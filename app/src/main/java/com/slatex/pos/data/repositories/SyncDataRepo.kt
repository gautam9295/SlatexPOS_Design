package com.slatex.pos.data.repositories

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.preference.MyPrefs.Companion.BRANCH_SCHEDULE
import com.slatex.pos.data.local.preference.MyPrefs.Companion.CUSTOMER_INFO_VALIDATION
import com.slatex.pos.data.local.preference.MyPrefs.Companion.INVOICE_SETTING
import com.slatex.pos.data.local.preference.MyPrefs.Companion.KOT_SETTING
import com.slatex.pos.data.local.preference.MyPrefs.Companion.REASON_LIST
import com.slatex.pos.data.local.preference.MyPrefs.Companion.item_size_list
import com.slatex.pos.data.local.preference.MyPrefs.Companion.roleAccess
import com.slatex.pos.data.local.room.dao.BranchCateStepDao
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BranchStepItemDao
import com.slatex.pos.data.local.room.dao.BranchStepPriceItemDao
import com.slatex.pos.data.local.room.dao.BranchStepRefDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.CustomerProfileDao
import com.slatex.pos.data.local.room.dao.FloorDao
import com.slatex.pos.data.local.room.dao.GratuityDetailsDao
import com.slatex.pos.data.local.room.dao.MenuCatDao
import com.slatex.pos.data.local.room.dao.MenuItemDao
import com.slatex.pos.data.local.room.dao.MenuListDao
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.local.room.dao.OrderTypeDao
import com.slatex.pos.data.local.room.dao.PaymentDetailsDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.local.room.dao.TableDao
import com.slatex.pos.data.local.room.dao.TaxDetailsDao
import com.slatex.pos.data.local.room.dao.TenderPriceDetailsDao
import com.slatex.pos.data.local.room.dao.TipsListDao
import com.slatex.pos.data.local.room.dao.UserDao
import com.slatex.pos.domain.dto.print.AssignUsbPrinter
import com.slatex.pos.domain.dto.response.sync.BranchSchedule
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.CustomerInfoValidation
import com.slatex.pos.domain.dto.response.sync.FloorList
import com.slatex.pos.domain.dto.response.sync.SyncResponse
import com.slatex.pos.domain.dto.response.sync.TenderPriceDetail
import com.slatex.pos.domain.event_bus.EventBusCustom
import com.slatex.pos.domain.event_bus.EventType
import com.slatex.pos.domain.event_bus.models.CommonBoolEventModel
import com.slatex.pos.domain.model.SocketSyncEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.jvm.java

@Singleton
class SyncDataRepo @Inject constructor(
    private val branchDetailDao: BranchDetailDao,
    private val tenderPriceDetailsDao: TenderPriceDetailsDao,
    private val userDao: UserDao,
    private val printerDetailDao: PrinterDetailDao,
    private val customerProfileDao: CustomerProfileDao,
    private val checkInCheckOutDao: CheckInCheckOutDao,
    private val breakInBreakOutDao: BreakInBreakOutDao,
    private val menuListDao: MenuListDao,
    private val menuCatDao: MenuCatDao,
    private val menuItemDao: MenuItemDao,
    private val branchCateStepDao: BranchCateStepDao,
    private val branchStepItemDao: BranchStepItemDao,
    private val branchStepPriceItemDao: BranchStepPriceItemDao,
    private val branchStepRefDao: BranchStepRefDao,
    private val paymentDetailsDao: PaymentDetailsDao,
    private val taxDetailsDao: TaxDetailsDao,
    private val gratuityDetailsDao: GratuityDetailsDao,
    private val tipsListDao: TipsListDao,
    private val tableDao: TableDao,
    private val floorDao: FloorDao,
    private val canvasItemDao: CanvasItemDao,
    private val orderModeDao: OrderModeDao,
    private val orderTypeDao: OrderTypeDao,
    private val myPrefs: MyPrefs

) {
    val scope = CoroutineScope(Dispatchers.IO)


    fun handleEvent(event: SocketSyncEvent, syncResponse: SyncResponse) {
        when (event) {
            SocketSyncEvent.BRANCH_SETTING -> {
                branchSettingSync(syncResponse)
            }

            SocketSyncEvent.TERMINAL, SocketSyncEvent.PRINTER -> {
                terminalSettingSync(syncResponse)
            }

            SocketSyncEvent.CUSTOMER_PROFILE -> {
                customerProfileSync(syncResponse)
            }

            SocketSyncEvent.EMPLOYEE -> {
                employeeSettingSync(syncResponse)
            }

            SocketSyncEvent.TIMECARD_EMPLOYEE -> {}
            SocketSyncEvent.MENU, SocketSyncEvent.CATEGORY, SocketSyncEvent.ITEM_AND_MODIFIERS -> {
                menuSettingSync(syncResponse)
            }
//            SocketSyncEvent.PRINTER -> {
//                printerSettingSync(syncResponse)
//            }
            SocketSyncEvent.KOT_SETTING -> {
                kotSettingSync(syncResponse)
            }

            SocketSyncEvent.INVOICE_SETTING -> {
                invoiceSettingSync(syncResponse)
            }

            SocketSyncEvent.INTEGRATION -> {
                integrationSettingSync(syncResponse)
            }

            SocketSyncEvent.TAX -> {
                taxSettingSync(syncResponse)
            }

            SocketSyncEvent.GRATUITY -> {
                gratuitySettingSync(syncResponse)
            }

            SocketSyncEvent.TIPS -> {
                tipsSettingSync(syncResponse)
            }

            SocketSyncEvent.TABLE -> {
                tableSettingSync(syncResponse)
            }

            SocketSyncEvent.FLOOR -> {
                floorSettingSync(syncResponse)
            }

            SocketSyncEvent.ROLE_AND_ACCESS -> {
                roleAndAccessSettingSync(syncResponse)
            }

            SocketSyncEvent.PROMOTIONAL -> {}
            SocketSyncEvent.ORDER_MODE -> {
                orderModeSettingSync(syncResponse)
            }
        }
    }

    private fun branchSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            branchDetailDao.clearTable()
            tenderPriceDetailsDao.clearTable()
            userDao.clearTable()
            delay(100)
            myPrefs.clear(REASON_LIST)
            myPrefs.clear(CUSTOMER_INFO_VALIDATION)
            if (syncResponse.reasonList!!.isNotEmpty()) {
                val reasonList =
                    syncResponse.reasonList.sortedBy { it.sequence }
                myPrefs.putList(MyPrefs.REASON_LIST, reasonList)
            }
            branchDetailDao.insertBranchDetail(syncResponse.branchDetail!!)
            tenderPriceDetailsDao.insertTenderPriceDetailList(syncResponse.tenderPriceDetail!!.distinctBy { it }
                .map {
                    TenderPriceDetail(
                        value = it
                    )
                })
            userDao.insertUser(syncResponse.userList!!)
            if (syncResponse.branchDetail.customerInfoValidation != null) {
                val obj = Gson().fromJson(
                    syncResponse.branchDetail.customerInfoValidation,
                    CustomerInfoValidation::class.java
                )
                myPrefs.setObject(MyPrefs.CUSTOMER_INFO_VALIDATION, obj)
            }
            if (syncResponse.branchDetail.schedule != null) {
                myPrefs.setObject(MyPrefs.BRANCH_SCHEDULE, syncResponse.branchDetail.schedule)
            }

            myPrefs[MyPrefs.AUTO_ACCEPT_WEBSITE_ORDER] =
                syncResponse.branchDetail.isAutoAcceptOrderApplicable ?: "0"
            myPrefs[MyPrefs.GIFTCARD_ACCEPT_REFUND] =
                syncResponse.branchDetail.isGiftcardRefundApplicable ?: "0"
            myPrefs[MyPrefs.ONLINE_ORDER_PRINT_TERMINAL_ID] =
                syncResponse.branchDetail.onlineOrderPrintTerminalId ?: 0
            myPrefs[MyPrefs.ALLOW_ADVANCE_ORDER_DAYS] = syncResponse.branchDetail.allowAdvanceOrderDays ?: 0
            myPrefs[MyPrefs.RESTAURANT_ID] = syncResponse.branchDetail.restaurantId
            myPrefs[MyPrefs.TEST_ORDER] = syncResponse.branchDetail.isTestOrderMode
            myPrefs[MyPrefs.ALLOW_Cashdrawer_PaymentIds] =
                syncResponse.branchDetail.allowCashdrawerPaymentIds
            myPrefs[MyPrefs.TIME_ZONE] = syncResponse.branchDetail.timeZone
            myPrefs[MyPrefs.CURRENCY_SYMBOL] = syncResponse.branchDetail.currencySymbol
            myPrefs[MyPrefs.CURRENCY_CODE] = syncResponse.branchDetail.currencyCode
            myPrefs[MyPrefs.CURRENCY_TEXT] = syncResponse.branchDetail.currencyText
            myPrefs[MyPrefs.gratuityTaxableType] = syncResponse.branchDetail.gratuityTaxableType
            myPrefs[MyPrefs.otherChargesType] = syncResponse.branchDetail.otherChargesType
            myPrefs[MyPrefs.defaultPackagingCharges] =
                syncResponse.branchDetail.defaultPackagingCharges
            myPrefs[MyPrefs.defaultDeliveryCharges] =
                syncResponse.branchDetail.defaultDeliveryCharges
            myPrefs[MyPrefs.roundOffAmount] = syncResponse.branchDetail.roundTypeAmount
            myPrefs[MyPrefs.isDisplayCourseApplicable] =
                syncResponse.branchDetail.isDisplayCourseApplicable
            myPrefs[MyPrefs.androidDisplayDate] = syncResponse.branchDetail.androidDateFormat
            myPrefs[MyPrefs.MODULE_LIST_ID] = syncResponse.branchDetail.mModuleListId
            syncResponse.branchDetail.defaultPreparationTime.takeIf { !it.isNullOrEmpty() }?.let {
                myPrefs[MyPrefs.DEFAULT_PREPARATION_TIME] = it
            }
        }
    }

    private fun terminalSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            if (syncResponse.orderTypeList != null && syncResponse.orderTypeList.isNotEmpty()) {
                orderTypeDao.clearTable()
                myPrefs.putList(MyPrefs.ALLOW_ORDER_TYPE, syncResponse.orderTypeList)
                Logger.i("orderTypeList--> ${syncResponse.orderTypeList}")
                orderTypeDao.insertOrderType(syncResponse.orderTypeList)
                EventBusCustom.post(
                    EventType.DATA_SYNC_EVENT, CommonBoolEventModel(true)
                )
            }

            printerDetailDao.clearPrinter()
            delay(100)
            myPrefs[MyPrefs.BRANCH_NAME] = syncResponse.terminalDetails!!.branchName
            myPrefs[MyPrefs.IS_LOCAL_SERVER] = syncResponse.terminalDetails.isLocalServer
            myPrefs[MyPrefs.BRANCH_LEGAL_NAME] = syncResponse.terminalDetails.branchLegalName
            myPrefs[MyPrefs.RESTAURANT_NAME] = syncResponse.terminalDetails.restaurantName
            myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID] = syncResponse.terminalDetails.branchCashDrawerId
            myPrefs[MyPrefs.CASH_DRAWER_NAME] = syncResponse.terminalDetails.cashDrawerName
            myPrefs[MyPrefs.DEFAULT_ORDER_TYPE] = syncResponse.terminalDetails.defaultOrderType
            myPrefs[MyPrefs.LAST_TICKET_TIMESTAMP] =
                syncResponse.terminalDetails.lastTicketTimestamp
            myPrefs[MyPrefs.LAST_EVENT_TIMESTAMP] = syncResponse.terminalDetails.lastEventTimestamp
            Logger.i("LAST_EVENT_SERVER_ID ==> ${syncResponse.terminalDetails.lastActionIdFromServer}")
            myPrefs[MyPrefs.LAST_EVENT_SERVER_ID] = syncResponse.terminalDetails.lastActionIdFromServer
            myPrefs[MyPrefs.ALLOWTOACCESSORDERTYPE] =
                syncResponse.terminalDetails.allowToAccessOrderType
            myPrefs[MyPrefs.LAST_KOT_NO] = syncResponse.terminalDetails.lastKOTid
            syncResponse.printerDetail?.takeIf { it.isNotEmpty() }?.let { printers ->
                val assignedPrinters: List<AssignUsbPrinter> = myPrefs.getList(MyPrefs.ASSIGN_USB_PRINTER, AssignUsbPrinter::class.java)
                    .orEmpty()

                val updatedPrinters = printers.map { printer ->
                    val assigned =
                        assignedPrinters.firstOrNull { it.printerId == printer.printerId }
                    if (assigned != null) {
                        printer.copy(ipAddress = assigned.ipAddress)
                    } else {
                        printer
                    }
                }

                printerDetailDao.insertPrinter(updatedPrinters)
            }
            syncResponse.terminalDetails.branchPrinterId.takeIf { it.isNotEmpty() }
                ?.let { printerList ->
                    printerList.forEach {
                        printerDetailDao.updatePrinterTypes(
                            it.printerId!!.toInt(),
                            it.invoicePrintType!!,
                            it.kotPrintType!!
                        )
                    }
                }
        }
    }

    private fun customerProfileSync(syncResponse: SyncResponse) {
        scope.launch {
            customerProfileDao.clearTable()
            delay(100)
            syncResponse.customerProfile.takeUnless { it.isNullOrEmpty() }
                ?.let {
                    customerProfileDao.insertCustomerProfiles(it.toList())
                }
        }
    }

    private fun employeeSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            for (i in 0 until syncResponse.empList!!.size) {
                val oldCheckINOUTList = checkInCheckOutDao.getAllCheckInOutWithoutEmpID()
                val oldBreakInOutList = breakInBreakOutDao.getAllBreakInOut()
                val lastTimecardDetails =
                    syncResponse.empList[i].lastTimecardDetails
                if (lastTimecardDetails != null && lastTimecardDetails.employeeId != null) {

                    val checkIn = CheckInCheckOut(
                        employeeId = lastTimecardDetails.employeeId,
                        clockInOutSessionId = lastTimecardDetails.clockInOutSessionId,
                        isEmployeeClockin = lastTimecardDetails.isEmployeeClockin,
                        clockInTime = lastTimecardDetails.clockInTime,
                        clockOutTime = lastTimecardDetails.clockOutTime,
                        clockInTerminalId = lastTimecardDetails.clockInTerminalId,
                        clockOutTerminalId = lastTimecardDetails.clockOutTerminalId,
                        clockInOutDuration = lastTimecardDetails.clockInOutDuration,
                        clockInApprovedByEmployeeId = lastTimecardDetails.clockInApprovedByEmployeeId,
                        clockOutApprovedByEmployeeId = lastTimecardDetails.clockOutApprovedByEmployeeId,
                    )
                    val existingRecord = oldCheckINOUTList.find { old ->
                        old.employeeId == checkIn.employeeId &&
                                old.clockInOutSessionId == checkIn.clockInOutSessionId &&
                                old.isEmployeeClockin == checkIn.isEmployeeClockin
                    }
                    if (existingRecord == null) {
                        insertCheckIn(checkIn)
                    }
                    val breakDetailsList = lastTimecardDetails.employeeBreakInOutList ?: emptyList()
                    if (breakDetailsList.isNotEmpty()) {
                        for (j in 0 until breakDetailsList.size) {
                            val breakIn = BreakInBreakOut(
                                employeeId = breakDetailsList[j].employeeId,
                                clockInOutSessionId = breakDetailsList[j].clockInOutSessionId,
                                breakInOutSessionId = breakDetailsList[j].breakInOutSessionId,
                                isEmployeeBreakIn = breakDetailsList[j].isEmployeeBreakIn,
                                breakStartTime = breakDetailsList[j].breakStartTime,
                                breakEndTime = breakDetailsList[j].breakEndTime,
                                breakStartTerminalId = breakDetailsList[j].breakStartTerminalId,
                                breakEndTerminalId = breakDetailsList[j].breakEndTerminalId,
                                breakDuration = breakDetailsList[j].breakDuration,
                                breakStartApprovedByEmployeeId = breakDetailsList[j].breakStartApprovedByEmployeeId,
                                breakEndApprovedByEmployeeId = breakDetailsList[j].breakEndApprovedByEmployeeId
                            )
                            val existingRecordBreak = oldBreakInOutList.find { old ->
                                old.employeeId == breakIn.employeeId &&
                                        old.clockInOutSessionId == breakIn.clockInOutSessionId &&
                                        old.breakInOutSessionId == breakIn.breakInOutSessionId
                            }
                            if (existingRecordBreak == null) {
                                insertBreakIn(breakIn)
                            }

                        }
                    }
                }
            }
            myPrefs.putList(MyPrefs.EMP_LIST, syncResponse.empList)
        }
    }

    suspend fun insertCheckIn(checkInCheckOut: CheckInCheckOut) {
        return withContext(Dispatchers.IO) {
            try {
                if (checkInCheckOut.clockInTime == "0000-00-00 00:00:00") {
                    checkInCheckOut.clockInTime = "0"
                }
                if (checkInCheckOut.clockOutTime == "0000-00-00 00:00:00") {
                    checkInCheckOut.clockOutTime = "0"
                }

                checkInCheckOutDao.insertCheckIn(checkInCheckOut)
            } catch (e: Exception) {
                Logger.e(tag = "Insert BreakIn", msg = "Error: ${e.message}")
            }
        }
    }

    suspend fun insertBreakIn(breakInBreakOut: BreakInBreakOut) {
        return withContext(Dispatchers.IO) {
            try {
                if (breakInBreakOut.breakStartTime == "0000-00-00 00:00:00") {
                    breakInBreakOut.breakStartTime = "0"
                }
                if (breakInBreakOut.breakEndTime == "0000-00-00 00:00:00") {
                    breakInBreakOut.breakEndTime = "0"
                }
                breakInBreakOutDao.insertBreakOut(breakInBreakOut)
            } catch (e: Exception) {
                Logger.e(tag = "Insert BreakIn", msg = "Error: ${e.message}")
            }
        }
    }

    private fun menuSettingSync(syncResponse: SyncResponse) {

        scope.launch {
            myPrefs.clear(item_size_list)
            menuListDao.clearTable()
            menuItemDao.clearTable()
            menuCatDao.clearTable()
            branchStepRefDao.clearBranchStepRef()
            branchStepPriceItemDao.clearBranchStepPriceItem()
            branchCateStepDao.clearBranchCateStep()
            branchStepItemDao.clearBranchStepItem()
            delay(100)
            menuListDao.insertMenuList(syncResponse.menuDetail?.menuList!!)
            menuItemDao.insertMenuItemList(syncResponse.menuDetail.itemList!!)
            menuCatDao.insertMenuCatList(syncResponse.menuDetail.categoryList!!)
            branchCateStepDao.insertBranchCateStep(syncResponse.menuDetail.modifiers?.branchCateStep!!)
            branchStepItemDao.insertBranchStepItem(syncResponse.menuDetail.modifiers.branchStepItem!!)
            branchStepPriceItemDao.insertBranchStepPriceItem(syncResponse.menuDetail.modifiers.branchStepPriceItem!!)
            branchStepRefDao.insertBranchStepRef(syncResponse.menuDetail.modifiers.branchStepRef!!)
            if (syncResponse.menuDetail.itemSizeList != null && syncResponse.menuDetail.itemSizeList.isNotEmpty()) {
                myPrefs.putList(
                    MyPrefs.item_size_list,
                    syncResponse.menuDetail.itemSizeList
                )
            }
        }
    }

    //    private fun printerSettingSync(syncResponse: SyncResponse){
//        scope.launch {
//            printerDetailDao.clearPrinter()
//            delay(100)
//            printerDetailDao.insertPrinter(syncResponse.syncData?.printerDetail!!)
//        }
//    }
    private fun kotSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            myPrefs.clear(KOT_SETTING)
            myPrefs.setObject(KOT_SETTING, syncResponse.kotSetting)
        }
    }

    private fun invoiceSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            myPrefs.clear(INVOICE_SETTING)
            myPrefs.setObject(INVOICE_SETTING, syncResponse.invoiceSetting)
        }
    }

    private fun integrationSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            paymentDetailsDao.clearPaymentDetails()
            delay(100)
            if (syncResponse.paymentDetails != null) {
                paymentDetailsDao.insertPaymentDetails(syncResponse.paymentDetails)
                syncResponse.paymentDetails.takeIf { it.isNotEmpty() }?.let {
                    paymentDetailsDao.insertPaymentDetails(it)
                    if (it.any { it.mPaymentDeviceModelId == "2" }) {
                        myPrefs[MyPrefs.IS_PAX_DEVICE_AVAILABLE] = "1"
                    } else {
                        myPrefs[MyPrefs.IS_PAX_DEVICE_AVAILABLE] = "0"
                    }
                }
            }

        }
    }

    private fun taxSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            taxDetailsDao.clearTable()
            delay(100)
            if (syncResponse.taxDetails != null) {
                taxDetailsDao.insertTaxDetails(syncResponse.taxDetails)
            }
        }
    }

    private fun gratuitySettingSync(syncResponse: SyncResponse) {
        scope.launch {
            gratuityDetailsDao.clearTable()
            delay(100)
            gratuityDetailsDao.insertGratuityDetails(syncResponse.gratuityDetails!!)
        }
    }

    private fun tipsSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            tipsListDao.clearTable()
            delay(100)
            syncResponse.tipsList?.let { tipsList ->
                val sortedTipsList =
                    tipsList.sortedBy { it.tipsType }
                tipsListDao.insertTipsList(sortedTipsList)
            }
        }
    }

    private fun tableSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            tableDao.clearTable()
            delay(100)
            val urlList: ArrayList<String> = ArrayList()
            val tableDetailList = syncResponse.tableDetail!!
            for (i in tableDetailList.indices) {
                if (tableDetailList[i].tableIcon.isNotBlank()) {
                    urlList.add(tableDetailList[i].tableIcon)
                }
            }
            val uniqueUrlList: ArrayList<String> = ArrayList(urlList.toSet())
            val downloadedPaths = downloadAndCacheSvgs(uniqueUrlList)
            for (i in tableDetailList.indices) {
                val iconUrl = tableDetailList[i].tableIcon
                val fileName = iconUrl.substringAfterLast("/")
                val matchedPath = downloadedPaths.firstOrNull { it.endsWith(fileName) }

                if (matchedPath != null) {
                    tableDetailList[i].tableLocalPath = matchedPath
                } else {
                    tableDetailList[i].tableLocalPath = ""
                }
            }
            tableDao.insertTable(tableDetailList)
        }
    }

    suspend fun downloadAndCacheSvgs(list: ArrayList<String>): List<String> {
        val absolutePaths = mutableListOf<String>()
        val client = OkHttpClient()
        withContext(Dispatchers.IO) {
            list.forEach { url ->
                try {
                    val request = Request.Builder().url(url).build()
                    val response =
                        client.newCall(request).execute() // Execute the request synchronously
                    response.use {
                        if (!response.isSuccessful) throw IOException("Unexpected code $response")
                        val svgData = response.body?.string() ?: return@forEach
                        val cacheDir = MyApp.appContext.cacheDir
                        val svgFile = File(cacheDir, url.substringAfterLast("/"))

                        FileOutputStream(svgFile).use { output ->
                            output.write(svgData.toByteArray())
                        }

                        // Add the absolute path to the list
                        absolutePaths.add(svgFile.absolutePath)

                        Logger.d("absolutePath", svgFile.absolutePath)
                    }
                } catch (e: Exception) {
                    e.printStackTrace() // Handle any exceptions
                }
            }
        }
        return absolutePaths
    }

    private fun floorSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            floorDao.clearTable()
            canvasItemDao.clearTable()
            delay(100)
            floorDao.insertFloor(syncResponse.floorList!!)
            var floorList: ArrayList<FloorList> = ArrayList()
            floorList = ArrayList(syncResponse.floorList)
            for (item in floorList.indices) {
                val listType = object : TypeToken<List<CanvasItem>>() {}.type
                var jsonList: List<CanvasItem> = emptyList()
                if (!floorList[item].floorLayoutJson.isNullOrEmpty() && floorList[item].floorLayoutJson != "{}") {
                    jsonList =
                        Gson().fromJson(floorList[item].floorLayoutJson, listType)
                    val filteredList = jsonList.filter { it.tableNO != 0 }

                    val updatedList = filteredList.map { item ->
                        val cap =
                            syncResponse.tableDetail?.firstOrNull { x -> x.tableId == item.tableNO }
                        if (cap != null) {
                            item.copy(seatingCapacity = cap.seatingCapacity)
                        } else {
                            item
                        }
                    }
                    canvasItemDao.insertItem(updatedList)
                }

            }
        }
    }

    private fun roleAndAccessSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            myPrefs.clear(roleAccess)
            if (syncResponse.roleAccess != null && syncResponse.roleAccess.isNotEmpty()) {
                myPrefs.putList(
                    roleAccess,
                    syncResponse.roleAccess
                )
            }
        }
    }

    private fun orderModeSettingSync(syncResponse: SyncResponse) {
        scope.launch {
            orderModeDao.clearTable()
            delay(100)
            syncResponse.masterOrderMode?.let {
                orderModeDao.insertOrderModes(it)
            }
        }
    }

}