package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "check_in_check_out")
data class CheckInCheckOut(

    @SerializedName("local_check_in_check_out_id")
    @PrimaryKey(autoGenerate = true)
    val localCheckInCheckOutId: Int = 0,

    @SerializedName("employee_id")
    val employeeId: Int,

    @SerializedName("clockin_out_session_id")
    val clockInOutSessionId: String,

    @SerializedName("is_employee_clockin")
    val isEmployeeClockin: Int = 0,

    @SerializedName("clock_in_time")
    var clockInTime: String? = null,

    @SerializedName("clock_out_time")
    var clockOutTime: String? = null,

    @SerializedName("clock_in_terminal_id")
    val clockInTerminalId: Int? = null,

    @SerializedName("clock_out_terminal_id")
    val clockOutTerminalId: Int? = null,

    @SerializedName("clockin_out_duration")
    val clockInOutDuration: Int? = null,

    @SerializedName("clock_in_approved_by_employee_id")
    val clockInApprovedByEmployeeId: Int? = null,

    @SerializedName("clock_out_approved_by_employee_id")
    val clockOutApprovedByEmployeeId: Int? = null,

    @SerializedName("employee_break_in_out")
    val employeeBreakInOutList: List<BreakInBreakOut>? = null,

    val isHeader: Boolean = false

) : Parcelable
