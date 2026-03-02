package com.slatex.pos.domain.dto.customer_facing

import android.os.Parcelable
import com.appkartz.android_pos.domain.customer_facing.BasePaymentResponse
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.order.OrderTransactionHistory
import kotlinx.parcelize.Parcelize

@Parcelize
data class PaxPaymentResponseModel(
    @SerializedName("terminalId") val terminalId: Int,
    @SerializedName("transactionStatus") val transactionStatus : Boolean, //true = success, false = failed
//    @SerializedName("message") @Expose val message: String? = null,
    @SerializedName("requestData") val requestData: OrderTransactionHistory? = null,
    @SerializedName("responseData") val responseData: BasePaymentResponse? = null
) : Parcelable
