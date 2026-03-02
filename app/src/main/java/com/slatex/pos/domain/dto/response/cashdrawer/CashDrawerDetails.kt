package com.slatex.pos.domain.dto.response.cashdrawer

import android.os.Parcelable
import androidx.compose.runtime.Stable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Stable
@Parcelize
@Entity(tableName = "cash_drawer_details")
data class CashDrawerDetails(

    @PrimaryKey
    @field:SerializedName("cashdrawer_session_id")
    val cashDrawerSessionId: String,

    @field:SerializedName("restaurant_id")
    val restaurantId: Int,

    @field:SerializedName("branch_id")
    val branchId: Int,

    @field:SerializedName("branch_cashdrawer_id")
    val branchCashDrawerId: Int,

    //val cashDrawerSessionId: String = generateSessionId(),
    @field:SerializedName("terminal_id")
    val terminalId: Int,

    @field:SerializedName("employee_id")
    val employeeId: Int,

    @field:SerializedName("is_open")
    val isOpen: String,

    @field:SerializedName("opening_balance")
    val openingBalance: Double? = null,

    @field:SerializedName("closing_balance")
    val closingBalance: Double? = null,

    @field:SerializedName("different_balance")
    val differentBalance: Double? = null,

    @field:SerializedName("count_closing_balance")
    val countClosingBalance: Double? = null,

    @field:SerializedName("notes")
    val notes: String = "",

    @field:SerializedName("local_date_time")
    val localDateTime: String,

    @field:SerializedName("date_time")
    val dateTime: String,
) : Parcelable


/*isOpen = 1 → Cash drawer is open
  isOpen = 0 → Cash drawer is closed */