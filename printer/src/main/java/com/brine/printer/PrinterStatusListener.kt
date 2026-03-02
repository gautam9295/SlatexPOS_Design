package com.brine.printer

import com.brine.printer.model.PrinterData
import com.brine.printer.model.status.PrinterStatus

interface PrinterStatusListener {
    fun onStatusUpdate(printerData: PrinterData, status: String)
    fun onStatusReceived(printerData: PrinterData, printerStatus: PrinterStatus)
}
