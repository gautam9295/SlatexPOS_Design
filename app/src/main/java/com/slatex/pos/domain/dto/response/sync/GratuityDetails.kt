package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "gratuity_detail")
data class GratuityDetails(

    @SerializedName("gratuity_title")
    val gratuityTitle: String? = null,

    @SerializedName("branch_gratuity_Id")
    @PrimaryKey(autoGenerate = true) val branchGratuityId: Int? = null,

    @SerializedName("is_active")
    val isActive: String? = null,

    @SerializedName("date_time")
    val dateTime: String? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("minimum_bill_amount")
    val minimumBillAmount: Double? = null,

    @SerializedName("minimum_number_of_guest")
    val minimumNumberOfGuest: Int? = null,

    @SerializedName("gratuity_percent")
    val gratuityPercent: Double? = null
) : Parcelable
