package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class CustomerInfoValidation(

    @field:SerializedName("is_customer_name")
    val customerName: String = "",

    @field:SerializedName("is_email")
    val email: String = "",

    @field:SerializedName("is_mobile_no")
    val mobileNo: String = "",

    @field:SerializedName("is_number_of_pax")
    val numberOfPax: String = "",

    @field:SerializedName("is_address")
    val address: String = "",

    @field:SerializedName("is_landmark")
    val landmark: String = "",

    @field:SerializedName("is_city")
    val city: String = "",

    @field:SerializedName("is_zipcode")
    val zipcode: String = "",

    @field:SerializedName("is_notes")
    val notes: String = ""

) : Parcelable
