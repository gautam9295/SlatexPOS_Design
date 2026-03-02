package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "driver_detail")
data class DriverDetail(

    @SerializedName("modified_on")
    val modifiedOn: String? = null,

    @SerializedName("other")
    val other: String? = null,

    @SerializedName("is_active")
    val isActive: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("created_by")
    val createdBy: Int? = null,

    @SerializedName("creater_id")
    @PrimaryKey(autoGenerate = true) val createrId: Int? = null,

    @SerializedName("driver_name")
    val driverName: String? = null,

    @SerializedName("password")
    val password: String? = null,

    @SerializedName("email_address")
    val emailAddress: String? = null,

    @SerializedName("driver_app_permission_role")
    val driverAppPermissionRole: String? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("created_on")
    val createdOn: String? = null,

    @SerializedName("vehicle_number")
    val vehicleNumber: String? = null,

    @SerializedName("modified_by")
    val modifiedBy: Int? = null,

    @SerializedName("modifier_id")
    val modifierId: Int? = null,

    @SerializedName("branch_driver_id")
    val branchDriverId: Int? = null,

    @SerializedName("mobile_number")
    val mobileNumber: String? = null
) : Parcelable