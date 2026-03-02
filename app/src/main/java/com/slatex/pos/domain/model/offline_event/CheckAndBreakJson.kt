package com.slatex.pos.domain.model.offline_event

import com.google.gson.annotations.SerializedName

data class CheckAndBreakJson(
    @SerializedName("local_checkinCheckout_id")
    val localCheckinCheckoutId: Int = 0,

    @SerializedName("employee_id")
    val employeeId: Int? = null,

    @SerializedName("clockin_out_session_id")
    val clockInOutSessionId: String? = null,

    @SerializedName("is_employee_clockin")
    val isEmployeeClockin: Int? = null,

    @SerializedName("clock_in_time")
    val clockInTime: String? = null,

    @SerializedName("clock_out_time")
    val clockOutTime: String? = null,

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
    val employeeBreakInOut: List<EmployeeBreakInOut> = emptyList()
)

data class EmployeeBreakInOut(

    @SerializedName("employee_id")
    val employeeId: String = "0",

    @SerializedName("clockin_out_session_id")
    val clockInOutSessionId: String = "0",

    @SerializedName("breakin_out_session_id")
    val breakInOutSessionId: String = "0",

    @SerializedName("is_employee_breakin")
    val isEmployeeBreakIn: String = "0",

    @SerializedName("break_start_time")
    val breakStartTime: String = "0",

    @SerializedName("break_end_time")
    val breakEndTime: String = "0",

    @SerializedName("break_start_terminal_id")
    val breakStartTerminalId: String = "0",

    @SerializedName("break_end_terminal_id")
    val breakEndTerminalId: String = "0",

    @SerializedName("break_duration")
    val breakDuration: String = "0",

    @SerializedName("break_start_approved_by_employee_id")
    val breakStartApprovedByEmployeeId: String = "0",

    @SerializedName("break_end_approved_by_employee_id")
    val breakEndApprovedByEmployeeId: String = "0"
)
