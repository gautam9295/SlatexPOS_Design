package com.appkartz.android_pos.domain.customer_facing

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class BasePaymentResponse(
    @SerializedName("isSuccess") @Expose val isSuccess: Boolean,

    @SerializedName("resultCode") @Expose val resultCode: String,

    @SerializedName("resultText") @Expose val resultText: String,

    @SerializedName("message") @Expose val message: String = "",

    @SerializedName("resultData") @Expose val resultData: MyPaymentResponse? = null
) : Parcelable
