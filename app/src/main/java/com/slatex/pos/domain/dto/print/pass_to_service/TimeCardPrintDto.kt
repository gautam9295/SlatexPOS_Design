package com.slatex.pos.domain.dto.print.pass_to_service

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import kotlinx.parcelize.Parcelize

@Parcelize
data class TimeCardPrintDto(
    @SerializedName("empName") val empName: String? = null,
    @SerializedName("checkInTime") val checkInTime: String? = null,
    @SerializedName("checkOutTime") val checkOutTime: String? = null,
    @SerializedName("checkInOutList") val checkInOutList: ArrayList<BreakInBreakOut>? = null,
) : Parcelable
