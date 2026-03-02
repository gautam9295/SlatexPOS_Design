package com.slatex.pos.domain.dto.response.cashdrawer

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.slatex.pos.domain.dto.response.order.OrderPaymentDetailsItem
import kotlinx.parcelize.Parcelize

@Parcelize
data class CashDrawerDetailResponse(
    @SerializedName("cashdrawer_details")
    val cashdrawerDetails: List<CashDrawerDetails>? = null,

    @SerializedName("cashdrawer_status")
    val cashdrawerStatus: String? = null,

    @SerializedName("cashdrawer_history")
    val cashdrawerHistory: List<CashDrawerHistory>? = null,

    @SerializedName("cashdrawer_order")
    val cashdrawerOrder: List<OrderPaymentDetailsItem>? = null
) : Parcelable