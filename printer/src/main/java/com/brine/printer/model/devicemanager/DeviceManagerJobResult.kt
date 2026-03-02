package com.brine.printer.model.devicemanager

import android.os.Parcelable
import com.brine.printer.model.ConnectionMode
import com.brine.printer.model.PrinterData
import com.brine.printer.model.ScopeTag
import com.brine.printer.model.error.DeviceManagerException
import com.brine.printer.model.error.PrinterException
import kotlinx.parcelize.Parcelize

@Parcelize
data class DeviceManagerJobResult(
    val printerData: PrinterData,
    val scopeTag: ScopeTag,
    val isSuccessful: Boolean,
    val datetime: String,
    val deviceManagerException: DeviceManagerException? = null,
    val printerException: PrinterException? = null,
    val connectionMode: ConnectionMode? = null
): Parcelable
