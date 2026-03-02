package com.slatex.pos.presentation.features.dashboard.time_card.domain

import com.slatex.pos.core.utils.DateUtil.getCurrentTimeZONEDateTime
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestampDB
import com.slatex.pos.domain.dto.response.sync.BreakInBreakOut

object BreakInBreakOutBuilder {

    fun buildBreakIn(
        employeeId: Int,
        clockInOutSessionId: String,
        terminalId: Int,
        approvedByEmployeeId: Int
    ): BreakInBreakOut {
        return BreakInBreakOut(
            employeeId = employeeId,
            clockInOutSessionId = clockInOutSessionId,
            breakInOutSessionId = getCurrentTimestampDB(),
            isEmployeeBreakIn = 1,
            breakStartTime = getCurrentTimeZONEDateTime(),
            breakEndTime = "0",
            breakStartTerminalId = terminalId,
            breakEndTerminalId = 0,
            breakDuration = 0,
            breakStartApprovedByEmployeeId = approvedByEmployeeId,
            breakEndApprovedByEmployeeId = 0
        )
    }

    fun buildBreakOut(
        old: BreakInBreakOut,
        employeeId: Int,
        terminalId: Int,
        approvedByEmployeeId: Int
    ): BreakInBreakOut {
        return old.copy(
            breakEndTime = getCurrentTimeZONEDateTime(),
            breakEndTerminalId = terminalId,
            breakEndApprovedByEmployeeId = approvedByEmployeeId,
            isEmployeeBreakIn = 0,
            employeeId = employeeId
        )
    }
}
