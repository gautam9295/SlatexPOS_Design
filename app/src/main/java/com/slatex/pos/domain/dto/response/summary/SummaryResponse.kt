package com.slatex.pos.domain.dto.response.summary

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import com.google.gson.annotations.SerializedName

@Parcelize
data class SummaryResponse(
    @SerializedName("order_summary")
    val orderSummary: OrderSummary? = null,

    @SerializedName("payment_history")
    val paymentHistory: PaymentHistory? = null,

    @SerializedName("order_type_history")
    val orderTypeHistory: OrderTypeHistory? = null,

    @SerializedName("cashdrawer_history")
    val cashDrawerHistory: CashdrawerHistory? = null,

    @SerializedName("open_order_type_history")
    val openOrderTypeHistory: OpenOrderTypeHistory? = null,

    @SerializedName("refund_history")
    val refundHistory: RefundHistory? = null
): Parcelable
