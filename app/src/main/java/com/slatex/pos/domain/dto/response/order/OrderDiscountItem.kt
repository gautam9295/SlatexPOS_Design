package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "order_discount")
data class OrderDiscountItem(
    @SerializedName("order_discount_room_id")
    @PrimaryKey(autoGenerate = true) val orderDiscountRoomId: Int? = null,

    @SerializedName("order_payment_id")
    val orderPaymentId: Int? = null,

    @SerializedName("order_date_time")
    val orderDateTime: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("discount_amount")
    var discountAmount: Double? = null,
    /*Like 10%  here in*/

    @SerializedName("final_discount_amount")
    var finalDiscountAmount: Double? = null,
    /*calculation of amount 10% off amount 110 bill in 11 rs here*/

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("type_of_discount")
    var typeOfDiscount: String? = null,

    @SerializedName("voucher_code")
    val voucherCode: String? = null,

    @SerializedName("table_id")
    val tableId: String? = null,

    @SerializedName("discount_authorize_employee_id")
    val discountAuthorizeEmployeeId: Int? = null,

    @SerializedName("is_refunded")
    val isRefunded: String? = null,

    @SerializedName("local_generate_order_discount_id")
    val localGenerateOrderDiscountId: String? = null,

    @SerializedName("order_discount_id")
    val orderDiscountId: Int? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("discount_amount_or_percent")
    var discountAmountOrPercent: Int = 0,
    /*discount_amount_or_percent - 0-No discount ,1-Amount , 2-Percent*/

    @SerializedName("employee_id")
    val employeeId: Int? = null,

    @SerializedName("local_generate_order_item_id")
    val localGenerateOrderItemId: String? = null,

    @SerializedName("mobile_number")
    val mobileNumber: String? = null,

    @SerializedName("order_id")
    val orderId: Int? = null,

    @SerializedName("discount_title")
    val referenceName: String? = null,

    @SerializedName("terminal_id")
    val terminalId: Int? = null

) : Parcelable