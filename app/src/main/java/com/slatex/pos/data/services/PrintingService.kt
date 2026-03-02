package com.slatex.pos.data.services

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.brine.printer.model.ConnectionMode
import com.brine.printer.model.PrinterData
import com.brine.printer.model.PrinterModel
import com.brine.printer.model.PrinterRegion
import com.brine.printer.model.PrinterType
import com.slatex.pos.MyApp
import com.slatex.pos.core.notification.NotificationHelper
import com.slatex.pos.core.utils.GsonUtils
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.local.room.dao.AllOrderDataDao
import com.slatex.pos.data.local.room.dao.OrderDetailsDao
import com.slatex.pos.data.local.room.dao.OrderItemsDao
import com.slatex.pos.data.local.room.dao.PrintJobDao
import com.slatex.pos.domain.dto.print.PrintJobEntity
import com.slatex.pos.domain.dto.print.PrintJobStatus
import com.slatex.pos.domain.dto.print.PrintJobType
import com.slatex.pos.domain.order.models.AllOrderData
import com.slatex.pos.printer.PrintHelper
import com.slatex.pos.printer.PrinterCallback
import com.slatex.pos.printer.TicketBuilder.printerType
import com.slatex.pos.printer.TicketBuilder.toPrinterExtraData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@AndroidEntryPoint
class PrintingService : Service() {

    @Inject
    lateinit var notificationHelper: NotificationHelper
    @Inject
    lateinit var printJobDao: PrintJobDao

    @Inject
    lateinit var orderItemsDao: OrderItemsDao

    @Inject
    lateinit var orderDetailsDao: OrderDetailsDao

    @Inject
    lateinit var allOrderDataDao: AllOrderDataDao

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        val notification = notificationHelper.createNotification(
            this,
            "POS Service Running...",
            "Managing background tasks"
        )
        startForeground(1, notification)
        processJobs()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun processJobs() {
        if (isRunning) return
        isRunning = true

        scope.launch {
            // Keep looping until service destroyed
            while (isActive) {
                val job =
                    printJobDao.getNextJob(PrintJobStatus.PENDING) // <-- Change this to suspend fun that fetches next job (not Flow)

                if (job == null) {
                    delay(1000) // wait before checking again (avoid tight loop)
                    continue
                }

                printJobDao.updateJob(job.id, PrintJobStatus.PROCESSING)

                val success = processSingleJob(job)

                if (success) {
                    // Job done → remove or mark completed
                    printJobDao.deleteJobById(job.id)
                } else {
                    printJobDao.updateJob(job.id, PrintJobStatus.FAILED)
                }
            }
        }
    }

    private suspend fun processSingleJob(job: PrintJobEntity): Boolean =
        suspendCancellableCoroutine { cont ->

            try {
                var allOrderData: AllOrderData? = null
//                var timeCardPrintDto: TimeCardPrintDto? = null
                when (job.type) {
                    PrintJobType.KOT -> {
                        allOrderData = if (!job.allOrderData.isNullOrEmpty()) {
                            GsonUtils.fromJson<AllOrderData>(job.allOrderData)
                        } else null
                    }

                    PrintJobType.INVOICE -> {
                        allOrderData = if (!job.allOrderData.isNullOrEmpty()) {
                            GsonUtils.fromJson<AllOrderData>(job.allOrderData)
                        } else null
                    }

                    PrintJobType.TIMECARD -> {
//                        timeCardPrintDto = if (!job.timeCardData.isNullOrEmpty()) {
//                            GsonUtils.fromJson<TimeCardPrintDto>(job.timeCardData)
//                        } else null
                    }

                    PrintJobType.SUMMARY -> {

                    }

                    PrintJobType.TABLE_CHANGE -> {

                    }

                    PrintJobType.CASHIER -> {

                    }

                    PrintJobType.CASH_VAULT -> {

                    }

                    PrintJobType.ORDER_TYPE_CHANGE -> TODO()
                }


                val ticketData = GsonUtils.jsonToTicket(job.ticketDataJson)
                val printerList = listOf(
                    PrinterData(
                        PrinterModel.PRINTER_TM_M10,
                        PrinterRegion.PRINTER_ANK,
                        "${job.printerDetail.printerType.printerType()}${job.printerDetail.ipAddress}",
                        ConnectionMode.AUTO,
                        PrinterType.PRINTER_EPSON,
                        printerExtraData = job.printerDetail.toPrinterExtraData()
                    )
                )

                PrintHelper.setConnectionMode(ConnectionMode.AUTO)
                PrintHelper.startPrint(
                    printerDataList = printerList,
                    ticketData = ticketData,
                    callback = object : PrinterCallback {
                        override fun onResult(success: Boolean, message: String) {
                            scope.launch {
                                if (success) {
                                    allOrderData?.let { allData ->
                                        when (job.type) {
                                            PrintJobType.KOT -> {
                                                allOrderDataDao.getAllOrderDataBySessionId(allData.sessionId)?.let { allOrderDataFromDb ->
                                                    val updatedOrder = allOrderDataFromDb.copy(
                                                        orderItems = allOrderDataFromDb.orderItems.map { item ->
                                                            item.copy(
                                                                kotPrintCount = item.kotPrintCount + 1
                                                            )
                                                        }
                                                    )
                                                    allOrderDataDao.updateAllOrderData(updatedOrder)
                                                }
                                            }

                                            PrintJobType.INVOICE -> {
                                                ticketData.printerExtraData?.let { printerDetail ->
                                                    if (printerDetail.invoicePrintType == "2" ||
                                                        printerDetail.invoicePrintType == "3"
                                                    ) {
                                                        val newInvoiceCount =
                                                            (allData.invoicePrintCount ?: 0) + 1
                                                        allData.invoicePrintCount =
                                                            newInvoiceCount
                                                        allData.sessionId.let {
                                                            allOrderDataDao.updateInvoiceCount(
                                                                it,
                                                                newInvoiceCount
                                                            )
                                                        }

                                                    }
                                                }
                                            }

                                            PrintJobType.TIMECARD -> {

                                            }

                                            PrintJobType.SUMMARY -> TODO()
                                            PrintJobType.TABLE_CHANGE -> TODO()
                                            PrintJobType.CASHIER -> TODO()
                                            PrintJobType.CASH_VAULT -> TODO()
                                            PrintJobType.ORDER_TYPE_CHANGE -> TODO()
                                        }
                                    }
                                } else {
                                    MyApp.showAppToast(message)
                                }
                            }

                            if (cont.isActive) {
                                cont.resume(success) {}
                            }
                        }
                    }
                )
            } catch (e: Exception) {
                Logger.e("PrintingService - Failed to process job", e)
                if (cont.isActive) cont.resume(false) {}
            }
        }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        scope.cancel()
    }
}

