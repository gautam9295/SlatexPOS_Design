package com.slatex.pos.domain.dto.response.sync

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "break_in_break_out")
data class BreakInBreakOut(

    @SerializedName("local_breakinBreakout_id")
    @PrimaryKey(autoGenerate = true) val localBreakInBreakoutId: Int = 0,

    @SerializedName("employee_id")
    val employeeId: Int,

    @SerializedName("clockin_out_session_id")
    val clockInOutSessionId: String,

    @SerializedName("breakin_out_session_id")
    val breakInOutSessionId: String,

    @SerializedName("is_employee_breakin")
    val isEmployeeBreakIn: Int = 0,

    @SerializedName("break_start_time")
    var breakStartTime: String? = null,

    @SerializedName("break_end_time")
    var breakEndTime: String? = null,

    @SerializedName("break_start_terminal_id")
    val breakStartTerminalId: Int? = null,

    @SerializedName("break_end_terminal_id")
    val breakEndTerminalId: Int? = null,

    @SerializedName("break_duration")
    val breakDuration: Int? = null,

    @SerializedName("break_start_approved_by_employee_id")
    val breakStartApprovedByEmployeeId: Int? = null,

    @SerializedName("break_end_approved_by_employee_id")
    val breakEndApprovedByEmployeeId: Int? = null,

    val isHeader: Boolean = false

) : Parcelable
