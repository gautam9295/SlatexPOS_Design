package com.slatex.pos.data.repositories


import com.brine.printer.model.ConnectionMode
import com.brine.printer.model.PrinterData
import com.brine.printer.model.PrinterModel
import com.brine.printer.model.PrinterRegion
import com.brine.printer.model.PrinterType
import com.brine.printer.model.extra.PrinterExtraData
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.GsonUtils
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.FailedPrinterDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.PrintJobDao
import com.slatex.pos.data.local.room.dao.PrinterDetailDao
import com.slatex.pos.domain.dto.print.CashDrawerPrintModel
import com.slatex.pos.domain.dto.print.DeletePrintModel
import com.slatex.pos.domain.dto.print.FailedPrinterModel
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.print.PrintJobStatus
import com.slatex.pos.domain.dto.print.PrintJobType
import com.slatex.pos.domain.dto.print.RefundPrintModel
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import com.slatex.pos.domain.dto.response.gift_card.IssueGiftCardModel
import com.slatex.pos.domain.dto.response.order.OrderItemsItem
import com.slatex.pos.domain.dto.response.summary.SummaryItem
import com.slatex.pos.domain.dto.response.sync.BranchDetail
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import com.slatex.pos.domain.dto.response.sync.KotSetting
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.printer.CashDrawerSummeryTicketBuilder
import com.slatex.pos.printer.InvoiceTicketBuilder
import com.slatex.pos.printer.KotTicketBuilder
import com.slatex.pos.printer.PrintHelper
import com.slatex.pos.printer.PrinterCallback
import com.slatex.pos.printer.SummeryTicketBuilder
import com.slatex.pos.printer.TicketBuilder.printerType
import com.slatex.pos.printer.TicketBuilder.toPrinterExtraData
import com.slatex.pos.printer.TimeCardTicketBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue

@Singleton
class PrintingRepo @Inject constructor(
    private val printerDetailDao: PrinterDetailDao,
    private val failedPrinterDao: FailedPrinterDao,
    private val orderItemsDao: OrderItemsDao,
    private val orderDetailsDao: OrderDetailsDao,
    private val allOrderDataDao: AllOrderDataDao,
    private val printJobDao: PrintJobDao,
    private val myPrefs: MyPrefs,
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    suspend fun printKotTicket(
        printerExtraData: PrinterExtraData,
        orderDetailsItem: AllOrderData,
        isAdded: Int,
        isConsolidateKot: String,
        currentPrinter: PrinterDetail
    ) {
        withContext(Dispatchers.IO) {
            val orderTypeToPass =
                if (orderDetailsItem.orderType == 0) "Dine-In" else if (orderDetailsItem.orderType == 1) "Take Away" else "Delivery"
            KotTicketBuilder.buildTicketData(
                printerExtraData,
                orderDetailsItem,
                orderTypeToPass,
                isAdded,
                isConsolidateKot,
                currentPrinter
            ).let { ticketData ->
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

    fun getChangedOrderItems(
        oldItems: List<OrderItemsItem>?,
        newItems: List<OrderItemsItem>?
    ): Pair<List<OrderItemsItem>, List<OrderItemsItem>> {
        if (oldItems.isNullOrEmpty() || newItems.isNullOrEmpty()) return emptyList<OrderItemsItem>() to emptyList()

        val oldItemMap = oldItems.associateBy { it.localGenerateOrderItemId }

        val qtyDiffList = mutableListOf<OrderItemsItem>()
        val notesDiffList = mutableListOf<OrderItemsItem>()

        newItems.forEach { newItem ->
            val oldItem = oldItemMap[newItem.localGenerateOrderItemId] ?: return@forEach

            val oldStepIds =
                oldItem.orderItemsStep.orEmpty().map { it.localGenerateOrderItemsStepId }.toSet()
            val newStepIds =
                newItem.orderItemsStep.orEmpty().map { it.localGenerateOrderItemsStepId }.toSet()
            val isStepsChanged = oldStepIds != newStepIds

            val oldQty = oldItem.quantity ?: 0
            val newQty = newItem.quantity ?: 0
            val quantityDifference = newQty - oldQty
            val isQuantityChanged = quantityDifference != 0

            val isNotesChanged = oldItem.specialNotes.orEmpty() != newItem.specialNotes.orEmpty()

            val hasAnyChange = isQuantityChanged || isNotesChanged || isStepsChanged

            if (hasAnyChange) {
                // If quantity changed → add to qtyDiffList with old steps
                if (isQuantityChanged) {
                    qtyDiffList += oldItem.copy(quantity = quantityDifference.absoluteValue)
                }

                // If steps or notes changed → add to notesDiffList with new steps
                if (isNotesChanged || isStepsChanged) {
                    // Avoid duplicates by checking if already added (by itemId)
                    if (notesDiffList.none { it.localGenerateOrderItemId == newItem.localGenerateOrderItemId }) {
                        notesDiffList += newItem
                    }
                }
            }
        }

        return qtyDiffList to notesDiffList
    }


    fun insertFailedPrinter(failedPrinterModel: FailedPrinterModel) {
        scope.launch {
            failedPrinterDao.insertFailedPrinter(failedPrinterModel)
            Logger.i("insertFailedPrinter done.....")
        }
    }

    fun updateKotDetails(
        orderItemRoomId: String,
        kotPrintCount: Int,
        kotNumberId: String
    ) {
        scope.launch {
            orderItemsDao.updateKotDetails(orderItemRoomId, kotPrintCount, kotNumberId)
        }
    }

//    fun getKotPrintCountBySessionId(sessionId: String): Int {
//        return orderItemsDao.getPrintCounts(sessionId) ?: 0
//    }

    fun getKotPrintCountBySessionId(sessionId: String): Int {
        return allOrderDataDao.getAllOrderDataBySessionId(sessionId)?.orderItems?.firstOrNull()?.kotPrintCount
            ?: 0
    }

    suspend fun processMenuKotPrint(
        kotPrinterList: List<PrinterDetail>,
        allOrderData: AllOrderData,
        tempNewKotNo: String,
        oldOrderItem: List<OrderItemsItem> = emptyList(),
        newOrderItem: List<OrderItemsItem> = emptyList(),
    ) = withContext(Dispatchers.IO) {

        Logger.i("printKotTicket processMenuKotPrint:::=")
        val validOrderItems = allOrderData.orderItems.filter { it.isVoidItem != 2 }
//        val changedOrderItems = getChangedOrderItems(oldOrderItem, allOrderData.order_items)

        val (qtyDiffList, notesDiffList) = getChangedOrderItems(
            oldOrderItem,
            allOrderData.orderItems
        )
        // Quantity changes
        launchKotPrintJobs(
            kotPrinterList,
            allOrderData,
            qtyDiffList,
            isAddedFlagOverride = 2
        )
        // Notes changes
        launchKotPrintJobs(
            kotPrinterList,
            allOrderData,
            notesDiffList,
            isAddedFlagOverride = 5
        )
        // New KOT items
        val filteredOrderItemList = validOrderItems.filter { it.kotNumberId == tempNewKotNo }
        val groupedOrderItems = validOrderItems.groupBy { it.kotNumberId }
        val isAdded = if (groupedOrderItems.size > 1) 1 else 0
        launchKotPrintJobs(
            kotPrinterList,
            allOrderData,
            filteredOrderItemList,
            isAddedFlagOverride = isAdded
        )

    }

    fun processPaymentKotPrint(
        kotPrinterList: List<PrinterDetail>,
        allOrderData: AllOrderData
    ) {
        scope.launch {
            launchKotPrintJobs(
                printers = kotPrinterList,
                baseOrderData = allOrderData,
                items = allOrderData.orderItems
            )
            Logger.d("KOT_Print", "All payment print jobs completed.")
        }
    }

    private fun CoroutineScope.launchKotPrintJobs(
        printers: List<PrinterDetail>,
        baseOrderData: AllOrderData,
        items: List<OrderItemsItem>,
        isAddedFlagOverride: Int? = null,
    ) {
        val kotSetting = myPrefs.getObject<KotSetting>(MyPrefs.KOT_SETTING)

        printers.forEach { printer ->
            // Filter items relevant for this printer
            val printerItems = if (printer.isKotAllMenuAccess == "1") {
                items.filter { it.isVoidItem != 1 && it.isVoidItem != 2 }
            } else {
                val kotItemIdsSet = printer.kotItemIds?.split(",")
                    ?.mapNotNull { it.trim().toIntOrNull() }?.toSet() ?: emptySet()
                items.filter { it.itemId in kotItemIdsSet && it.isVoidItem != 1 && it.isVoidItem != 2 }
            }

            if (printerItems.isEmpty()) {
                Logger.d("KOT_Print", "No items to print for printer: ${printer.printerName}")
                return@forEach
            }

            repeat(printer.kotCount ?: 1) {
                if (kotSetting?.isConsolidateApplicable == "1") {
                    val initialCount =
                        getKotPrintCountBySessionId(baseOrderData.sessionId)
                    val isAdded = isAddedFlagOverride ?: if (initialCount >= 1) 4 else 0

                    val incrementedItems =
                        printerItems.map { it.copy(kotPrintCount = initialCount + 1) }
                    val kotIdString =
                        incrementedItems.map { it.kotNumberId.toString() }.toSet().joinToString(",")

                    launch {
                        printKotTicket(
                            printerExtraData = printer.toPrinterExtraData(),
                            orderDetailsItem = baseOrderData.copy(orderItems = incrementedItems),
                            isAdded = isAdded,
                            isConsolidateKot = kotIdString,
                            currentPrinter = printer
                        )
                    }
                } else {
                    // Group by KOT number
                    val grouped = printerItems
                        .filter { !it.kotNumberId.isNullOrEmpty() }
                        .groupBy { it.kotNumberId!! }
                        .toSortedMap(compareBy {
                            it.substringAfterLast("-").toIntOrNull() ?: Int.MAX_VALUE
                        })

                    grouped.values.forEach { group ->
                        val nonVoidItems = group.filter { it.isVoidItem != 1 }
                        if (nonVoidItems.isEmpty()) return@forEach

                        val initialCount =
                            getKotPrintCountBySessionId(baseOrderData.sessionId)
                        val isAdded = isAddedFlagOverride ?: if (initialCount >= 1) 4 else 0
                        val incrementedItems =
                            nonVoidItems.map { it.copy(kotPrintCount = initialCount + 1) }

                        launch {
                            printKotTicket(
                                printerExtraData = printer.toPrinterExtraData(),
                                orderDetailsItem = baseOrderData.copy(orderItems = incrementedItems),
                                isAdded = isAdded,
                                isConsolidateKot = group.first().kotNumberId.toString(),
                                currentPrinter = printer
                            )
                        }
                    }
                }
            }
        }
    }


    suspend fun getKotPrinterList(orderType: Int) = printerDetailDao.getKOTPrintList(orderType)

    suspend fun getInvoicePrinterList(orderType: String) =
        printerDetailDao.getInvoicePrintList(orderType)


    suspend fun printNormalInvoice(
        printerList: List<PrinterDetail>,
        allOrderData: AllOrderData,
        branchDetail: BranchDetail,
        orderTypeString: String,
    ) = withContext(Dispatchers.IO) {
        printerList.forEach { printerDetail ->
            val printCount = printerDetail.invoiceCount ?: return@forEach
            repeat(printCount) {
                printInvoice(
                    printerDetail = printerDetail,
                    orderDetailsItem = allOrderData,
                    branchDetail = branchDetail,
                    orderType = orderTypeString,
                    isCombineSeat = false,
                    seatNo = null,
                )
            }
        }

    }


    suspend fun printInvoice(
        printerDetail: PrinterDetail,
        orderDetailsItem: AllOrderData,
        branchDetail: BranchDetail,
        orderType: String,
        isCombineSeat: Boolean = true,
        seatNo: String? = null
    ) = withContext(Dispatchers.IO) {
            val printerExtraData = printerDetail.toPrinterExtraData()
            val invoicePrintCount =
                allOrderDataDao.getInvoicePrintCounts(orderDetailsItem.sessionId)
            val fullOrderData = orderDetailsItem.copy(invoicePrintCount = invoicePrintCount)

            val ticketData = InvoiceTicketBuilder.buildTicketData(
                printerExtraData,
                fullOrderData,
                branchDetail,
                orderType,
                isCombineSeat,
                seatNo
            )
            Logger.i("InvoiceTicketData Created...")
            val job = PrintJobEntity(
                createdAt = System.currentTimeMillis(),
                type = PrintJobType.INVOICE,
                status = PrintJobStatus.PENDING,
                allOrderData = GsonUtils.toJson(fullOrderData),
                ticketDataJson = GsonUtils.toJson(ticketData),
                printerDetail = printerDetail
            )
            printJobDao.insert(job)

    }

    fun printTimeCard(
        printerExtraData: PrinterDetail,
        branchDetail: BranchDetail,
        empName: String?,
        checkInTime: String?,
        checkOutTime: String?,
        checkInOutList: ArrayList<BreakInBreakOut>?
    ) {
        scope.launch {
            TimeCardTicketBuilder.buildTicketData(
                printerExtraData.toPrinterExtraData(),
                branchDetail,
                empName,
                checkInTime,
                checkOutTime,
                checkInOutList
            ).let { ticketData ->
                Logger.i("TimeCard Ticket Data Created")
//                val timeCardPrintDto = TimeCardPrintDto(
//                    empName =  empName,
//                    checkInTime = checkInTime,
//                    checkOutTime = checkOutTime,
//                    checkInOutList = checkInOutList,
//                )
                val job = PrintJobEntity(
                    createdAt = System.currentTimeMillis(),
                    type = PrintJobType.TIMECARD,
                    status = PrintJobStatus.PENDING,
//                    timeCardData = GsonUtils.toJson(timeCardPrintDto),
                    allOrderData = null,
                    ticketDataJson = GsonUtils.toJson(ticketData),
                    printerDetail = printerExtraData
                )
                printJobDao.insert(job)
                /*PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    MainApp.instance,
                    listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerExtraData.printerType.printerType()}${printerExtraData.ipAddress}",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerExtraData.toPrinterExtraData()
                        )
                    ),
                    ticketData,
                    object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            Logger.i("TimeCardPrinterCallback :: $success")
                            if (!success) {
                                MainApp.showErrorToast(message)
                                val failedPrinterModel = FailedPrinterModel(
                                    failedPrinterType = "TimeCard",
                                    failedPrinterDateTime = getCurrentDateTimeGmt(),
                                    branchDetail = branchDetail,
                                    printerDetail = printerExtraData,
                                    timeCardData = PrintTimeCardData(
                                        fEmpName = empName,
                                        fCheckInTime = checkInTime,
                                        fCheckOutTime = checkOutTime,
                                        fCheckInOutList = checkInOutList
                                    ),
                                )
                                scope.launch {
                                    Logger.i("TimeCardInsert--> :: $failedPrinterModel")
                                    failedPrinterDao.insertFailedPrinter(failedPrinterModel)
                                }
                            }
                        }
                    }
                )*/
            }
        }
    }

    fun printSummary(
        printerExtraData: PrinterDetail,
        summaryTitle: String,
        summarySelectedDate: String,
        allSummary: List<SummaryItem>
    ) {
        scope.launch {
            SummeryTicketBuilder.buildTicketData(
                printerExtraData = printerExtraData.toPrinterExtraData(),
                summaryTitle = summaryTitle,
                summarySelectedDate = summarySelectedDate,
                allSummary = allSummary
            ).let { ticketData ->
                Logger.i("Summery Ticket Data Created")
                val job = PrintJobEntity(
                    createdAt = System.currentTimeMillis(),
                    type = PrintJobType.SUMMARY,
                    status = PrintJobStatus.PENDING,
                    allOrderData = null,
                    ticketDataJson = GsonUtils.toJson(ticketData),
                    printerDetail = printerExtraData
                )
                printJobDao.insert(job)
                /*PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    MainApp.instance,
                    listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerExtraData.printerType.printerType()}${printerExtraData.ipAddress}",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerExtraData.toPrinterExtraData()
                        )
                    ),
                    ticketData,
                    object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            Logger.i("PrinterCallback :: $success")
                            if (!success) {
                                MainApp.showErrorToast(message)
                                val failedPrinterModel = FailedPrinterModel(
                                    failedPrinterType = "Summary",
                                    printerDetail = printerExtraData,
                                    failedPrinterDateTime = getCurrentDateTimeGmt(),
                                    summaryData = PrintSummaryData(
                                        summaryTitle = summaryTitle,
                                        summarySelectedDate = summarySelectedDate,
                                        summaryItem = allSummary
                                    )
                                )
                                scope.launch {
                                    Logger.i("SummaryInsert--> :: $failedPrinterModel")
                                    failedPrinterDao.insertFailedPrinter(failedPrinterModel)
                                }
                            }
                        }
                    }
                )*/
            }
        }
    }

    fun printCashierData(
        printerDetail: PrinterDetail,
        branchDetail: BranchDetail,
        openBy: String? = null,
        openDate: String? = null,
        balanceList: List<Triple<Int, String, String>>,
        cashDrawerPrintModel: ArrayList<CashDrawerPrintModel>,
        refundPrintModel: ArrayList<RefundPrintModel>,
        deletePrintModel: ArrayList<DeletePrintModel>,
        transactionHistoryList: ArrayList<CashDrawerHistory>,
        differentBalance: Double,
        countClosingBalance: Double
    ) {
        scope.launch {
            CashDrawerSummeryTicketBuilder.buildCashierTicketData(
                printerExtraData = printerDetail.toPrinterExtraData(),
                branchDetail = branchDetail,
                openBy = openBy,
                openDate = openDate,
                balanceList = balanceList,
                cashDrawerPrintModel = cashDrawerPrintModel,
                refundPrintModel = refundPrintModel,
                deletePrintModel = deletePrintModel,
                transactionHistoryList = transactionHistoryList,
                differentBalance = differentBalance,
                countClosingBalance = countClosingBalance,
            ).let { ticketData ->
                val job = PrintJobEntity(
                    createdAt = System.currentTimeMillis(),
                    type = PrintJobType.CASHIER,
                    status = PrintJobStatus.PENDING,
                    allOrderData = null,
                    ticketDataJson = GsonUtils.toJson(ticketData),
                    printerDetail = printerDetail
                )
                printJobDao.insert(job)
                /*PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    MainApp.instance,
                    listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerDetail.printerType.printerType()}${printerDetail.ipAddress}",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerDetail.toPrinterExtraData()
                        )
                    ),
                    ticketData,
                    object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            Logger.i("PrinterCallback :: $success")
                            if (!success) {
                                MainApp.showErrorToast(message)
                                val failedPrinterModel = FailedPrinterModel(
                                    failedPrinterType = "Cashier",
                                    printerDetail = printerDetail,
                                    branchDetail = branchDetail,
                                    failedPrinterDateTime = getCurrentDateTimeGmt(),
                                    printCashierTicketData = PrintCashierData(
                                        openBy = openBy,
                                        openDate = openDate,
                                        balanceList = balanceList,
                                        cashDrawerPrintModel = cashDrawerPrintModel,
                                        refundPrintModel = refundPrintModel,
                                        deletePrintModel = deletePrintModel,
                                        cashDrawerHistory = transactionHistoryList,
                                        differentBalance = differentBalance,
                                        countClosingBalance = countClosingBalance,
                                    )
                                )
                                scope.launch {
                                    Logger.i("CashierInsert--> :: $failedPrinterModel")
                                    failedPrinterDao.insertFailedPrinter(failedPrinterModel)
                                }
                            }
                        }
                    }
                )*/
            }
        }
    }

    fun printCashDrawerData(
        printerDetail: PrinterDetail,
        branchDetail: BranchDetail,
        openBy: String? = null,
        openDate: String? = null,
        balanceList: List<Triple<Int, String, String>>,
        totalTrans: String? = null,
        cashDrawerPrintModel: ArrayList<CashDrawerPrintModel>
    ) {
        scope.launch {
            CashDrawerSummeryTicketBuilder.buildCashDrawerTicketData(
                printerExtraData = printerDetail.toPrinterExtraData(),
                branchDetail = branchDetail,
                openBy = openBy,
                openDate = openDate,
                balanceList = balanceList,
                totalTrans = totalTrans,
                cashDrawerPrintModel = cashDrawerPrintModel
            ).let { ticketData ->
                val job = PrintJobEntity(
                    createdAt = System.currentTimeMillis(),
                    type = PrintJobType.CASH_VAULT,
                    status = PrintJobStatus.PENDING,
                    allOrderData = null,
                    ticketDataJson = GsonUtils.toJson(ticketData),
                    printerDetail = printerDetail
                )
                printJobDao.insert(job)
                /*PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    MainApp.instance,
                    listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerDetail.printerType.printerType()}${printerDetail.ipAddress}",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerDetail.toPrinterExtraData()
                        )
                    ),
                    ticketData,
                    object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            Logger.i("PrinterCallback :: $success")
                            if (!success) {
                                MainApp.showErrorToast(message)
                                val failedPrinterModel = FailedPrinterModel(
                                    failedPrinterType = "Cash Vault",
                                    printerDetail = printerDetail,
                                    branchDetail = branchDetail,
                                    failedPrinterDateTime = getCurrentDateTimeGmt(),
                                    printCashDrawerData = PrintCashDrawerData(
                                        openBy = openBy,
                                        openDate = openDate,
                                        balanceList = balanceList,
                                        totalTrans = totalTrans,
                                        cashDrawerPrintModel = cashDrawerPrintModel
                                    )
                                )
                                scope.launch {
                                    Logger.i("CashVaultInsert--> :: $failedPrinterModel")
                                    failedPrinterDao.insertFailedPrinter(failedPrinterModel)
                                }
                            }
                        }
                    }
                )*/
            }
        }
    }


    fun printOrderTypeChange(
        isForTableNo: Boolean,
        printerExtraData: PrinterDetail,
        orderDetailsItem: AllOrderData,
        oldOrderType: String,
        newOrderType: String,
    ) {
        scope.launch {
            val tempTicketData = if (isForTableNo) KotTicketBuilder.buildTableChangeTicketData(
                printerExtraData.toPrinterExtraData(),
                orderDetailsItem,
                oldOrderType,
                newOrderType
            ) else KotTicketBuilder.buildOrderTypeChangeTicketData(
                printerExtraData.toPrinterExtraData(),
                orderDetailsItem,
                oldOrderType,
                newOrderType
            )
            tempTicketData.let { ticketData ->
                val job = PrintJobEntity(
                    createdAt = System.currentTimeMillis(),
                    type = if (isForTableNo) PrintJobType.TABLE_CHANGE else PrintJobType.ORDER_TYPE_CHANGE,
                    status = PrintJobStatus.PENDING,
                    allOrderData = null,
                    ticketDataJson = GsonUtils.toJson(ticketData),
                    printerDetail = printerExtraData
                )
                printJobDao.insert(job)
                /*PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    MainApp.instance, listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerExtraData.printerType.printerType()}${printerExtraData.ipAddress}",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerExtraData.toPrinterExtraData()
                        )
                    ), ticketData, object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            if (!success) {
                                MainApp.showErrorToast(message)
                                val failedPrinterModel = FailedPrinterModel(
                                    failedPrinterType = "Transfer Table",
                                    printerDetail = printerExtraData,
                                    allOrderData = orderDetailsItem,
                                    failedPrinterDateTime = getCurrentDateTimeGmt(),
                                    fOldOrderType = oldOrderType,
                                    fNewOrderType = newOrderType
                                )
                                scope.launch {
                                    Logger.i("TransferInsert--> :: $failedPrinterModel")
                                    failedPrinterDao.insertFailedPrinter(failedPrinterModel)
                                }
                            }
                        }
                    }
                )*/
            }
        }
    }

    fun printGiftCard(
        printerExtraData: PrinterDetail,
        issueGiftCardModel: IssueGiftCardModel
    ) {
        scope.launch {
            val tempTicketData = InvoiceTicketBuilder.buildGiftCardTicketData(
                printerExtraData.toPrinterExtraData(),
                issueGiftCardModel
            )
            tempTicketData.let { ticketData ->
                PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    listOf(
                        PrinterData(
                            PrinterModel.PRINTER_TM_M10,
                            PrinterRegion.PRINTER_ANK,
                            "${printerExtraData.printerType.printerType()}${printerExtraData.ipAddress}",
                            ConnectionMode.AUTO,
                            PrinterType.PRINTER_EPSON,
                            printerExtraData = printerExtraData.toPrinterExtraData()
                        )
                    ), ticketData, object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            if (!success) {
                                this@launch.launch(Dispatchers.IO) {
                                    MyApp.showAppToast(message)
                                }
                                /*val failedPrinterModel = FailedPrinterModel(
                                    failedPrinterType = "Transfer Table",
                                    printerDetail = printerExtraData,
                                    allOrderData = orderDetailsItem,
                                    failedPrinterDateTime = getCurrentDateTimeGmt(),
                                    fOldOrderType = oldOrderType,
                                    fNewOrderType = newOrderType
                                )
                                scope.launch {
                                    Logger.i("TransferInsert--> :: $failedPrinterModel")
                                    failedPrinterDao.insertFailedPrinter(failedPrinterModel)
                                }*/
                            }
                        }
                    }
                )
            }
        }
    }

}