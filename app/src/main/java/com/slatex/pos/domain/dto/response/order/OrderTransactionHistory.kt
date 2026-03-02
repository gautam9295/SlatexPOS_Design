package com.slatex.pos.domain.dto.response.order

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "order_transaction_history")
data class OrderTransactionHistory(
    @field:SerializedName("local_generated_transaction_history_id")
    @PrimaryKey(autoGenerate = true) val localGeneratedTransactionHistoryId: Int = 0,
    @field:SerializedName("restaurant_id")
    val restaurantId: Int = 0,
    @field:SerializedName("branch_id")
    val branchId: Int = 0,
    @field:SerializedName("employee_id")
    val employeeId: Int = 0,
    @field:SerializedName("terminal_id")
    val terminalId: Int = 0,
    @field:SerializedName("user_id")
    val userId: Int = 0,
    @field:SerializedName("order_type")
    val orderType: String = "",
    @field:SerializedName("payment_token")
    val paymentToken: String? = null,
    @field:SerializedName("transaction_id")
    val transactionId: String? = null,
    @field:SerializedName("transaction_session")
    val transactionSession: String? = null,
    @field:SerializedName("transaction_request")
    val transactionRequest: String? = null,
    @field:SerializedName("transaction_response")
    val transactionResponse: String? = null,
    @field:SerializedName("order_payment_id")
    val orderPaymentId: Int? = null,
    @field:SerializedName("session_id")
    val sessionId: String? = null,
    @field:SerializedName("paid_amount")
    val paidAmount: Double = 0.00,
    @field:SerializedName("tips_amount")
    val tipsAmount: Double = 0.00,
    @field:SerializedName("refunded_amount")
    val refundedAmount: Double = 0.00,
    @field:SerializedName("refunded_tips")
    val refundedTips: Double = 0.00,
    @field:SerializedName("master_payment_id")
    val masterPaymentId: Int = 0,
    @field:SerializedName("payment_status")
    val paymentStatus: Int = 0,
    /*0 = Initiated, 1 = Success, 2 = Failed, 3 = Refunded, 4 = Capture, 5 = Delete Payment'*/
    @field:SerializedName("local_date_time")
    val localDateTime: String? = null,
    @field:SerializedName("timestamp")
    val timestamp: Long = 0L,
    @field:SerializedName("is_sync")
    val isSync: Boolean = false,
) : Parcelable