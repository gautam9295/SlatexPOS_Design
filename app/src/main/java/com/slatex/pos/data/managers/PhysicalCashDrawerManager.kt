package com.slatex.pos.data.managers

import com.brine.printer.model.ConnectionMode
import com.brine.printer.model.PrinterData
import com.brine.printer.model.PrinterModel
import com.brine.printer.model.PrinterRegion
import com.brine.printer.model.PrinterType
import com.slatex.pos.MyApp
import com.slatex.pos.core.utils.Logger
import com.slatex.pos.data.repositories.catch_store.AppCacheStore
import com.slatex.pos.domain.dto.response.sync.PrinterDetail
import com.slatex.pos.printer.CashDrawerSummeryTicketBuilder
import com.slatex.pos.printer.PrintHelper
import com.slatex.pos.printer.PrinterCallback
import com.slatex.pos.printer.TicketBuilder.printerType
import com.slatex.pos.printer.TicketBuilder.toPrinterExtraData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhysicalCashDrawerManager @Inject constructor(
    private val cacheStore: AppCacheStore
) {

    private val cashDrawerPrinters: List<PrinterDetail>
        get() = cacheStore.cashDrawerPrinters.value

    suspend fun openPhysicalCashDrawer() = withContext(Dispatchers.IO) {
        val availablePrinters = cashDrawerPrinters

        Logger.i("CashDrawerPrinters => $availablePrinters")

        if (availablePrinters.isEmpty()) {
            Logger.i("No cash drawer printers configured")
            return@withContext
        }

        val cashDrawerPrinter = availablePrinters
            .firstOrNull { it.isCashdrawerPrint == "1" }

        if (cashDrawerPrinter == null) {
            Logger.i("No printer marked for cash drawer")
            return@withContext
        }

        val ticketData = CashDrawerSummeryTicketBuilder
            .openCashDrawerViaPrinter(cashDrawerPrinter.toPrinterExtraData())

        if (ticketData == null) {
            Logger.i("Failed to build cash drawer ticket data")
            return@withContext
        }

        PrintHelper.setConnectionMode(ConnectionMode.AUTO)

        val printerData = PrinterData(
            printerModel = PrinterModel.PRINTER_TM_M10,
            printerRegion = PrinterRegion.PRINTER_ANK,
            printerAddress = "${cashDrawerPrinter.printerType.printerType()}${cashDrawerPrinter.ipAddress}",
            connectionMode = ConnectionMode.AUTO,
            printerType = PrinterType.PRINTER_EPSON,
            printerExtraData = cashDrawerPrinter.toPrinterExtraData()
        )

        PrintHelper.startPrint(
            printerDataList = listOf(printerData),
            ticketData = ticketData,
            callback = object : PrinterCallback {
                override fun onResult(success: Boolean, message: String) {
                    Logger.i("CashDrawer Print Result => success=$success")

                    if (!success) {
                        CoroutineScope(Dispatchers.Main).launch {
                            MyApp.showAppToast(message)

                        }
                    }
                }
            }
        )
    }
}
