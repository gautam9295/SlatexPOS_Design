package com.slatex.pos.data.repositories

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.slatex.pos.BuildConfig
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.DateUtil.getCurrentDateTimeUtc
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestamp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.core.utils.extensions.generateOfflineOrderId
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.BranchCateStepDao
import com.slatex.pos.data.local.room.dao.BranchDetailDao
import com.slatex.pos.data.local.room.dao.BranchStepItemDao
import com.slatex.pos.data.local.room.dao.BranchStepPriceItemDao
import com.slatex.pos.data.local.room.dao.BranchStepRefDao
import com.slatex.pos.data.local.room.dao.BreakInBreakOutDao
import com.slatex.pos.data.local.room.dao.CanvasItemDao
import com.slatex.pos.data.local.room.dao.CashDrawerDao
import com.slatex.pos.data.local.room.dao.CheckInCheckOutDao
import com.slatex.pos.data.local.room.dao.CustomerProfileDao
import com.slatex.pos.data.local.room.dao.DriverDetailDao
import com.slatex.pos.data.local.room.dao.DriverSettingDao
import com.slatex.pos.data.local.room.dao.EmployeeDao
import com.slatex.pos.data.local.room.dao.FailedPrinterDao
import com.slatex.pos.data.local.room.dao.FloorDao
import com.slatex.pos.data.local.room.dao.GratuityDetailsDao
import com.slatex.pos.data.local.room.dao.MenuCatDao
import com.slatex.pos.data.local.room.dao.MenuItemDao
import com.slatex.pos.data.local.room.dao.MenuListDao
import com.slatex.pos.data.local.room.dao.OfflineOrderStoreDao
import com.slatex.pos.data.local.room.dao.OrderActionSyncHistoryDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderDiscountDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.OrderItemsStepDao
import com.slatex.pos.data.local.room.dao.OrderModeDao
import com.slatex.pos.data.local.room.dao.OrderPaymentDetailsDao
import com.slatex.pos.data.local.room.dao.OrderTaxesDao
import com.slatex.pos.data.local.room.dao.OrderTransactionHistoryDao
import com.slatex.pos.data.local.room.dao.OrderTypeDao
import com.slatex.pos.data.local.room.dao.PaymentDetailsDao
import com.slatex.pos.data.local.room.dao.PrintJobDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.data.local.room.dao.SplitOptionPaymentDao
import com.slatex.pos.data.local.room.dao.TableDao
import com.slatex.pos.data.local.room.dao.TaxDetailsDao
import com.slatex.pos.data.local.room.dao.TenderPriceDetailsDao
import com.slatex.pos.data.local.room.dao.TipsListDao
import com.slatex.pos.data.local.room.dao.TransactionHistoryDao
import com.slatex.pos.data.local.room.dao.UserDao
import com.slatex.pos.data.managers.UploadEventType
import com.slatex.pos.data.remote.ApiService
import com.slatex.pos.data.remote.AppResponse
import com.slatex.pos.data.remote.NetworkResponse
import com.slatex.pos.domain.dto.print.AssignUsbPrinter
import com.slatex.pos.domain.dto.response.auth.LoginResponse
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerDetailResponse
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.CanvasItem
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.CustomerInfoValidation
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.domain.dto.response.sync.SyncResponse
import com.slatex.pos.domain.dto.response.sync.TenderPriceDetail
import com.slatex.pos.domain.model.offline_event.CheckAndBreakJson
import com.slatex.pos.domain.model.offline_event.EmployeeBreakInOut
import com.slatex.pos.domain.model.offline_event.OfflineOrderStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepo @Inject constructor(
    private val myPrefs: MyPrefs,
    private val apiService: ApiService,
    private val branchDetailDao: BranchDetailDao,
    private val canvasItemDao: CanvasItemDao,
    private val customerProfileDao: CustomerProfileDao,
    private val cashDrawerDao: CashDrawerDao,
    private val failedPrinterDao: FailedPrinterDao,
    private val printJobDao : PrintJobDao,
    private val transactionHistoryDao: TransactionHistoryDao,
    private val orderActionSyncHistoryDao: OrderActionSyncHistoryDao,
    private val orderDetailsDao: OrderDetailsDao,
    private val splitOptionPaymentDao: SplitOptionPaymentDao,
    private val orderDiscountDao: OrderDiscountDao,
    private val orderItemsDao: OrderItemsDao,
    private val orderItemsStepDao: OrderItemsStepDao,
    private val orderPaymentDetailsDao: OrderPaymentDetailsDao,
    private val orderTaxesDao: OrderTaxesDao,
    private val orderModeDao: OrderModeDao,
    private val employeeDao: EmployeeDao,
    private val breakInBreakOutDao: BreakInBreakOutDao,
    private val checkInCheckOutDao: CheckInCheckOutDao,
    private val floorDao: FloorDao,
    private val tableDao: TableDao,
    private val offlineOrderStoreDao: OfflineOrderStoreDao,
    private val orderTypeDao: OrderTypeDao,
    private val menuListDao: MenuListDao,
    private val menuItemDao: MenuItemDao,
    private val menuCatDao: MenuCatDao,
    private val printerDetailDao: PrinterDetailDao,
    private val paymentDetailsDao: PaymentDetailsDao,
    private val branchCateStepDao: BranchCateStepDao,
    private val branchStepItemDao: BranchStepItemDao,
    private val branchStepPriceItemDao: BranchStepPriceItemDao,
    private val branchStepRefDao: BranchStepRefDao,
    private val userDao: UserDao,
    private val driverDetailDao: DriverDetailDao,
    private val taxDetailsDao: TaxDetailsDao,
    private val driverSettingDao: DriverSettingDao,
    private val gratuityDetailsDao: GratuityDetailsDao,
    private val tipsListDao: TipsListDao,
    private val tenderPriceDetailsDao: TenderPriceDetailsDao,
    private val orderTransactionHistoryDao : OrderTransactionHistoryDao,
    private val allOrderDataDao: AllOrderDataDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val client = OkHttpClient()

    // region Api
    suspend fun login(loginRequest: Map<String, String>): NetworkResponse<AppResponse<LoginResponse>> {
        return apiService.login(loginRequest)
    }

    suspend fun logout(request: Map<String, String>): NetworkResponse<AppResponse<LoginResponse>> {
        return apiService.logOut(request)
    }

    suspend fun getCashDrawerDetails(request: Map<String, String>): NetworkResponse<AppResponse<CashDrawerDetailResponse>> {
        return apiService.getCashDrawerDetails(request)
    }

    suspend fun syncTerminal(
        request: Map<String, String>
    ): NetworkResponse<AppResponse<SyncResponse>> {
        return apiService.syncTerminal(request)
    }
    //endregion

    //region Room

    suspend fun handleSyncApiSuccess(response: SyncResponse, isHome: Boolean = false) {
        clearTablesOnSyncApi()
        myPrefs.clearOnSync()
        val oldCheckINOUTList = checkInCheckOutDao.getAllCheckInOutWithoutEmpID()
        val oldBreakInOutList = breakInBreakOutDao.getAllBreakInOut()

        try {
            response.apply {
                //region Table List Svg Download
                val tableDetails = tableDetail ?: emptyList()
                // 1. Extract only non-blank URLs and make them unique
                val uniqueUrlList = tableDetails
                    .mapNotNull { it.tableIcon.takeIf { icon -> icon.isNotBlank() } }
                    .distinct()

                // 2. Download SVGs → returns list of local paths
                val downloadedPaths = downloadAndCacheSvgs(ArrayList(uniqueUrlList))

                // 3. Create a lookup map: fileName → localPath
                val localPathMap = downloadedPaths.associateBy { path ->
                    path.substringAfterLast("/")
                }
                // 4. Set local path to each table detail
                tableDetails.forEach { detail ->
                    val fileName = detail.tableIcon.substringAfterLast("/")
                    detail.tableLocalPath = localPathMap[fileName] ?: ""
                }
                //endregion

                //region Pref Store

                // ---------------- BRANCH DETAILS ----------------
                branchDetail?.apply {
                    myPrefs[MyPrefs.AUTO_ACCEPT_WEBSITE_ORDER] = isAutoAcceptOrderApplicable
                    myPrefs[MyPrefs.GIFTCARD_ACCEPT_REFUND] = isGiftcardRefundApplicable ?: "0"
                    myPrefs[MyPrefs.ONLINE_ORDER_PRINT_TERMINAL_ID] =
                        onlineOrderPrintTerminalId ?: 0
                    myPrefs[MyPrefs.ALLOW_ADVANCE_ORDER_DAYS] =
                        allowAdvanceOrderDays ?: 0
                    myPrefs[MyPrefs.RESTAURANT_ID] = restaurantId
                    myPrefs[MyPrefs.TEST_ORDER] = isTestOrderMode
                    myPrefs[MyPrefs.ALLOW_Cashdrawer_PaymentIds] = allowCashdrawerPaymentIds
                    myPrefs[MyPrefs.TIME_ZONE] = timeZone
                    myPrefs[MyPrefs.CURRENCY_SYMBOL] = currencySymbol
                    myPrefs[MyPrefs.CURRENCY_CODE] = currencyCode
                    myPrefs[MyPrefs.CURRENCY_TEXT] = currencyText
                    myPrefs[MyPrefs.gratuityTaxableType] = gratuityTaxableType
                    myPrefs[MyPrefs.otherChargesType] = otherChargesType
                    myPrefs[MyPrefs.defaultPackagingCharges] = defaultPackagingCharges
                    myPrefs[MyPrefs.defaultDeliveryCharges] = defaultDeliveryCharges
                    myPrefs[MyPrefs.roundOffAmount] = roundTypeAmount
                    myPrefs[MyPrefs.isDisplayCourseApplicable] = isDisplayCourseApplicable
                    myPrefs[MyPrefs.androidDisplayDate] = androidDateFormat
                    myPrefs[MyPrefs.MODULE_LIST_ID] = mModuleListId
                    myPrefs[MyPrefs.generate_ticket_no_type] = generateTicketNoType
                    myPrefs.setObject(MyPrefs.BRANCH_SCHEDULE, schedule)
                    demonitisationcurrency.takeIf { it.isNotEmpty() }
                        ?.let { myPrefs.putList(MyPrefs.demonitisation_currency, it) }

                    defaultPreparationTime.takeIf { !it.isNullOrEmpty() }?.let {
                        myPrefs[MyPrefs.DEFAULT_PREPARATION_TIME] = it
                    }


                }

                // ---------------- TERMINAL DETAILS ----------------
                terminalDetails?.apply {
                    myPrefs[MyPrefs.IS_LOCAL_SERVER] = isLocalServer
                    myPrefs[MyPrefs.BRANCH_NAME] = branchName
                    myPrefs[MyPrefs.BRANCH_LEGAL_NAME] = branchLegalName
                    myPrefs[MyPrefs.RESTAURANT_NAME] = restaurantName

                    myPrefs[MyPrefs.BRANCH_CASH_DRAWER_ID] = branchCashDrawerId
                    myPrefs[MyPrefs.CASH_DRAWER_NAME] = cashDrawerName
                    myPrefs[MyPrefs.DEFAULT_ORDER_TYPE] = defaultOrderType

                    myPrefs[MyPrefs.LAST_TICKET_NO] = lastTicketNo
                    myPrefs[MyPrefs.LAST_TICKET_TIMESTAMP] = lastTicketTimestamp ?: 0L
                    myPrefs[MyPrefs.LAST_KOT_NO] = lastKOTid

                    if (!isHome) {
                        myPrefs[MyPrefs.LAST_EVENT_TIMESTAMP] = lastEventTimestamp
                    }
                    Logger.i("LAST_EVENT_SERVER_ID ==> $lastActionIdFromServer")
                    myPrefs[MyPrefs.LAST_EVENT_SERVER_ID] = lastActionIdFromServer
                    myPrefs[MyPrefs.ALLOWTOACCESSORDERTYPE] = allowToAccessOrderType
                }

                // ---------------- MISCELLANEOUS ----------------

                // --- OBJECTS ---
                kotSetting?.let {
                    myPrefs.setObject(MyPrefs.KOT_SETTING, it)
                }

                invoiceSetting?.let {
                    myPrefs.setObject(MyPrefs.INVOICE_SETTING, it)
                }

                // --- LIST ---
                val splitOptionList = splitOptionList?.sortedBy { it.sequence } ?: emptyList()
                myPrefs.putList(MyPrefs.SPLIT_OPTION, splitOptionList)

                orderTypeList?.let {
                    myPrefs.putList(MyPrefs.ALLOW_ORDER_TYPE, it)
                }

                courseList?.let {
                    myPrefs.putList(MyPrefs.COURSE_LIST, it)
                }
                reasonList?.let {
                    val reasonList = it.sortedBy { it.sequence }
                    myPrefs.putList(MyPrefs.REASON_LIST, reasonList)
                }
                empList?.let {
                    myPrefs.putList(MyPrefs.EMP_LIST, it)
                }
                menuDetail?.itemSizeList?.let {
                    myPrefs.putList(MyPrefs.item_size_list, it)
                }
                roleAccess?.let {
                    myPrefs.putList(MyPrefs.roleAccess, it)
                }

                //endregion

                //region Db Operations
                branchDetail?.let {
                    branchDetailDao.insertBranchDetail(it)
                    if (it.customerInfoValidation != null) {
                        val obj = Gson().fromJson(
                            it.customerInfoValidation,
                            CustomerInfoValidation::class.java
                        )
                        myPrefs.setObject(MyPrefs.CUSTOMER_INFO_VALIDATION, obj)
                    }
                }
                masterOrderMode?.let {
                    orderModeDao.insertOrderModes(it)
                }
                empList?.let {
                    employeeDao.insertEmployees(it)
                    it.forEach { emp ->
                        val last = emp.lastTimecardDetails ?: return@forEach
                        val empId = last.employeeId ?: return@forEach
                        val sessionId = last.clockInOutSessionId ?: return@forEach


                        // --- CHECK IN / CHECK OUT ---
                        val checkIn = CheckInCheckOut(
                            employeeId = empId,
                            clockInOutSessionId = sessionId,
                            isEmployeeClockin = last.isEmployeeClockin,
                            clockInTime = last.clockInTime,
                            clockOutTime = last.clockOutTime,
                            clockInTerminalId = last.clockInTerminalId,
                            clockOutTerminalId = last.clockOutTerminalId,
                            clockInOutDuration = last.clockInOutDuration,
                            clockInApprovedByEmployeeId = last.clockInApprovedByEmployeeId,
                            clockOutApprovedByEmployeeId = last.clockOutApprovedByEmployeeId,
                        )

                        val existsCheckIn = oldCheckINOUTList.any { old ->
                            old.employeeId == checkIn.employeeId &&
                                    old.clockInOutSessionId == checkIn.clockInOutSessionId &&
                                    old.isEmployeeClockin == checkIn.isEmployeeClockin
                        }

                        if (!existsCheckIn) insertCheckIn(checkIn)

                        // --- BREAK ENTRIES ---
                        last.employeeBreakInOutList.orEmpty().forEach { br ->

                            val breakEntry = BreakInBreakOut(
                                employeeId = br.employeeId,
                                clockInOutSessionId = br.clockInOutSessionId,
                                breakInOutSessionId = br.breakInOutSessionId,
                                isEmployeeBreakIn = br.isEmployeeBreakIn,
                                breakStartTime = br.breakStartTime,
                                breakEndTime = br.breakEndTime,
                                breakStartTerminalId = br.breakStartTerminalId,
                                breakEndTerminalId = br.breakEndTerminalId,
                                breakDuration = br.breakDuration,
                                breakStartApprovedByEmployeeId = br.breakStartApprovedByEmployeeId,
                                breakEndApprovedByEmployeeId = br.breakEndApprovedByEmployeeId
                            )

                            val existsBreak = oldBreakInOutList.any { old ->
                                old.employeeId == breakEntry.employeeId &&
                                        old.clockInOutSessionId == breakEntry.clockInOutSessionId &&
                                        old.breakInOutSessionId == breakEntry.breakInOutSessionId
                            }

                            if (!existsBreak) insertBreakIn(breakEntry)
                        }

                    }
                }
                floorList?.let { floorList ->
                    floorDao.insertFloor(floorList)

                    // Build quick lookup map for capacity
                    val tableCapacityMap = tableDetails
                        .associateBy({ it.tableId }, { it.seatingCapacity })

                    val listType = object : TypeToken<List<CanvasItem>>() {}.type
                    val gson = Gson()

                    floorList.forEach { floor ->

                        val json = floor.floorLayoutJson
                        if (json.isNullOrEmpty() || json == "{}") return@forEach

                        val parsedList: List<CanvasItem> = try {
                            gson.fromJson(json, listType)
                        } catch (e: Exception) {
                            emptyList()
                        }

                        val updatedList = parsedList
                            .filter { it.tableNO != 0 }          // keep valid tables
                            .map { item ->
                                val capacity = tableCapacityMap[item.tableNO]
                                if (capacity != null)
                                    item.copy(seatingCapacity = capacity)
                                else
                                    item
                            }

                        if (updatedList.isNotEmpty()) {
                            canvasItemDao.insertItem(updatedList)
                        }
                    }

                }

                tableDao.insertTable(tableDetails)
                orderTypeList?.let { orderTypeDao.insertOrderType(orderTypeList) }
                menuDetail?.menuList?.let { menuList ->
                    menuListDao.insertMenuList(menuList)
                }
                menuDetail?.itemList?.let { itemList ->
                    menuItemDao.insertMenuItemList(itemList)
                }

                menuDetail?.categoryList?.let { categoryList ->
                    menuCatDao.insertMenuCatList(categoryList)
                }

                printerDetail?.takeIf { it.isNotEmpty() }?.let { printers ->
                    val assignedPrinters = myPrefs.getList(
                        MyPrefs.ASSIGN_USB_PRINTER,
                        AssignUsbPrinter::class.java
                    ).orEmpty()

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

                paymentDetails?.takeIf { it.isNotEmpty() }?.let {
                    paymentDetailsDao.insertPaymentDetails(it)
                    if (it.any { it.mPaymentDeviceModelId == "2" }) {
                        myPrefs[MyPrefs.IS_PAX_DEVICE_AVAILABLE] = "1"
                    } else {
                        myPrefs[MyPrefs.IS_PAX_DEVICE_AVAILABLE] = "0"
                    }
                }

                menuDetail?.modifiers?.branchCateStep?.let { cateStep ->
                    branchCateStepDao.insertBranchCateStep(cateStep)
                }

                menuDetail?.modifiers?.branchStepItem?.let { stepItem ->
                    branchStepItemDao.insertBranchStepItem(stepItem)
                }

                menuDetail?.modifiers?.branchStepPriceItem?.let { stepPriceItem ->
                    branchStepPriceItemDao.insertBranchStepPriceItem(stepPriceItem)
                }

                menuDetail?.modifiers?.branchStepRef?.let { stepRef ->
                    branchStepRefDao.insertBranchStepRef(stepRef)
                }

                userList?.let { userDetails ->
                    userDao.insertUser(userDetails)
                }

                driverDetails?.let { categoryListItem ->
                    driverDetailDao.insertDriverDetail(categoryListItem)
                }

                taxDetails?.let { taxDetailsList ->
                    taxDetailsDao.insertTaxDetails(taxDetailsList)
                }

                driverSetting?.let { driverSettingList ->
                    driverSettingDao.insertDriverSetting(driverSettingList)
                }

                gratuityDetails?.let { gratuityDetails ->
                    gratuityDetailsDao.insertGratuityDetails(gratuityDetails)
                }


                tipsList?.let { tipsList ->
                    val sortedTipsList = tipsList.sortedBy { it.tipsType }
                    tipsListDao.insertTipsList(sortedTipsList)
                }


                tenderPriceDetail?.let { tenderPriceDetail ->
                    tenderPriceDetailsDao.insertTenderPriceDetailList(tenderPriceDetail.distinctBy { it }
                        .map {
                            TenderPriceDetail(
                                value = it
                            )
                        })
                }

                terminalDetails?.branchPrinterId?.forEach { printer ->
                    val id = printer.printerId?.toInt() ?: return@forEach
                    val invoice = printer.invoicePrintType ?: return@forEach
                    val kot = printer.kotPrintType ?: return@forEach

                    printerDetailDao.updatePrinterTypes(id, invoice, kot)
                }
                //endregion
            }
        } catch (e: Exception) {
            Logger.e("handleSyncApiSuccess ==> ${e.printStackTrace()}")
        }
    }

    suspend fun downloadAndCacheSvgs(urls: List<String>): List<String> =
        withContext(Dispatchers.IO) {

            urls.map { url ->
                async {
                    try {
                        val request = Request.Builder().url(url).build()
                        val response = client.newCall(request).execute()

                        response.use { res ->
                            if (!res.isSuccessful) return@async null

                            val svgData = res.body?.string() ?: return@async null

                            val fileName = url.substringAfterLast("/")
                            val svgFile = File(MyApp.appContext.cacheDir, fileName)

                            svgFile.writeText(svgData)

                            Logger.d("absolutePath ::" + svgFile.absolutePath)
                            svgFile.absolutePath
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
            }.awaitAll()        // Wait for all downloads
                .filterNotNull()   // Keep only successful ones
        }

    suspend fun insertCheckIn(checkInCheckOut: CheckInCheckOut) {

        try {
            if (checkInCheckOut.clockInTime == "0000-00-00 00:00:00") {
                checkInCheckOut.clockInTime = "0"
            }
            if (checkInCheckOut.clockOutTime == "0000-00-00 00:00:00") {
                checkInCheckOut.clockOutTime = "0"
            }

            checkInCheckOutDao.insertCheckIn(checkInCheckOut)
        } catch (e: Exception) {
            Logger.e("Insert BreakIn" + "Error: ${e.message}")
        }

    }

    suspend fun checkOutEmployee(checkInCheckOut: CheckInCheckOut) {
        checkInCheckOutDao.updateCheckOut(
            clockOutTime = checkInCheckOut.clockOutTime ?: "",
            clockOutTerminalId = checkInCheckOut.clockOutTerminalId ?: 0,
            clockOutApprovedByEmployeeId = checkInCheckOut.clockOutApprovedByEmployeeId ?: 0,
            isEmployeeClockIn = checkInCheckOut.isEmployeeClockin ?: 0,
            sessionId = checkInCheckOut.clockInOutSessionId ?: "",
            employeeId = checkInCheckOut.employeeId ?: 0
        )

    }

    suspend fun breakOutEmployee(breakInBreakOut: BreakInBreakOut) {
        Logger.i("breakInBreakOut :: ${Gson().toJson(breakInBreakOut)}")
        breakInBreakOutDao.updateBreakOut(
            breakEndTime = breakInBreakOut.breakEndTime ?: "",
            breakEndTerminalId = breakInBreakOut.breakEndTerminalId ?: 0,
            breakEndApprovedByEmployeeId = breakInBreakOut.breakEndApprovedByEmployeeId ?: 0,
            isEmployeeBreakIn = breakInBreakOut.isEmployeeBreakIn,
            breakInOutSessionId = breakInBreakOut.breakInOutSessionId,
            employeeId = breakInBreakOut.employeeId
        )

    }

    suspend fun insertBreakIn(breakInBreakOut: BreakInBreakOut) {

        try {
            if (breakInBreakOut.breakStartTime == "0000-00-00 00:00:00") {
                breakInBreakOut.breakStartTime = "0"
            }
            if (breakInBreakOut.breakEndTime == "0000-00-00 00:00:00") {
                breakInBreakOut.breakEndTime = "0"
            }
            breakInBreakOutDao.insertBreakOut(breakInBreakOut)
        } catch (e: Exception) {
            Logger.e("Insert BreakIn" + "Error: ${e.message}")
        }

    }

    //endregion
    private suspend fun clearTablesOnSyncApi() {
        canvasItemDao.clearTable()
        customerProfileDao.clearTable()
        branchDetailDao.clearTable()
        employeeDao.clearTable()
        floorDao.clearTable()
        tableDao.clearTable()
        printerDetailDao.clearPrinter()
        orderTypeDao.clearTable()
        menuListDao.clearTable()
        menuItemDao.clearTable()
        menuCatDao.clearTable()
        branchStepRefDao.clearBranchStepRef()
        branchStepPriceItemDao.clearBranchStepPriceItem()
        branchCateStepDao.clearBranchCateStep()
        branchStepItemDao.clearBranchStepItem()
        userDao.clearTable()
        taxDetailsDao.clearTable()
        gratuityDetailsDao.clearTable()
//            printerSettingDao.clearTable()
        driverSettingDao.clearTable()
        driverDetailDao.clearTable()
        tenderPriceDetailsDao.clearTable()
        tipsListDao.clearTable()
        paymentDetailsDao.clearPaymentDetails()
//            promotionalOfferDao.clearTable()

    }

    fun logoutClearPrefs() {

        val rememberMe = myPrefs[MyPrefs.T_USER_REMEMBER_ME, false]
        var email = ""
        var password = ""
        if (rememberMe) {
            email = myPrefs[MyPrefs.T_USER_NAME, ""]
            password = myPrefs[MyPrefs.T_USER_PASSWORD, ""]
        }
        myPrefs.clearAll()
        myPrefs[MyPrefs.T_USER_REMEMBER_ME] = rememberMe
        myPrefs[MyPrefs.T_USER_NAME] = email
        myPrefs[MyPrefs.T_USER_PASSWORD] = password
    }
    suspend fun clearRoomDb() {
            branchDetailDao.clearTable()
            employeeDao.clearTable()
            failedPrinterDao.clearTable()
            orderActionSyncHistoryDao.clearOrderAction()
            floorDao.clearTable()
            tableDao.clearTable()
            printerDetailDao.clearPrinter()
            orderTypeDao.clearTable()
            menuListDao.clearTable()
            menuItemDao.clearTable()
            menuCatDao.clearTable()
            branchStepRefDao.clearBranchStepRef()
            branchStepPriceItemDao.clearBranchStepPriceItem()
            branchCateStepDao.clearBranchCateStep()
            branchStepItemDao.clearBranchStepItem()
            userDao.clearTable()
            canvasItemDao.clearTable()
            cashDrawerDao.clearDrawer()
            offlineOrderStoreDao.clearOfflineOrderStore()
            cashDrawerDao.clearDrawerHistory()
            taxDetailsDao.clearTable()
            gratuityDetailsDao.clearTable()
            // printerSettingDao.clearTable()
            driverSettingDao.clearTable()
            driverDetailDao.clearTable()
            tenderPriceDetailsDao.clearTable()
            tipsListDao.clearTable()
            paymentDetailsDao.clearPaymentDetails()
            orderDetailsDao.clearPaymentDetails()
            checkInCheckOutDao.clearTable()
            breakInBreakOutDao.clearTable()
            orderDiscountDao.clearOrderDiscount()
            orderItemsStepDao.clearOrderItemStep()
            orderTaxesDao.clearPaymentTax()
            orderItemsDao.clearOrderItem()
            orderPaymentDetailsDao.clearOrderItemStep()
            transactionHistoryDao.clearOrderTransaction()
            orderTransactionHistoryDao.clearOrderTransactionHistory()
            splitOptionPaymentDao.clearSplitOptionPayment()
            customerProfileDao.clearTable()
            orderModeDao.clearTable()
            // promotionalOfferDao.clearTable()
            printJobDao.clearTable()
            allOrderDataDao.clearTable()
    }

    //region Room Get Methods
    suspend fun getEmpListRoomData(): List<EmpList> {
        return employeeDao.getEmployees()
    }

    suspend fun getEmployeeClockBreakStatus(employeeId: Int): Pair<Boolean, Boolean> {
        val sessionId = checkInCheckOutDao.getActiveClockInSession(employeeId)

        if (!sessionId.isNullOrEmpty()) {
            val isBreakIn = breakInBreakOutDao.isEmployeeOnBreak(employeeId, sessionId)
            return true to isBreakIn
        } else {
            return false to false
        }
    }

    fun insertOfflineOrderStore(offlineOrderStore: OfflineOrderStore) {
        offlineOrderStoreDao.insertOfflineOrderStore(offlineOrderStore)
    }

    suspend fun getClockedInByEmpId(empId: Int): CheckInCheckOut? {
        return checkInCheckOutDao.getClockedInByEmpId(empId)
    }

    suspend fun getBreakInEmp(empId: Int, sessionId: String): BreakInBreakOut? {
        return breakInBreakOutDao.getBreakInEmp(empId, sessionId)
    }

    suspend fun getBreakInOutByEmpId(empId: Int, sessionId: String): List<BreakInBreakOut> {
        return breakInBreakOutDao.getBreakInOutList(empId, sessionId)
    }


    private fun convertCheckInCheckOutAndBreakListToGson(
        checkInCheckOut: CheckInCheckOut,
        breakInBreakOutList: List<BreakInBreakOut>
    ): String {
        val gson = Gson()

        val breakInOutData = if (breakInBreakOutList.isNotEmpty()) {
            breakInBreakOutList.map {
                EmployeeBreakInOut(
                    employeeId = it.employeeId.toString(),
                    clockInOutSessionId = it.clockInOutSessionId,
                    breakInOutSessionId = it.breakInOutSessionId,
                    isEmployeeBreakIn = it.isEmployeeBreakIn.toString(),
                    breakStartTime = it.breakStartTime ?: "0",
                    breakEndTime = it.breakEndTime ?: "0",
                    breakStartTerminalId = it.breakStartTerminalId.toString(),
                    breakEndTerminalId = it.breakEndTerminalId.toString(),
                    breakDuration = it.breakDuration.toString(),
                    breakStartApprovedByEmployeeId = it.breakStartApprovedByEmployeeId.toString(),
                    breakEndApprovedByEmployeeId = it.breakEndApprovedByEmployeeId.toString()
                )
            }
        } else {
            emptyList() // If the list is empty, use an empty list
        }

        // Convert CheckInCheckOut list
        val checkInOutData = CheckAndBreakJson(
            localCheckinCheckoutId = checkInCheckOut.localCheckInCheckOutId,
            employeeId = checkInCheckOut.employeeId,
            clockInOutSessionId = checkInCheckOut.clockInOutSessionId ?: "0",
            isEmployeeClockin = checkInCheckOut.isEmployeeClockin,
            clockInTime = checkInCheckOut.clockInTime ?: "0",
            clockOutTime = checkInCheckOut.clockOutTime ?: "",
            clockInTerminalId = checkInCheckOut.clockInTerminalId,
            clockOutTerminalId = checkInCheckOut.clockOutTerminalId,
            clockInOutDuration = 0,
            clockInApprovedByEmployeeId = checkInCheckOut.clockInApprovedByEmployeeId,
            clockOutApprovedByEmployeeId = checkInCheckOut.clockOutApprovedByEmployeeId,
            employeeBreakInOut = breakInOutData
        )

        // Serialize to JSON
        return gson.toJson(checkInOutData)
    }

    fun offlineStore(
        checkInCheckOut: CheckInCheckOut,
        breakInBreakOutList: List<BreakInBreakOut>
    ) {
        val data = convertCheckInCheckOutAndBreakListToGson(checkInCheckOut, breakInBreakOutList)

        val offlineOrderStore = OfflineOrderStore(
            branchTerminalId = myPrefs[MyPrefs.BRANCH_TERMINAL_ID, 0],
            branchId = myPrefs[MyPrefs.BRANCH_ID, 0],
            terminalId = myPrefs[MyPrefs.TERMINAL_ID, 0],
            orderOfflineJson = data,
            localGenerateOrderOfflineSyncHistoryId = generateOfflineOrderId(),
            restaurantId = myPrefs[MyPrefs.RESTAURANT_ID, 0],
            employeeId = myPrefs[MyPrefs.C_EMPLOYEE_ID, 0],
            sessionId = checkInCheckOut.clockInOutSessionId,
            localSyncDateTime = getCurrentDateTimeUtc(),
            localSyncTimestamp = getCurrentTimestamp().toString(),
            mOfflineSyncTypeId = UploadEventType.TIME_CARD.id,
            appVersion = BuildConfig.VERSION_CODE.toString(),
            lastTicketNo = "",
            lastKotNumberId = "",
            isSync = false
        )

        insertOfflineOrderStore(offlineOrderStore)
    }
    //endregion


    // branch detail

    suspend fun getBranchDetail(): BranchDetail {
        return withContext(Dispatchers.IO) {
            branchDetailDao.getBranchDetail()
        }
    }


    suspend fun checkAnyEventIsPendingToProcess(): Boolean {
        try {
            offlineOrderStoreDao.areAllOrdersSynced().let { isAllOrderSynced ->
                return isAllOrderSynced
            }
        } catch (e: Exception) {
            Logger.e("checkAnyEventIsPendingToProcess" + "Error: ${e.message}")
            return false
        }

    }

    suspend fun saveCashDrawerData(cashDrawerDetailResponse: CashDrawerDetailResponse) {
        cashDrawerDetailResponse.cashdrawerDetails?.let { cashDrawerDetails ->
            myPrefs[MyPrefs.SESSION_ID] =
                cashDrawerDetails.firstOrNull()?.cashDrawerSessionId ?: ""
            cashDrawerDao.insertCashDrawerList(cashDrawerDetails)
        }

        cashDrawerDetailResponse.cashdrawerHistory?.let { cashDrawerHistories ->
            cashDrawerDao.insertCashHistoryList(cashDrawerHistories)
        }
    }
}