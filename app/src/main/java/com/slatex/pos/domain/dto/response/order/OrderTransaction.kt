package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "OrderTransaction")
data class OrderTransaction(
    @SerializedName("local_generated_transaction_history_id")
    @PrimaryKey(autoGenerate = true) val localGeneratedTransactionHistoryId: Int = 0,
    @SerializedName("restaurant_id")
    val restaurantId: Int = 0,
    @SerializedName("branch_id")
    val branchId: Int = 0,
    @SerializedName("employee_id")
    val employeeId: Int = 0,
    @SerializedName("terminal_id")
    val terminalId: Int = 0,
    @SerializedName("user_id")
    val userId: Int = 0,
    @SerializedName("order_type")
    val orderType: String = "",
    @SerializedName("payment_token")
    val paymentToken: String? = null,
    @SerializedName("transaction_id")
    val transactionId: String? = null,
    @SerializedName("transaction_session")
    val transactionSession: String? = null,
    @SerializedName("transaction_request")
    val transactionRequest: String? = null,
    @SerializedName("transaction_response")
    val transactionResponse: String? = null,
    @SerializedName("order_payment_id")
    val orderPaymentId: Int? = null,
    @SerializedName("session_id")
    val sessionId: String? = null,
    @SerializedName("paid_amount")
    val paidAmount: Double = 0.00,
    @SerializedName("tips_amount")
    val tipsAmount: Double = 0.00,
    @SerializedName("refunded_amount")
    val refundedAmount: Double = 0.00,
    @SerializedName("refunded_tips")
    val refundedTips: Double = 0.00,
    @SerializedName("master_payment_id")
    val masterPaymentId: Int = 0,
    @SerializedName("payment_status")
    val paymentStatus: Int = 0,
    /*0 = Initiated, 1 = Success, 2 = Failed, 3 = Refunded, 4 = Capture, 5 = Delete Payment'*/

    @SerializedName("transaction_type")
    var transactionType: Int = 0,
    /*(0 = Payment, 1 = Refund, 2 = Delete, 3 = COD Payment Pending)*/

    @SerializedName("local_date_time")
    val localDateTime: String? = null,

    @SerializedName("timestamp")
    val timestamp: Long = 0L,

    @SerializedName("is_sync")
    val isSync: Boolean = false,
) : Parcelable