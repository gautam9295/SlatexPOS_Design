package com.brine.printer.multiprinter

import com.brine.printer.model.PrinterData
import com.brine.printer.model.status.PrinterStatus

interface DeviceManagerStatusListener {
    fun onStatusUpdate(printerData: PrinterData, status: String)
    fun onStatusReceived(printerData: PrinterData, printerStatus: PrinterStatus)
}
