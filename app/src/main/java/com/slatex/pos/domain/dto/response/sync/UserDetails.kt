package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "user_details")
data class UserDetails(
    @SerializedName("address")
    var address: String? = null,

    @SerializedName("address_type")
    var addressType: String? = null,

    @SerializedName("branch_id")
    var branchId: Int = 0,

    @SerializedName("city_name")
    var cityName: String? = null,

    @SerializedName("country_name")
    var country: String? = null,

    @SerializedName("customer_notes")
    var customerNotes: String? = null,

    @SerializedName("employee_id")
    var employeeId: Int = 0,

    @SerializedName("is_active")
    var isActive: String? = null,

    @SerializedName("landmark")
    var landmark: String? = null,

    @SerializedName("latitude")
    var latitude: String? = null,

    @SerializedName("mobile_number")
    var mobileNumber: String? = null,

    @SerializedName("number_of_guest")
    var numberOfGuest: Int = 0,

    @SerializedName("pincode")
    var pincode: String? = null,

    @SerializedName("restaurant_id")
    var restaurantId: Int? = 0,

    @SerializedName("state_name")
    var stateName: String? = null,

    @SerializedName("street_1")
    var street1: String? = null,

    @SerializedName("street_2")
    var street2: String? = null,

    @SerializedName("user_name")
    var userName: String? = null,

    @SerializedName("terminal_id")
    var terminalId: Int = 0,

    @SerializedName("email_address")
    var emailAddress: String = "",

    @SerializedName("user_address_id")
    @PrimaryKey(autoGenerate = true) var userAddressId: Int = 0,

    ) : Parcelable
