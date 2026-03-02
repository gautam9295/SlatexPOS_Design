package com.brine.printer.model

import android.os.Parcelable
import com.brine.printer.model.status.PrinterStatus
import kotlinx.parcelize.Parcelize

@Parcelize
data class PrinterManaged(val printerData: PrinterData, val printerStatus: PrinterStatus) :
    Parcelable
