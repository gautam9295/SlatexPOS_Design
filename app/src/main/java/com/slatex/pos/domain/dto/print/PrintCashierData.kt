package com.slatex.pos.domain.dto.print

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.cashdrawer.CashDrawerHistory
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
class PrintCashierData(
    @field:SerializedName("openBy")
    var openBy: String? = null,

    @field:SerializedName("openDate")
    var openDate: String? = null,

    @field:SerializedName("balanceList")
    var balanceList: List<Triple<Int, String, String>> = emptyList(),

    @field:SerializedName("cashDrawerPrintModel")
    var cashDrawerPrintModel: @RawValue ArrayList<CashDrawerPrintModel>? = null,

    @field:SerializedName("refundPrintModel")
    var refundPrintModel: @RawValue ArrayList<RefundPrintModel>? = null,

    @field:SerializedName("deletePrintModel")
    var deletePrintModel: @RawValue ArrayList<DeletePrintModel>? = null,

    @field:SerializedName("cashDrawerHistory")
    var cashDrawerHistory: @RawValue ArrayList<CashDrawerHistory>? = null,

    @field:SerializedName("differentBalance")
    var differentBalance: Double? = null,

    @field:SerializedName("countClosingBalance")
    var countClosingBalance: Double? = null,

    ) : Parcelable