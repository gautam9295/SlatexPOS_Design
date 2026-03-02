package com.slatex.pos.domain.dto.print

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
class PrintCashDrawerData (
    @field:SerializedName("openBy")
    var openBy: String? = null,

    @field:SerializedName("openDate")
    var openDate: String? = null,

    @field:SerializedName("balanceList")
    var balanceList: List<Triple<Int, String, String>> = emptyList(),

    @field:SerializedName("totalTrans")
    var totalTrans: String? = null,

    @field:SerializedName("cashDrawerPrintModel")
    var cashDrawerPrintModel: @RawValue ArrayList<CashDrawerPrintModel>? = null,

): Parcelable
