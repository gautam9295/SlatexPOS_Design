package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "order_payment_details")
data class OrderPaymentDetailsItem(
    @SerializedName("order_payment_room_id")
    @PrimaryKey(autoGenerate = true) val orderPaymentRoomId: Int? = null,

    @SerializedName("order_payment_id")
    val orderPaymentId: Int? = null,

    @SerializedName("payment_mode")
    val paymentMode: String? = null,

    @SerializedName("amount")
    val amount: Double? = null,

    @SerializedName("refunded_date_time")
    val refundedDateTime: String? = null,

    @SerializedName("order_date_time")
    val orderDateTime: String? = null,

    @SerializedName("restaurant_id")
    val restaurantId: Int? = null,

    @SerializedName("master_payment_id")
    val masterPaymentId: Int? = null,

    @SerializedName("refunded_tips")
    val refundedTips: Double? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("custom_payment_mode")
    val customPaymentMode: String? = null,

    @SerializedName("refunded_id")
    val refundedId: String? = null,

    @SerializedName("total_bill")
    val totalBill: Double? = null,

    @SerializedName("refunded_amount")
    val refundedAmount: Double? = null,

    @SerializedName("receivable_amount")
    val receivableAmount: Double? = null,

    @SerializedName("changes_dues_amount")
    val changesDuesAmount: Double? = null,

    @SerializedName("branch_payment_id")
    val branchPaymentId: Int? = null,

    @SerializedName("transaction_id")
    var transactionId: String? = null,//this is for elavon

    @SerializedName("transaction_card_no")
    val transactionCardNo: String? = null,

    @SerializedName("branch_id")
    val branchId: Int? = null,

    @SerializedName("authorization_code")
    val authorizationCode: String? = null,

    @SerializedName("item_type")
    val itemType: Int? = null,

    @SerializedName("employee_id")
    val employeeId: Int,

    @SerializedName("guest")
    val guest: String? = null,

    @SerializedName("order_id")
    val orderId: Int? = null,

    @SerializedName("tips_amount")
    val tipsAmount: Double? = null,

    @SerializedName("terminal_id")
    val terminalId: Int,

    @SerializedName("m_split_option_id")
    val mSplitOptionId: Int? = null,

    @SerializedName("local_generate_order_payment_id")
    val localGenerateOrderPaymentId: String,

    @SerializedName("transaction_session")
    val transactionSession: String,

    @SerializedName("transaction_type")
    val transactionType: String,
    /*(0 = Payment, 1 = Refund, 2 = Delete, 3 = COD Payment Pending)*/

    @SerializedName("refund_reason")
    val refundReason: String? = null,

    @SerializedName("deleted_amount")
    val deletedAmount: Double = 0.0,

    @SerializedName("deleted_tips")
    val deletedTips: Double = 0.0,

    @SerializedName("split_option_session_id")
    val splitOptionSessionId: String? = null,

    @SerializedName("cashdrawer_session_id")
    val cashDrawerSessionId: String,

    @SerializedName("m_payment_device_model_id")
    var mPaymentDeviceModelId: String? = null
) : Parcelable