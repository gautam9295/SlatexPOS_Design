package com.slatex.pos.presentation.features.dashboard.time_card.domain.usecase

import com.slatex.pos.data.local.preference.MyPrefs
import com.slatex.pos.data.repositories.AuthRepo
import com.slatex.pos.data.repositories.TimeCardRepo
import com.slatex.pos.domain.dto.response.sync.CheckInCheckOut
import com.slatex.pos.domain.dto.response.sync.EmpList
import com.slatex.pos.presentation.features.dashboard.time_card.domain.CheckInCheckOutBuilder
import javax.inject.Inject

class ClockInUseCase @Inject constructor(
    private val authRepo: AuthRepo,
    private val timeCardRepo: TimeCardRepo,
    private val prefs: MyPrefs
) {
    suspend operator fun invoke(emp: EmpList): Pair<CheckInCheckOut, Boolean> {
        val checkIn = CheckInCheckOutBuilder.buildCheckIn(
            employeeId = emp.employeeId,
            terminalId = prefs[MyPrefs.TERMINAL_ID, 0],
            approvedByEmployeeId = prefs[MyPrefs.C_EMPLOYEE_ID, 0]
        )

        authRepo.insertCheckIn(checkIn)
        authRepo.offlineStore(checkIn, emptyList())

        val isBreakIn = timeCardRepo.getEmployeeBreakStatus(
            emp.employeeId,
            checkIn.clockInOutSessionId
        )

        return checkIn to isBreakIn
    }
}
