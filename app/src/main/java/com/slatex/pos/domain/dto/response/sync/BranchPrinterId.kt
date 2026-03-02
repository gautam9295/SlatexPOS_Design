package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class BranchPrinterId(
    @SerializedName("printer_id")
    val printerId: String? = null,

    @SerializedName("invoice_print_type")
    val invoicePrintType: String? = null,

    @SerializedName("kot_print_type")
    val kotPrintType: String? = null

) : Parcelable