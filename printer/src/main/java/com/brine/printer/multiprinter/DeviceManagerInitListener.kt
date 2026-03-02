package com.brine.printer.multiprinter

import com.brine.printer.model.PrinterData
import com.brine.printer.model.error.PrinterException

interface DeviceManagerInitListener {
    /**
     * This method is fired if an error occurs printer at printer object initialization
     *
     * @param printerData
     * @param printerException
     */
    fun onInitPrinterFailure(printerData: PrinterData, printerException: PrinterException)
}
