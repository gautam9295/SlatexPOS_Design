package com.brine.printer.writer

import com.brine.printer.model.error.PrinterException

interface PrinterWriterListener {
    fun onFailureWriteData(printerException: PrinterException)
}
