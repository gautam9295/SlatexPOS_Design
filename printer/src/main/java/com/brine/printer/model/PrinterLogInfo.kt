package com.brine.printer.model

import com.brine.printer.model.PrinterData
import com.brine.printer.model.error.PrinterException
import com.brine.printer.model.status.PrinterStatus

data class PrinterLogInfo(
    val printerData: PrinterData? = null,
    val printerStatus: PrinterStatus? = null,
    val printerException: PrinterException? = null
)
