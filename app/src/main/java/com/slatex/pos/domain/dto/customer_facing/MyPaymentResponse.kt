package com.appkartz.android_pos.domain.customer_facing

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class MyPaymentResponse(
    @SerializedName("code") val code: String,
    @SerializedName("message") val message: String,
    @SerializedName("amount") val amount: String,
    @SerializedName("refNum") val refNum: String,
    @SerializedName("responseJson") val responseJson: String

) : Parcelable
