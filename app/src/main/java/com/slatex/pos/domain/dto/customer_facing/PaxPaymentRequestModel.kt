package com.slatex.pos.domain.dto.customer_facing

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.order.OrderTransactionHistory
import kotlinx.parcelize.Parcelize
@Parcelize
data class PaxPaymentRequestModel(
    @SerializedName("terminalId") val terminalId: Int,
    @SerializedName("transactionType") val transactionType: Int, // 0 = Payment, 1 = Refund, 2 = Delete, 3 = COD Pending
    @SerializedName("requestData") val requestData: OrderTransactionHistory? = null
) : Parcelable