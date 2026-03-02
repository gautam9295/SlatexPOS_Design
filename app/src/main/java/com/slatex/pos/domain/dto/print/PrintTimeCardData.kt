package com.slatex.pos.domain.dto.print

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut
import kotlinx.parcelize.Parcelize

@Parcelize
data class PrintTimeCardData(
    @field:SerializedName("empName")
    var fEmpName: String? = null,

    @field:SerializedName("checkInTime")
    var fCheckInTime: String? = null,

    @field:SerializedName("checkOutTime")
    var fCheckOutTime: String? = null,

    @field:SerializedName("checkOutTimeList")
    var fCheckInOutList: ArrayList<BreakInBreakOut>? = null,
) : Parcelable
