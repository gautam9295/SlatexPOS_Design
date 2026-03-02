package com.slatex.pos.domain.dto.response.cashdrawer

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "cash_drawer_history")
data class CashDrawerHistory(
    @field:SerializedName("local_order_cashdrawer_history_id")
    @PrimaryKey(autoGenerate = true)   val localOrderCashDrawerHistoryId: Int=0,
    @field:SerializedName("branch_cashdrawer_id")
    val branchCashDrawerId: Int,
    @field:SerializedName("cashdrawer_session_id")
    val cashDrawerSessionId: String,
    @field:SerializedName("terminal_id")
    val terminalId: Int,
    @field:SerializedName("employee_id")
    val employeeId: Int,
    @field:SerializedName("is_credit_amount")
    val isCreditAmount: String?="",
    @field:SerializedName("amount")
    val amount: Double,
    @field:SerializedName("tips_amount")
    val tipsAmount: Double?=null,
    @field:SerializedName("type_of_payment")
    val typeOfPayment: String,
    @field:SerializedName("payment_description")
    val paymentDescription: String?="",
    @field:SerializedName("local_date_time")
    val localDateTime: String,
    @field:SerializedName("invoice_no")
    val invoiceNo: String?="",
    @field:SerializedName("ticket_no")
    val ticketNo: String?="",
    @field:SerializedName("sort_date")
    val sortDate: String?="",

    @field:SerializedName("master_payment_id")
    val masterPaymentId: Int? = null,

    ) : Parcelable

/* type_of_payment = 1 cash In */
/* type_of_payment = 2 cash out */
/* type_of_payment = 3 cash drop */
/* is_credit_amount  = 1 credit Amount*/
/* is_credit_amount = 0 debit Amount */
