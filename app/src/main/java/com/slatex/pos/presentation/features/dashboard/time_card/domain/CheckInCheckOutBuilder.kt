package com.slatex.pos.presentation.features.dashboard.time_card.domain

import com.slatex.pos.core.utils.DateUtil.getCurrentTimeZONEDateTime
import com.slatex.pos.core.utils.DateUtil.getCurrentTimestampDB
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut

object CheckInCheckOutBuilder {

    fun buildCheckIn(
        employeeId: Int,
        terminalId: Int,
        approvedByEmployeeId: Int
    ): CheckInCheckOut {
        return CheckInCheckOut(
            employeeId = employeeId,
            clockInOutSessionId = getCurrentTimestampDB(),
            isEmployeeClockin = 1,
            clockInTime = getCurrentTimeZONEDateTime(),
            clockOutTime = "0",
            clockInTerminalId = terminalId,
            clockOutTerminalId = 0,
            clockInOutDuration = 0,
            clockInApprovedByEmployeeId = approvedByEmployeeId,
            clockOutApprovedByEmployeeId = 0
        )
    }

    fun buildCheckOut(
        old: CheckInCheckOut,
        employeeId: Int,
        terminalId: Int,
        approvedByEmployeeId: Int
    ): CheckInCheckOut {
        return old.copy(
            clockOutTime = getCurrentTimeZONEDateTime(),
            clockOutTerminalId = terminalId,
            clockOutApprovedByEmployeeId = approvedByEmployeeId,
            isEmployeeClockin = 0,
            employeeId = employeeId
        )
    }
}
