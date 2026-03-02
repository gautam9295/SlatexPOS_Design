package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class GenerateInvoiceNo(

    @SerializedName("ticket_no")
    val ticketNo: String? = null,

    @SerializedName("invoice_no")
    val invoiceNo: String? = null,

    @SerializedName("session_id")
    val sessionId: String? = null
) : Parcelable