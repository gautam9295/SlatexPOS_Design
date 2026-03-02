package com.brine.printer.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PrinterRemainingJob(val printerData: PrinterData, val scopeTag: ScopeTag) : Parcelable
