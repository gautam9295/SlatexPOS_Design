package com.brine.printer

import com.brine.printer.model.PrinterData
import com.brine.printer.model.error.PrinterException

interface PrinterInitListener {

    /**
     * This method is called by [Printer] module if an error occurs printer object initialization
     *
     * @param printerException object will contain the error message returned by [Printer] module
     */
    fun onInitPrinterFailure(printerData: PrinterData, printerException: PrinterException)
}
