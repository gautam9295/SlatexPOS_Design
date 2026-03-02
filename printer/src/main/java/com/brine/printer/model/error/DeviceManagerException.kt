package com.brine.printer.model.error

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DeviceManagerException(var error: String = "UNKNOWN") : Parcelable
